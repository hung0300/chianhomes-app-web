(function () {
  "use strict";

  const DATA = window.CHIAN_DATA;
  if (!DATA) return;

  const PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.wChianHomestay_18994102";
  const IS_ANDROID_APP = /ChianHomesAndroidApp/i.test(navigator.userAgent || "");
  const PLAY_ICON_SVG = `<svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M3.609 1.814L13.792 12 3.61 22.186a.996.996 0 0 1-.61-.92V2.734a1 1 0 0 1 .609-.92zm10.89 10.893l2.302 2.302-10.937 6.333 8.635-8.635zm3.199-3.198l2.807 1.626a1 1 0 0 1 0 1.73l-2.808 1.626L15.206 12l2.492-2.491zM5.864 2.658L16.8 8.99l-2.302 2.302-8.634-8.634z"/></svg>`;

  function originName(o) {
    if (!o) return "Chian Homestay";
    return isEn() ? (o.shortEn || o.code) : (o.shortVi || o.code);
  }

  function renderPlayStoreBanner() {
    if (IS_ANDROID_APP) return "";
    return `
      <div class="section-block">
        <div class="card app-invite-banner">
          <div class="app-invite-left">
            <img src="assets/img/chian_launcher_logo.png" alt="Chian Homes Android App" class="app-invite-logo" />
            <div class="app-invite-copy">
              <p class="eyebrow" style="margin:0 0 4px;">${t("Ứng dụng Android chính thức", "Official Android App")}</p>
              <h3>${t("Cài app Chian Homes trên CH Play", "Install Chian Homes on Google Play")}</h3>
              <p>${t(
                "Tra cứu phòng, xem ảnh HD, đặt phòng trực tuyến, đọc Sử Việt Cố đô Hoa Lư và bản đồ du lịch Ninh Bình mượt mà ngay trên điện thoại.",
                "Browse rooms, HD gallery, instant online booking, Hoa Lu history & offline-ready Ninh Binh map right on your phone."
              )}</p>
            </div>
          </div>
          <a href="${PLAY_STORE_URL}" target="_blank" rel="noopener" class="play-store-cta">
            ${PLAY_ICON_SVG}
            <span>
              <small>${t("TẢI NGAY TRÊN", "GET IT ON")}</small>
              <strong>Google Play</strong>
            </span>
          </a>
        </div>
      </div>`;
  }

  // ---------- Storage Helpers ----------
  function loadJson(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch {
      return fallback;
    }
  }
  function saveJson(key, val) {
    try {
      localStorage.setItem(key, JSON.stringify(val));
    } catch {
      /* ignore quota errors */
    }
  }

  // ---------- Safe HTML Escape ----------
  function esc(str) {
    return String(str ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function formatVnd(n) {
    return Number(n || 0).toLocaleString("vi-VN") + " đ";
  }

  function formatDateInput(offsetDays) {
    const d = new Date();
    d.setDate(d.getDate() + offsetDays);
    return d.toISOString().slice(0, 10);
  }

  function diffNights(start, end) {
    const a = new Date(start);
    const b = new Date(end);
    const days = Math.round((b - a) / 86400000);
    return Number.isFinite(days) && days > 0 ? days : 1;
  }

  // ---------- Global State ----------
  const state = {
    lang: loadJson("chian_lang", "vi"), // Default VI
    theme: loadJson("chian_theme", "light"), // Default LIGHT matching app
    activeTab: "home",

    // Home quick finder
    finderBranch: "ALL",
    finderNights: 1,
    finderGuests: 2,

    // Rooms
    roomBranch: "ALL",
    roomCapacity: "ANY",
    showCompare: false,
    favorites: new Set(loadJson("chian_favs", [])),

    // Gallery
    galBranch: "CHIAN_1",
    galAlbum: "ALL",
    galAlbumOpen: false,
    galLayout: "editorial", // Editorial / Magazine only
    galLimit: 36,

    // Booking
    prevTab: "home",
    bookingTab: "kiotviet", // 'kiotviet' | 'kiotviet_hotel'
    bookingRoomId: DATA.rooms[0]?.id || "a_class",
    checkIn: formatDateInput(1),
    checkOut: formatDateInput(2),
    adults: 2,
    children: 0,
    selectedAddOns: new Set(),
    guestName: "",
    guestPhone: "",
    guestEmail: "",
    guestNote: "",
    lastCreatedSlip: null,
    savedSlips: loadJson("chian_slips", []),

    // History
    historySubTab: "timeline", // 'timeline' | 'figures' | 'heritage' | 'quiz'
    historyEra: "ALL",
    historyRegion: "ALL",
    quizIndex: 0,
    quizSelected: null,
    quizScore: 0,
    quizFinished: false,
    histCardTimer: null,
    histModalTimer: null,
    histModalPaused: false,

    // Contact & Ninh Binh Map (always full province, crisp multi-zoom Google Maps tiles)
    contactBranchTab: "CHIAN_1",
    mapOrigin: "CHIAN_1",
    mapCategory: "ALL",
    selectedSpotId: DATA.ninhBinhSpots[0]?.id || "hang_mua",
    mapZoom: 1,
    mapPanX: 0,
    mapPanY: 0,
    mapLayer: "road", // 'road' | 'satellite'
    mapCenter: null,
    mapZoomLevel: null,
    leafletMap: null,

    // Lightbox
    lightboxList: [],
    lightboxIndex: 0,

    // Modal carousel
    modalGallery: [],
    modalGalleryIdx: 0,

    // Live Weather (Hoa Lu, Ninh Binh — Open-Meteo)
    weather: null,
    weatherLoading: false,
    weatherError: false,
    weatherUpdatedAt: null,
  };

  function isEn() {
    return state.lang === "en";
  }

  function t(vi, en) {
    return isEn() ? en : vi;
  }

  // ---------- Localized Helpers ----------
  function branchObj(branch) {
    if (isEn() && branch.en) return { ...branch, ...branch.en };
    return branch;
  }
  function roomObj(room) {
    if (isEn() && room.en) return { ...room, ...room.en };
    return room;
  }
  function addOnObj(a) {
    if (isEn() && a.en) return { ...a, ...a.en };
    return a;
  }
  function policyObj(p) {
    if (isEn() && p.en) return { ...p, ...p.en };
    return p;
  }
  const ALBUM_LABELS = {
    ALL: ["TẤT CẢ ALBUM", "ALL ALBUMS"],
    EXTERIOR_DAY: ["Ngoại thất ban ngày", "Day Exterior"],
    EXTERIOR_NIGHT: ["Ngoại thất ban đêm", "Night Glow"],
    ROOM_A: ["Phòng A Class", "A Class"],
    ROOM_FAMILY: ["Phòng Family", "Family Suite"],
    ROOM_B: ["Phòng B Class", "B Class"],
    ROOM_C1: ["Phòng C1 Panorama", "C1 Panorama"],
    ROOM_C: ["Phòng C Class", "C Class"],
    CHIAN_2_NATURE: ["Chian Dorm&Cafe Hang Múa", "Chian Dorm&Cafe Hang Múa"],
  };
  function albumLabel(code) {
    const pair = ALBUM_LABELS[code] || [code, code];
    return isEn() ? pair[1] : pair[0];
  }

  // ---------- Live Weather (Hoa Lu, Ninh Binh via Open-Meteo) ----------
  const WEATHER_API_URL =
    "https://api.open-meteo.com/v1/forecast?latitude=20.2539&longitude=105.9750" +
    "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m,is_day" +
    "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max" +
    "&timezone=Asia%2FHo_Chi_Minh&forecast_days=7";

  const REFRESH_ICON_SVG = `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M21 12a9 9 0 1 1-2.64-6.36"/><polyline points="21 3 21 9 15 9"/></svg>`;

  function weatherCodeMeta(code, isDay = 1) {
    const c = Number(code);
    if (c === 0) return { ico: isDay ? "☀️" : "🌙", vi: isDay ? "Trời quang" : "Quang đãng", en: "Clear sky" };
    if (c === 1) return { ico: isDay ? "🌤️" : "🌙", vi: "Ít mây", en: "Mainly clear" };
    if (c === 2) return { ico: isDay ? "⛅" : "☁️", vi: "Có mây", en: "Partly cloudy" };
    if (c === 3) return { ico: "☁️", vi: "Nhiều mây", en: "Overcast" };
    if (c === 45 || c === 48) return { ico: "🌫️", vi: "Sương mù", en: "Foggy" };
    if (c >= 51 && c <= 57) return { ico: "🌦️", vi: "Mưa phùn", en: "Drizzle" };
    if (c === 61 || c === 80) return { ico: "🌦️", vi: "Mưa nhẹ", en: "Light rain" };
    if (c === 63 || c === 81) return { ico: "🌧️", vi: "Mưa vừa", en: "Moderate rain" };
    if (c === 65 || c === 66 || c === 67 || c === 82) return { ico: "⛈️", vi: "Mưa rào lớn", en: "Heavy rain" };
    if (c >= 95) return { ico: "⛈️", vi: "Mưa dông", en: "Thunderstorm" };
    return { ico: isDay ? "⛅" : "☁️", vi: "Có mây", en: "Cloudy" };
  }

  function formatWeatherDay(isoDate, idx) {
    const parts = String(isoDate || "").split("-");
    const ddmm = parts.length === 3 ? `${parts[2]}/${parts[1]}` : isoDate;
    if (idx === 0) return { name: t("Hôm nay", "Today"), date: ddmm };
    const dt = new Date(`${isoDate}T12:00:00+07:00`);
    const dayIdx = dt.getDay();
    const viDays = ["CN", "Th 2", "Th 3", "Th 4", "Th 5", "Th 6", "Th 7"];
    const enDays = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"];
    return { name: isEn() ? enDays[dayIdx] : viDays[dayIdx], date: ddmm };
  }

  function formatUpdatedClock(dateObj) {
    if (!dateObj) return "";
    const hh = String(dateObj.getHours()).padStart(2, "0");
    const mm = String(dateObj.getMinutes()).padStart(2, "0");
    return `${hh}:${mm}`;
  }

  function buildHeroWeatherPillInner() {
    if (state.weather && state.weather.current) {
      const cur = state.weather.current;
      const meta = weatherCodeMeta(cur.weather_code, cur.is_day);
      const temp = Math.round(cur.temperature_2m);
      return `
        <span class="hw-ico" aria-hidden="true">${meta.ico}</span>
        <span class="hw-temp">${temp}°C</span>
        <span class="hw-sep" aria-hidden="true"></span>
        <span class="hw-desc">${esc(isEn() ? meta.en : meta.vi)}</span>
      `;
    }
    if (state.weatherError) {
      return `
        <span class="hw-ico" aria-hidden="true">⛅</span>
        <span class="hw-desc">${t("Thời tiết Ninh Bình", "Ninh Binh Weather")}</span>
      `;
    }
    return `
      <span class="hw-ico" aria-hidden="true">🌤️</span>
      <span class="hw-desc">${t("Đang cập nhật...", "Updating...")}</span>
    `;
  }

  function buildWeatherSectionInner() {
    const spinning = state.weatherLoading ? "is-spinning" : "";
    const updatedText = state.weatherUpdatedAt
      ? `${t("Cập nhật", "Updated")} ${formatUpdatedClock(state.weatherUpdatedAt)}`
      : state.weatherLoading
        ? t("Đang đồng bộ...", "Syncing...")
        : t("Tự động cập nhật", "Auto-updating");

    let bodyHtml = "";
    if (state.weather && state.weather.current && state.weather.daily) {
      const cur = state.weather.current;
      const daily = state.weather.daily;
      const curMeta = weatherCodeMeta(cur.weather_code, cur.is_day);
      const curTemp = Math.round(cur.temperature_2m);
      const feelsLike = Math.round(cur.apparent_temperature);
      const humidity = Math.round(cur.relative_humidity_2m);
      const wind = Math.round(cur.wind_speed_10m);

      const days = (daily.time || []).slice(0, 7).map((iso, i) => {
        const dLabel = formatWeatherDay(iso, i);
        const dMeta = weatherCodeMeta(daily.weather_code[i], 1);
        const tMax = Math.round(daily.temperature_2m_max[i]);
        const tMin = Math.round(daily.temperature_2m_min[i]);
        const rain = Math.round(daily.precipitation_probability_max?.[i] ?? 0);
        return `
          <div class="weather-day-tile ${i === 0 ? "is-today" : ""}">
            <div class="weather-day-name">${esc(dLabel.name)}</div>
            <div class="weather-day-date">${esc(dLabel.date)}</div>
            <div class="weather-day-ico" aria-hidden="true">${dMeta.ico}</div>
            <div class="weather-day-desc">${esc(isEn() ? dMeta.en : dMeta.vi)}</div>
            <div class="weather-day-rain">${rain > 0 ? `💧 ${rain}%` : ""}</div>
            <div class="weather-day-temps">
              <span class="weather-t-max">${tMax}°</span>
              <span class="weather-t-min">${tMin}°</span>
            </div>
          </div>
        `;
      });

      bodyHtml = `
        <div class="weather-card-top">
          <div class="weather-now-main">
            <div class="weather-now-icon" aria-hidden="true">${curMeta.ico}</div>
            <div>
              <div class="weather-now-temp-row">
                <span class="weather-now-temp">${curTemp}°C</span>
                <span class="weather-now-cond">${esc(isEn() ? curMeta.en : curMeta.vi)}</span>
              </div>
              <div class="weather-now-metrics">
                <span>🌡 ${t("Cảm giác", "Feels")} ${feelsLike}°C</span>
                <span>💧 ${t("Độ ẩm", "Humidity")} ${humidity}%</span>
                <span>💨 ${t("Gió", "Wind")} ${wind} km/h</span>
              </div>
            </div>
          </div>
          <div class="weather-card-controls">
            <span class="weather-updated-label">${esc(updatedText)}</span>
            <button type="button" class="weather-refresh-btn ${spinning}" id="weatherRefreshBtn" title="${t("Cập nhật thời tiết ngay", "Refresh weather now")}" aria-label="${t("Cập nhật thời tiết", "Refresh weather")}">
              ${REFRESH_ICON_SVG}
              <span>${t("Cập nhật", "Refresh")}</span>
            </button>
          </div>
        </div>
        <div class="weather-week-grid">${days.join("")}</div>
      `;
    } else if (state.weatherError) {
      bodyHtml = `
        <div class="weather-status-box">
          <span>${t("Không thể tải dữ liệu thời tiết trực tiếp lúc này. Vui lòng kiểm tra kết nối mạng.", "Unable to fetch live weather right now. Please check your connection.")}</span>
          <button type="button" class="weather-refresh-btn ${spinning}" id="weatherRefreshBtn">
            ${REFRESH_ICON_SVG}
            <span>${t("Thử lại", "Retry")}</span>
          </button>
        </div>
      `;
    } else {
      bodyHtml = `
        <div class="weather-status-box">
          <span>${t("Đang tải dự báo thời tiết 7 ngày tại Hoa Lư, Ninh Bình...", "Loading live 7-day forecast for Hoa Lu, Ninh Binh...")}</span>
          <button type="button" class="weather-refresh-btn is-spinning" id="weatherRefreshBtn" disabled>
            ${REFRESH_ICON_SVG}
            <span>${t("Đang tải", "Loading")}</span>
          </button>
        </div>
      `;
    }

    return `
      <div class="section-header">
        <div>
          <p class="eyebrow">${t("Thời tiết trực tiếp • Hoa Lư, Ninh Bình", "Live weather • Hoa Lu, Ninh Binh")}</p>
          <h2 class="section-title">${t("Thời tiết Hoa Lư 7 ngày tới", "7-Day Weather in Hoa Lu")}</h2>
        </div>
      </div>
      <div class="card weather-card">
        ${bodyHtml}
      </div>
    `;
  }

  function updateWeatherUI() {
    const pill = document.getElementById("heroWeatherPill");
    if (pill) {
      pill.innerHTML = buildHeroWeatherPillInner();
    }
    const sec = document.getElementById("weatherSection");
    if (sec) {
      sec.innerHTML = buildWeatherSectionInner();
      const refreshBtn = sec.querySelector("#weatherRefreshBtn");
      if (refreshBtn) {
        refreshBtn.onclick = () => fetchNinhBinhWeather(true);
      }
    }
  }

  let weatherRefreshTimer = null;
  async function fetchNinhBinhWeather(isManual = false) {
    if (state.weatherLoading) return;
    state.weatherLoading = true;
    if (isManual) state.weatherError = false;
    updateWeatherUI();

    const startedAt = Date.now();
    try {
      const res = await fetch(`${WEATHER_API_URL}&_ts=${Date.now()}`, { cache: "no-store" });
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      const json = await res.json();
      if (!json || !json.current || !json.daily) throw new Error("Invalid weather payload");
      state.weather = json;
      state.weatherError = false;
      state.weatherUpdatedAt = new Date();
    } catch {
      if (!state.weather) state.weatherError = true;
    } finally {
      const elapsed = Date.now() - startedAt;
      if (isManual && elapsed < 420) {
        await new Promise((r) => setTimeout(r, 420 - elapsed));
      }
      state.weatherLoading = false;
      updateWeatherUI();
    }
  }

  function initWeatherAutoSync() {
    fetchNinhBinhWeather(false);
    if (weatherRefreshTimer) clearInterval(weatherRefreshTimer);
    weatherRefreshTimer = setInterval(() => {
      if (!document.hidden) fetchNinhBinhWeather(false);
    }, 15 * 60 * 1000);
  }

  const SPOT_CAT_LABELS = {
    ALL: ["Tất cả", "All"],
    HERITAGE: ["Di sản", "Heritage"],
    NATURE: ["Sinh thái", "Nature"],
    SPIRITUAL: ["Tâm linh", "Spiritual"],
    CHECKIN: ["Check-in", "Night & Views"],
  };
  function spotCatLabel(cat) {
    const p = SPOT_CAT_LABELS[cat] || [cat, cat];
    return isEn() ? p[1] : p[0];
  }

  const SHORT_PIN_LABELS = {
    hang_mua: "Hang Múa",
    pho_co_hoa_lu: "Phố cổ Hoa Lư",
    trang_an: "Tràng An",
    tam_coc: "Tam Cốc",
    bich_dong: "Bích Động",
    co_do_hoa_lu: "Cố đô Hoa Lư",
    am_tien: "Am Tiên",
    thung_nham: "Thung Nham",
    bai_dinh: "Bái Đính",
    van_long: "Vân Long",
    dong_chuong: "Đồng Chương",
    cuc_phuong: "Cúc Phương",
    phat_diem: "Phát Diệm",
  };

  function spotDistanceKm(spot, originId) {
    if (originId === "CHIAN_2") return spot.roadKmChian2;
    if (originId === "CHIAN_HOTEL") return spot.roadKmChianHotel;
    return spot.roadKmChian1;
  }

  function minutesEst(km) {
    if (km <= 0.4) return 2;
    if (km <= 3.0) return Math.max(3, Math.round(km * 3.0));
    return Math.max(5, Math.round(km * 1.9));
  }

  function applyThemeAndLang() {
    document.documentElement.setAttribute("data-theme", state.theme);
    document.documentElement.setAttribute("lang", state.lang);
    const themeBtn = document.getElementById("themeToggleBtn");
    if (themeBtn) themeBtn.textContent = state.theme === "dark" ? "☀️" : "🌙";
    const langBtn = document.getElementById("langToggleBtn");
    if (langBtn) langBtn.textContent = state.lang === "vi" ? "EN" : "VI";

    const navLabels = {
      navHome: t("Khám phá", "Explore"),
      navRooms: t("Phòng", "Rooms"),
      navGallery: t("Ảnh", "Gallery"),
      navBooking: t("Đặt phòng", "Booking"),
      navHistory: t("Sử Việt", "History"),
      navContact: t("Liên hệ", "Info"),
      headerGetApp: t("Tải app", "Get app"),
    };
    document.querySelectorAll("[data-i18n]").forEach((el) => {
      const k = el.getAttribute("data-i18n");
      if (navLabels[k]) el.textContent = navLabels[k];
    });
  }

  const TAB_ORDER = ["home", "rooms", "gallery", "booking", "history", "contact"];

  function stopHistoryCardSlideshow() {
    if (state.histCardTimer) {
      clearInterval(state.histCardTimer);
      state.histCardTimer = null;
    }
  }
  function stopHistoryModalSlideshow() {
    if (state.histModalTimer) {
      clearInterval(state.histModalTimer);
      state.histModalTimer = null;
    }
  }

  // Safari / iOS / cross-browser bulletproof muted autoplay + seamless loop helper
  let coverVideoUnlockBound = false;
  function resumeActiveCoverVideos() {
    document.querySelectorAll(".tab-panel.active video.cover-autoplay-video").forEach((vid) => {
      vid.muted = true;
      vid.defaultMuted = true;
      vid.volume = 0;
      vid.loop = true;
      vid.playsInline = true;
      if (vid.paused) {
        const p = vid.play();
        if (p && typeof p.catch === "function") p.catch(() => {});
      }
    });
  }

  function initCoverVideo(vid) {
    if (!vid) return;
    vid.muted = true;
    vid.defaultMuted = true;
    vid.volume = 0;
    vid.loop = true;
    vid.autoplay = true;
    vid.playsInline = true;
    vid.setAttribute("muted", "");
    vid.setAttribute("loop", "");
    vid.setAttribute("autoplay", "");
    vid.setAttribute("playsinline", "");
    vid.setAttribute("webkit-playsinline", "");
    vid.setAttribute("x5-playsinline", "");

    const tryPlay = () => {
      vid.muted = true;
      vid.defaultMuted = true;
      vid.volume = 0;
      const p = vid.play();
      if (p && typeof p.catch === "function") {
        p.catch(() => {
          if (!coverVideoUnlockBound) {
            coverVideoUnlockBound = true;
            const unlock = () => {
              resumeActiveCoverVideos();
              document.removeEventListener("touchstart", unlock, true);
              document.removeEventListener("pointerdown", unlock, true);
              document.removeEventListener("click", unlock, true);
              coverVideoUnlockBound = false;
            };
            document.addEventListener("touchstart", unlock, { capture: true, passive: true, once: true });
            document.addEventListener("pointerdown", unlock, { capture: true, passive: true, once: true });
            document.addEventListener("click", unlock, { capture: true, passive: true, once: true });
          }
        });
      }
    };

    vid.addEventListener("loadedmetadata", tryPlay, { once: true });
    vid.addEventListener("canplay", tryPlay, { once: true });
    vid.addEventListener("ended", () => {
      vid.currentTime = 0;
      tryPlay();
    });

    // Force Safari to re-evaluate muted state after innerHTML injection
    try {
      vid.load();
    } catch {
      /* ignore */
    }
    tryPlay();
  }

  document.addEventListener("visibilitychange", () => {
    if (!document.hidden) resumeActiveCoverVideos();
  });

  function destroyActiveLeafletMap() {
    if (state.leafletMap) {
      try {
        state.leafletMap.remove();
      } catch {
        /* ignore cleanup error */
      }
      state.leafletMap = null;
    }
  }

  function switchTab(tab, scrollTop = true) {
    stopHistoryCardSlideshow();
    destroyActiveLeafletMap();
    const prevTab = state.activeTab;
    const prevIdx = TAB_ORDER.indexOf(prevTab);
    const nextIdx = TAB_ORDER.indexOf(tab);
    const dirClass = prevIdx !== -1 && nextIdx !== -1 && prevIdx !== nextIdx
      ? (nextIdx > prevIdx ? "slide-right" : "slide-left")
      : "";

    if (tab === "booking" && prevTab && prevTab !== "booking") {
      state.prevTab = prevTab;
    }

    state.activeTab = tab;
    const isBooking = tab === "booking";
    document.documentElement.classList.toggle("is-booking-tab", isBooking);
    document.body.classList.toggle("is-booking-tab", isBooking);
    if (isBooking) syncBookingViewportHeight();

    document.querySelectorAll(".tab-panel").forEach((p) => {
      p.classList.remove("active", "slide-right", "slide-left");
    });
    const target = document.getElementById("tab-" + tab);
    if (target) {
      void target.offsetWidth;
      target.classList.add("active");
      if (dirClass && !isBooking) target.classList.add(dirClass);
    }

    document.querySelectorAll("[data-tab]").forEach((btn) => {
      if (btn.classList.contains("nav-link") || btn.classList.contains("bottom-nav-btn")) {
        btn.classList.toggle("active", btn.getAttribute("data-tab") === tab);
      }
    });
    renderTab(tab);
    if (isBooking) {
      window.scrollTo(0, 0);
      requestAnimationFrame(syncBookingViewportHeight);
    } else if (scrollTop) {
      window.scrollTo({ top: 0, behavior: "smooth" });
    }
    if (location.hash !== "#" + tab) {
      history.replaceState(null, "", "#" + tab);
    }
  }

  function renderTab(tab) {
    if (tab === "home") renderHome();
    else if (tab === "rooms") renderRooms();
    else if (tab === "gallery") renderGallery();
    else if (tab === "booking") renderBooking();
    else if (tab === "history") renderHistory();
    else if (tab === "contact") renderContact();
  }

  // ---------- 1. HOME / EXPLORE ----------
  function renderHome() {
    const el = document.getElementById("tab-home");
    const amenities = isEn()
      ? [
          ["🏊", "Garden Pool", "All-day outdoor pool & private mini pools"],
          ["📶", "High-Speed Wi-Fi", "Seamless coverage in every room & cafe"],
          ["☕", "Chian Dorm&Cafe Hang Múa", "Riverside nature cafe, Koi pond & campfire"],
          ["🍽", "Local Dining", "Vietnamese dishes, snacks, cocktails & craft beer"],
          ["🛵", "Motorbikes & Tours", "Scooter rentals & Trang An / Mua Cave tickets"],
          ["🅿️", "Free Parking", "24/7 secure parking for bikes and cars"],
        ]
      : [
          ["🏊", "Hồ bơi sân vườn", "Hồ bơi lớn & bể bơi 4 mùa mini riêng"],
          ["📶", "Wi-Fi tốc độ cao", "Phủ sóng toàn khuôn viên phòng & cafe"],
          ["☕", "Chian Dorm&Cafe Hang Múa", "Cafe ven sông, hồ cá Koi & đốt lửa trại"],
          ["🍽", "Nhà hàng địa phương", "Món Việt, đồ ăn nhẹ, cocktail & bia tươi"],
          ["🛵", "Thuê xe & Tour", "Xe máy, xe đạp & vé Tràng An – Hang Múa"],
          ["🅿️", "Bãi đỗ xe miễn phí", "An ninh 24/7 cho cả xe máy và ô tô"],
        ];

    const c1Prev = DATA.gallery.filter((p) => p.branchId === "CHIAN_1").slice(0, 6);
    const c2Prev = DATA.gallery.filter((p) => p.branchId === "CHIAN_2").slice(0, 6);
    const previewPhotos = [];
    const maxPrev = Math.max(c1Prev.length, c2Prev.length);
    for (let i = 0; i < maxPrev; i++) {
      if (i < c1Prev.length) previewPhotos.push(c1Prev[i]);
      if (i < c2Prev.length) previewPhotos.push(c2Prev[i]);
    }
    const heroPoster = (DATA.meta.heroPoster || DATA.meta.heroImage) + "?v=42";
    const heroVideo = (DATA.meta.heroVideo || "assets/video/chian_hero_cover.mp4") + "?v=42";

    el.innerHTML = `
      <div class="hero-wrap">
        <video id="heroCoverVideo" class="hero-bg cover-autoplay-video" autoplay muted loop playsinline webkit-playsinline preload="auto" disablepictureinpicture disableremoteplayback poster="${esc(heroPoster)}" aria-label="Chian Homes Ninh Bình">
          <source src="${esc(heroVideo)}" type="video/mp4" />
        </video>
        <div class="hero-scrim"></div>
        <div class="hero-content">
          <div class="hero-top-row">
            <div class="hero-loc-stack">
              <span class="hero-pill">📍 ${t("Hoa Lư • Ninh Bình", "Hoa Lu • Ninh Binh")}</span>
              <button type="button" class="hero-weather-glass" id="heroWeatherPill" title="${t("Xem dự báo thời tiết 7 ngày tại Hoa Lư, Ninh Bình", "View 7-day forecast in Hoa Lu, Ninh Binh")}" aria-label="${t("Thời tiết hiện tại ở Ninh Bình", "Current weather in Ninh Binh")}">
                ${buildHeroWeatherPillInner()}
              </button>
            </div>
            <span class="hero-pill">★ ${esc(DATA.meta.ratingScore)} &bull; ${DATA.meta.reviewCount} ${t("đánh giá", "reviews")}</span>
          </div>
          <div class="hero-logo-row">
            <img src="${esc(DATA.meta.logoWordmark)}" alt="Chian Homes" class="hero-wordmark" />
          </div>
          <span class="hero-tet-pill"><span class="tet-sparkle" aria-hidden="true">✦</span> ${t("Chúc Mừng Năm Mới • Tết Cổ Truyền Việt Nam", "Happy Lunar New Year • Vietnamese Tet")}</span>
          <h1 class="hero-title">${t("Nghỉ dưỡng an yên giữa lòng Hoa Lư", "Serene stay in the heart of Hoa Lu")}</h1>
          <p class="hero-subtitle">${t(
            "Không gian nghỉ dưỡng mộc mạc tone nâu be, hồ bơi xanh mát & Cafe ven sông giữa lòng Hoa Lư.",
            "A serene Mediterranean-inspired sanctuary with pools, breeze-block gardens & riverside cafe in Hoa Lu."
          )}</p>
          <div class="hero-cta-row">
            <button class="btn btn-primary" id="heroBookBtn">${t("Đặt phòng ngay", "Book now")}</button>
            <button class="btn btn-outline" style="color:#fff8f0; border-color:rgba(255,248,240,0.55); background:rgba(31,19,11,0.3);" id="heroRoomsBtn">${t("Xem các hạng phòng", "Explore rooms")}</button>
            ${IS_ANDROID_APP ? "" : `<a href="${PLAY_STORE_URL}" target="_blank" rel="noopener" class="btn hero-play-btn">${PLAY_ICON_SVG} <span>${t("Tải app CH Play", "Get Android App")}</span></a>`}
            <a href="tel:${esc(DATA.meta.hotlineTel)}" class="btn btn-outline" style="color:#fff8f0; border-color:rgba(255,248,240,0.4);">📞 ${esc(DATA.meta.hotlineDisplay)}</a>
          </div>
        </div>
      </div>

      <!-- Quick Room Finder -->
      <div class="quick-finder">
        <div class="finder-grid">
          <div>
            <span class="finder-label">${t("Cơ sở lưu trú", "Property")}</span>
            <div class="chip-row">
              ${[
                ["ALL", t("Tất cả", "All")],
                ["CHIAN_1", "Chian Homestay"],
                ["CHIAN_HOTEL", "Chian Boutique Hotel&Cafe"],
              ]
                .map(
                  ([k, lbl]) =>
                    `<button class="chip ${state.finderBranch === k ? "active" : ""}" data-finder-branch="${k}">${lbl}</button>`
                )
                .join("")}
            </div>
          </div>
          <div>
            <span class="finder-label">${t("Số đêm lưu trú", "Nights")}</span>
            <div class="stepper">
              <button class="stepper-btn" id="finderNightDec">−</button>
              <span class="stepper-val">${state.finderNights} ${t("đêm", state.finderNights === 1 ? "night" : "nights")}</span>
              <button class="stepper-btn" id="finderNightInc">+</button>
            </div>
          </div>
          <div>
            <span class="finder-label">${t("Số khách", "Guests")}</span>
            <div class="stepper">
              <button class="stepper-btn" id="finderGuestDec">−</button>
              <span class="stepper-val">${state.finderGuests} ${t("khách", state.finderGuests === 1 ? "guest" : "guests")}</span>
              <button class="stepper-btn" id="finderGuestInc">+</button>
            </div>
          </div>
          <button class="btn btn-primary" id="finderSubmitBtn">${t("Xem phòng phù hợp", "Find rooms")}</button>
        </div>
      </div>

      <!-- Interactive Ninh Binh Discovery Map (above Weather section) -->
      <div class="section-block" id="homeMapSection"></div>

      <!-- Live 7-Day Weather Forecast (Hoa Lu, Ninh Binh) -->
      <div class="section-block" id="weatherSection">
        ${buildWeatherSectionInner()}
      </div>

      <!-- Branches -->
      <div class="section-block">
        <div class="section-header">
          <div>
            <p class="eyebrow">${t("Hệ thống cơ sở", "Our properties")}</p>
            <h2 class="section-title">${t("Hệ thống cơ sở tại Ninh Bình", "Our stays in Ninh Binh")}</h2>
          </div>
          <button class="btn btn-ghost" id="homeGoContact">${t("Bản đồ & Liên hệ →", "Map & Info →")}</button>
        </div>
        <div class="grid-3">
          ${DATA.branches
            .map((raw) => {
              const b = branchObj(raw);
              return `
                <article class="card branch-card">
                  <div class="branch-img-wrap">
                    <img src="${esc(b.image)}" alt="${esc(b.name)}" loading="lazy" ${b.id === "CHIAN_HOTEL" ? 'style="object-position:center 52%;"' : ""} />
                    <span class="badge ${b.isComingSoon ? "badge-coming-soon" : ""} branch-img-badge">
                      ${b.isComingSoon ? t("Sắp đi vào hoạt động", "Coming soon") : esc(b.distanceNote)}
                    </span>
                  </div>
                  <div class="branch-body">
                    <h3 class="branch-title">${esc(b.name)}</h3>
                    <p class="branch-sub">${esc(b.subtitle)}</p>
                    <p class="branch-meta">📍 ${esc(b.address)}</p>
                    <ul class="bullet-list">
                      ${b.highlights.map((h) => `<li>${esc(h)}</li>`).join("")}
                    </ul>
                    <div class="card-footer-actions">
                      ${
                        b.id === "CHIAN_HOTEL"
                          ? `<button class="btn btn-primary btn-sm" data-book-hotel="1">${t("Đặt Chian Hotel", "Book Chian Hotel")}</button>
                             <button class="btn btn-tonal btn-sm" data-go-contact-origin="CHIAN_HOTEL">${t("Vị trí", "Location")}</button>`
                          : b.id === "CHIAN_2"
                            ? `<button class="btn btn-tonal btn-sm" data-go-contact-origin="CHIAN_2">${t("Vị trí & Cafe", "Location & Cafe")}</button>`
                            : `<button class="btn btn-primary btn-sm" data-branch-rooms="${esc(b.id)}">${t("Xem phòng tại đây", "View rooms")}</button>`
                      }
                      <a class="btn btn-outline btn-sm" target="_blank" rel="noopener" href="${esc(b.mapsUrl || b.geoUri)}">${t("Google Maps", "Google Maps")}</a>
                    </div>
                  </div>
                </article>
              `;
            })
            .join("")}
        </div>
      </div>

      <!-- Gallery Preview Strip (No "Mở bộ sưu tập" teaser card per app preference) -->
      <div class="section-block">
        <div class="section-header">
          <div>
            <p class="eyebrow">${t("Ảnh thực tế", "Real photography")}</p>
            <h2 class="section-title">${t("Thư viện hình ảnh Chian Homes", "Chian Homes Gallery")}</h2>
          </div>
          <button class="btn btn-ghost" id="homeAllPhotos">${t(`Xem tất cả (${DATA.gallery.length}) →`, `View all (${DATA.gallery.length}) →`)}</button>
        </div>
        <div class="preview-strip">
          ${previewPhotos
            .map(
              (p, i) => `
              <div class="preview-tile" data-preview-idx="${i}">
                <img src="${esc(p.image)}" alt="${esc(p.title)}" loading="lazy" />
              </div>`
            )
            .join("")}
        </div>
      </div>

      <!-- Amenities -->
      <div class="section-block">
        <div class="section-header">
          <div>
            <p class="eyebrow">${t("Tiện ích đồng bộ", "Thoughtful amenities")}</p>
            <h2 class="section-title">${t("Trải nghiệm trọn vẹn tại Chian", "Complete stay experience")}</h2>
          </div>
        </div>
        <div class="amenities-grid">
          ${amenities
            .map(
              ([ico, title, desc]) => `
              <div class="amenity-card">
                <div class="amenity-ico">${ico}</div>
                <div>
                  <h4>${esc(title)}</h4>
                  <p>${esc(desc)}</p>
                </div>
              </div>`
            )
            .join("")}
        </div>
      </div>

      ${renderPlayStoreBanner()}
    `;

    initCoverVideo(el.querySelector("#heroCoverVideo"));

    const homeMapSection = el.querySelector("#homeMapSection");
    if (homeMapSection) {
      renderDiscoveryMapSection(homeMapSection, "home");
    }

    const heroWeatherPill = el.querySelector("#heroWeatherPill");
    if (heroWeatherPill) {
      heroWeatherPill.onclick = () => {
        const ws = document.getElementById("weatherSection");
        if (ws) ws.scrollIntoView({ behavior: "smooth", block: "start" });
      };
    }
    const weatherRefreshBtn = el.querySelector("#weatherRefreshBtn");
    if (weatherRefreshBtn) {
      weatherRefreshBtn.onclick = () => fetchNinhBinhWeather(true);
    }

    el.querySelector("#heroBookBtn").onclick = () => switchTab("booking");
    el.querySelector("#heroRoomsBtn").onclick = () => switchTab("rooms");
    el.querySelector("#homeGoContact").onclick = () => switchTab("contact");
    el.querySelector("#homeAllPhotos").onclick = () => switchTab("gallery");

    el.querySelectorAll("[data-finder-branch]").forEach((btn) => {
      btn.onclick = () => {
        state.finderBranch = btn.getAttribute("data-finder-branch");
        renderHome();
      };
    });
    el.querySelector("#finderNightDec").onclick = () => {
      state.finderNights = Math.max(1, state.finderNights - 1);
      renderHome();
    };
    el.querySelector("#finderNightInc").onclick = () => {
      state.finderNights = Math.min(30, state.finderNights + 1);
      renderHome();
    };
    el.querySelector("#finderGuestDec").onclick = () => {
      state.finderGuests = Math.max(1, state.finderGuests - 1);
      renderHome();
    };
    el.querySelector("#finderGuestInc").onclick = () => {
      state.finderGuests = Math.min(10, state.finderGuests + 1);
      renderHome();
    };
    el.querySelector("#finderSubmitBtn").onclick = () => {
      state.roomBranch = state.finderBranch;
      state.roomCapacity = state.finderGuests >= 3 ? "FAMILY" : state.finderGuests === 2 ? "COUPLE" : "ANY";
      switchTab("rooms");
    };

    el.querySelectorAll("[data-branch-rooms]").forEach((btn) => {
      btn.onclick = () => {
        state.roomBranch = btn.getAttribute("data-branch-rooms");
        state.roomCapacity = "ANY";
        switchTab("rooms");
      };
    });
    el.querySelectorAll("[data-go-contact-origin]").forEach((btn) => {
      btn.onclick = () => {
        const originId = btn.getAttribute("data-go-contact-origin");
        state.mapOrigin = originId;
        state.contactBranchTab = originId;
        switchTab("contact");
      };
    });
    el.querySelectorAll("[data-book-hotel]").forEach((btn) => {
      btn.onclick = () => {
        state.bookingTab = "kiotviet_hotel";
        switchTab("booking");
      };
    });
    el.querySelectorAll("[data-preview-idx]").forEach((tile) => {
      tile.onclick = () => openLightbox(previewPhotos, Number(tile.getAttribute("data-preview-idx")));
    });
  }

  // ---------- 2. ROOMS ----------
  function roomCardHtml(raw) {
    const r = roomObj(raw);
    const saved = state.favorites.has(r.id);
    const estTotal = r.pricePerNightVnd * state.finderNights;
    return `
      <article class="card room-card">
        <div class="room-img-wrap" data-open-room="${esc(r.id)}">
          <img src="${esc(r.image)}" alt="${esc(r.name)}" loading="lazy" />
          ${r.badge ? `<span class="badge badge-secondary branch-img-badge">${esc(r.badge)}</span>` : ""}
          <button class="room-fav-btn ${saved ? "saved" : ""}" data-fav-room="${esc(r.id)}" aria-label="${t("Lưu yêu thích", "Favorite")}">
            ${saved ? "♥" : "♡"}
          </button>
        </div>
        <div class="room-body">
          <div style="font-size:11px; font-weight:700; text-transform:uppercase; letter-spacing:0.08em; color:var(--secondary);">
            ${r.branchId === "CHIAN_2" ? "Chian Dorm&Cafe Hang Múa" : "Chian Homestay"} &bull; ${r.roomCount} ${t("căn", "units")}
          </div>
          <h3 class="room-name">${esc(r.name)}</h3>
          <p class="branch-sub">${esc(r.subtitle)}</p>
          <div class="room-specs">
            <span class="spec-pill">📐 ${r.areaSqm} m²</span>
            <span class="spec-pill">👤 ${t("Tối đa", "Up to")} ${r.maxGuests}</span>
            <span class="spec-pill">🛏 ${esc(r.bedSummary)}</span>
          </div>
          <div class="room-price-row">
            <div>
              ${r.originalPricePerNightVnd ? `<span class="price-old">${formatVnd(r.originalPricePerNightVnd)}</span>` : ""}
              <span class="price-main">${formatVnd(r.pricePerNightVnd)}</span>
              <span style="font-size:12px; color:var(--text-muted);"> ${t("/ đêm", "/ night")}</span>
              ${state.finderNights > 1 ? `<div style="font-size:11.5px; color:var(--tertiary); font-weight:600;">${t(`Ước tính ${state.finderNights} đêm:`, `Est. ${state.finderNights} nights:`)} ${formatVnd(estTotal)}</div>` : ""}
            </div>
            <div style="display:flex; gap:6px;">
              <button class="btn btn-outline btn-sm" data-open-room="${esc(r.id)}">${t("Chi tiết", "Details")}</button>
              <button class="btn btn-primary btn-sm" data-book-room="${esc(r.id)}">${t("Đặt", "Book")}</button>
            </div>
          </div>
        </div>
      </article>
    `;
  }

  function bindRoomCardActions(container) {
    container.querySelectorAll("[data-fav-room]").forEach((btn) => {
      btn.onclick = (e) => {
        e.stopPropagation();
        const id = btn.getAttribute("data-fav-room");
        if (state.favorites.has(id)) state.favorites.delete(id);
        else state.favorites.add(id);
        saveJson("chian_favs", Array.from(state.favorites));
        renderTab(state.activeTab);
      };
    });
    container.querySelectorAll("[data-open-room]").forEach((el) => {
      el.onclick = () => openRoomModal(el.getAttribute("data-open-room"));
    });
    container.querySelectorAll("[data-book-room]").forEach((btn) => {
      btn.onclick = () => {
        state.bookingRoomId = btn.getAttribute("data-book-room");
        state.bookingTab = "kiotviet";
        switchTab("booking");
      };
    });
  }

  function renderRooms() {
    const el = document.getElementById("tab-rooms");
    const filtered = DATA.rooms.filter((r) => {
      if (state.roomBranch === "FAVORITES" && !state.favorites.has(r.id)) return false;
      if (state.roomBranch === "CHIAN_1" && r.branchId !== "CHIAN_1") return false;
      if (state.roomBranch === "CHIAN_HOTEL") return false;
      if (state.roomCapacity === "COUPLE" && r.maxGuests < 2) return false;
      if (state.roomCapacity === "FAMILY" && r.maxGuests < 3) return false;
      return true;
    });

    el.innerHTML = `
      <div class="page-header">
        <div>
          <p class="eyebrow">${t("Danh mục lưu trú", "Accommodation")}</p>
          <h1 class="page-title">${t("Phòng nghỉ & Thông số", "Rooms & Specifications")}</h1>
        </div>
        <button class="btn btn-tonal btn-sm" id="toggleCompareBtn">
          ${state.showCompare ? t("Ẩn bảng so sánh", "Hide comparison") : t("So sánh phòng", "Compare rooms")}
        </button>
      </div>

      <div style="display:flex; flex-direction:column; gap:10px; margin-bottom:20px;">
        <div class="chip-row">
          ${[
            ["ALL", t("Tất cả cơ sở", "All branches")],
            ["CHIAN_1", "Chian Homestay"],
            ["CHIAN_HOTEL", "Chian Boutique Hotel&Cafe"],
            ["FAVORITES", `♥ ${t("Yêu thích", "Favorites")} (${state.favorites.size})`],
          ]
            .map(
              ([k, lbl]) =>
                `<button class="chip ${state.roomBranch === k ? "active" : ""}" data-rbranch="${k}">${lbl}</button>`
            )
            .join("")}
        </div>
        <div class="chip-row">
          ${[
            ["ANY", t("Mọi số khách", "Any guests")],
            ["COUPLE", t("Từ 2 khách", "2+ guests")],
            ["FAMILY", t("Gia đình 3–4 khách", "3–4 guests")],
          ]
            .map(
              ([k, lbl]) =>
                `<button class="chip ${state.roomCapacity === k ? "active" : ""}" data-rcap="${k}">${lbl}</button>`
            )
            .join("")}
        </div>
      </div>

      ${
        state.showCompare
          ? `<div class="compare-wrap">
              <table class="compare-table">
                <thead>
                  <tr>
                    <th>${t("Hạng phòng", "Room")}</th>
                    <th>${t("Cơ sở", "Branch")}</th>
                    <th>${t("Diện tích", "Area")}</th>
                    <th>${t("Khách", "Guests")}</th>
                    <th>${t("Giường", "Bedding")}</th>
                    <th>${t("Giá / đêm", "Rate / night")}</th>
                  </tr>
                </thead>
                <tbody>
                  ${DATA.rooms
                    .map((raw) => {
                      const r = roomObj(raw);
                      return `<tr>
                        <td><strong>${esc(r.name)}</strong></td>
                        <td>${r.branchId === "CHIAN_2" ? "Chian Dorm&Cafe Hang Múa" : "Chian Homestay"}</td>
                        <td>${r.areaSqm} m²</td>
                        <td>${r.maxGuests}</td>
                        <td>${esc(r.bedSummary)}</td>
                        <td><strong style="color:var(--primary)">${formatVnd(r.pricePerNightVnd)}</strong></td>
                      </tr>`;
                    })
                    .join("")}
                </tbody>
              </table>
            </div>`
          : ""
      }

      ${
        state.roomBranch === "CHIAN_HOTEL"
          ? `<div class="card" style="padding:28px; display:flex; gap:22px; align-items:center; flex-wrap:wrap; margin-bottom:16px;">
              <img src="assets/img/chian_hotel_facade.jpg?v=44" alt="Chian Boutique Hotel&amp;Cafe" style="width:320px; max-width:100%; aspect-ratio:3/2; object-fit:cover; border-radius:var(--radius-md); box-shadow:var(--shadow-sm);" />
              <div style="flex:1; min-width:240px; display:flex; flex-direction:column; gap:10px;">
                <span class="badge badge-coming-soon" style="align-self:flex-start;">${t("Khách sạn boutique • Sắp khai trương", "Boutique Hotel & Cafe • Coming Soon")}</span>
                <h3 style="margin:0; font-family:var(--font-display); font-size:24px;">Chian Boutique Hotel&amp;Cafe</h3>
                <p style="margin:0; color:var(--text-muted); font-size:14px;">
                  ${t(
                    "75 Đường Trịnh Tú, Trung tâm Hoa Lư, Ninh Bình — cách Phố cổ Hoa Lư 950m. Vui lòng mở mục Đặt Phòng để xem phòng trống và đặt trực tuyến.",
                    "75 Trinh Tu St, Central Hoa Lu, Ninh Binh — 950m from Hoa Lu Old Town. Open Booking to check live availability and reserve online."
                  )}
                </p>
                <div style="display:flex; gap:10px; flex-wrap:wrap;">
                  <button class="btn btn-primary" id="roomsBookHotelBtn">${t("Đặt Chian Hotel", "Book Chian Hotel")}</button>
                  <a class="btn btn-outline" href="https://maps.app.goo.gl/zynbY59mpFyYX5Pt5" target="_blank" rel="noopener">${t("Xem bản đồ ↗", "View map ↗")}</a>
                </div>
              </div>
            </div>`
          : filtered.length
            ? `<div class="grid-3">${filtered.map((r) => roomCardHtml(r)).join("")}</div>`
            : `<div class="card" style="padding:36px; text-align:center;">
                <h3 style="margin:0 0 8px;">${t("Không có phòng phù hợp bộ lọc", "No rooms match these filters")}</h3>
                <p style="color:var(--text-muted); margin:0 0 16px;">${t("Hãy đặt lại bộ lọc để xem toàn bộ phòng nghỉ tại Chian Homes.", "Reset filters to view all Chian Homes rooms.")}</p>
                <button class="btn btn-primary btn-sm" id="resetRoomsBtn">${t("Đặt lại bộ lọc", "Reset filters")}</button>
              </div>`
      }
    `;

    el.querySelector("#toggleCompareBtn").onclick = () => {
      state.showCompare = !state.showCompare;
      renderRooms();
    };
    el.querySelectorAll("[data-rbranch]").forEach((btn) => {
      btn.onclick = () => {
        state.roomBranch = btn.getAttribute("data-rbranch");
        renderRooms();
      };
    });
    el.querySelectorAll("[data-rcap]").forEach((btn) => {
      btn.onclick = () => {
        state.roomCapacity = btn.getAttribute("data-rcap");
        renderRooms();
      };
    });
    const roomsHotelBtn = el.querySelector("#roomsBookHotelBtn");
    if (roomsHotelBtn) {
      roomsHotelBtn.onclick = () => {
        state.bookingTab = "kiotviet_hotel";
        switchTab("booking");
      };
    }
    const resetBtn = el.querySelector("#resetRoomsBtn");
    if (resetBtn) {
      resetBtn.onclick = () => {
        state.roomBranch = "ALL";
        state.roomCapacity = "ANY";
        renderRooms();
      };
    }
    bindRoomCardActions(el);
  }

  function openRoomModal(roomId) {
    const raw = DATA.rooms.find((x) => x.id === roomId);
    if (!raw) return;
    const r = roomObj(raw);
    const branch = branchObj(DATA.branches.find((b) => b.id === r.branchId) || DATA.branches[0]);
    state.modalGallery = r.galleryImages && r.galleryImages.length ? r.galleryImages : [r.image];
    state.modalGalleryIdx = 0;

    const modalBody = document.getElementById("detailModalContent");
    modalBody.innerHTML = `
      <div class="carousel-wrap">
        <img id="modalCarouselImg" src="${esc(state.modalGallery[0])}" alt="${esc(r.name)}" />
        ${
          state.modalGallery.length > 1
            ? `<button class="carousel-nav prev" id="modalPrev">❮</button>
               <button class="carousel-nav next" id="modalNext">❯</button>`
            : ""
        }
        <span class="badge branch-img-badge" style="top:auto; bottom:12px; left:12px;" id="modalImgCounter">
          1 / ${state.modalGallery.length}
        </span>
      </div>
      <div class="modal-body" style="padding-top:20px;">
        <div style="display:flex; justify-content:space-between; align-items:flex-start; gap:12px; flex-wrap:wrap;">
          <div>
            <p class="eyebrow">${esc(branch.name)} &bull; ${r.roomCount} ${t("PHÒNG", "UNITS")}</p>
            <h2 class="section-title">${esc(r.name)}</h2>
          </div>
          <div style="text-align:right;">
            <div class="price-main" style="font-size:22px;">${formatVnd(r.pricePerNightVnd)}</div>
            <div style="font-size:12px; color:var(--text-muted);">${t("/ đêm", "/ night")}</div>
          </div>
        </div>
        <p style="color:var(--text-muted); margin:12px 0;">${esc(r.description)}</p>
        <div class="room-specs" style="margin-bottom:14px;">
          <span class="spec-pill">📐 ${r.areaSqm} m²</span>
          <span class="spec-pill">👤 ${t("Tối đa", "Up to")} ${r.maxGuests}</span>
          <span class="spec-pill">🛏 ${esc(r.bedSummary)}</span>
          <span class="spec-pill">🌿 ${esc(r.viewType)}</span>
        </div>
        <h4 style="margin:14px 0 8px;">${t("Tiện nghi đi kèm trong phòng", "In-room amenities")}</h4>
        <ul class="bullet-list">${r.amenities.map((a) => `<li>${esc(a)}</li>`).join("")}</ul>
        <p style="font-size:13px; color:var(--text-muted); margin:14px 0;">
          <strong>${t("Địa chỉ:", "Address:")}</strong> ${esc(branch.address)} &bull; ${t("Nhận phòng 14:00 • Trả phòng 12:00", "Check-in 14:00 • Check-out 12:00")}
        </p>
        <div style="display:flex; gap:10px; flex-wrap:wrap;">
          <button class="btn btn-primary" id="modalBookRoomBtn">${t("Chọn đặt phòng này", "Book this room")}</button>
          <a class="btn btn-secondary" href="${esc(DATA.meta.kiotVietUrl)}" target="_blank" rel="noopener">${t("Đặt phòng trực tuyến ↗", "Book online ↗")}</a>
        </div>
      </div>
    `;

    const imgEl = modalBody.querySelector("#modalCarouselImg");
    const cntEl = modalBody.querySelector("#modalImgCounter");
    const updateSlide = () => {
      imgEl.src = state.modalGallery[state.modalGalleryIdx];
      cntEl.textContent = `${state.modalGalleryIdx + 1} / ${state.modalGallery.length}`;
    };
    const prev = modalBody.querySelector("#modalPrev");
    const next = modalBody.querySelector("#modalNext");
    if (prev) {
      prev.onclick = () => {
        state.modalGalleryIdx = (state.modalGalleryIdx - 1 + state.modalGallery.length) % state.modalGallery.length;
        updateSlide();
      };
    }
    if (next) {
      next.onclick = () => {
        state.modalGalleryIdx = (state.modalGalleryIdx + 1) % state.modalGallery.length;
        updateSlide();
      };
    }
    modalBody.querySelector("#modalBookRoomBtn").onclick = () => {
      closeModal();
      state.bookingRoomId = r.id;
      state.bookingTab = "kiotviet";
      switchTab("booking");
    };
    openModal();
  }

  // ---------- 3. GALLERY (3 Branch Tabs Only + Looping Video Cover) ----------
  function renderGallery() {
    const el = document.getElementById("tab-gallery");
    if (!["CHIAN_1", "CHIAN_2", "CHIAN_HOTEL"].includes(state.galBranch)) {
      state.galBranch = "CHIAN_1";
    }
    const isHotelTab = state.galBranch === "CHIAN_HOTEL";
    const uniqueAll = DATA.gallery.filter((p) => !p.dupInAll);
    const chian1Count = uniqueAll.filter((p) => p.branchId === "CHIAN_1").length;
    const chian2Count = uniqueAll.filter((p) => p.branchId === "CHIAN_2").length;
    const hotelPhotos = uniqueAll.filter((p) => p.branchId === "CHIAN_HOTEL");

    const branchFiltered = DATA.gallery.filter((p) => p.branchId === state.galBranch);
    const branchUniqueAll = branchFiltered.filter((p) => !p.dupInAll);
    const albumsAvailable = ["ALL", ...new Set(branchFiltered.map((p) => p.album))];
    if (!albumsAvailable.includes(state.galAlbum)) state.galAlbum = "ALL";

    const finalPhotos =
      state.galAlbum === "ALL" ? branchUniqueAll : branchFiltered.filter((p) => p.album === state.galAlbum);
    const visible = finalPhotos.slice(0, state.galLimit);

    const galVideo = (DATA.meta.galleryVideo || "assets/video/chian_gallery_cover.mp4") + "?v=42";
    const galPoster = (DATA.meta.galleryPoster || "assets/img/chian_gallery_poster.jpg") + "?v=42";

    el.innerHTML = `
      <div class="gallery-cover">
        <video id="galleryCoverVideo" class="gallery-cover-video cover-autoplay-video" autoplay muted loop playsinline webkit-playsinline preload="auto" disablepictureinpicture disableremoteplayback poster="${esc(galPoster)}" aria-label="Chian Homes Gallery">
          <source src="${esc(galVideo)}" type="video/mp4" />
        </video>
        <div class="gallery-cover-overlay"></div>
        <div class="gallery-cover-inner">
          <p class="eyebrow" style="color:rgba(255,248,240,0.85);">NINH BÌNH • HOA LƯ &amp; HANG MÚA</p>
          <h1>Chian Homes</h1>
          <p style="margin:0; font-size:13px; letter-spacing:0.14em; text-transform:uppercase; opacity:0.9;">
            ${t(`BỘ SƯU TẬP ${uniqueAll.length} ẢNH HD THỰC TẾ`, `${uniqueAll.length} HD AUTHENTIC PHOTOGRAPHS`)}
          </p>
        </div>
      </div>

      <div class="gallery-toolbar">
        <div class="gallery-toolbar-top">
          <div class="chip-row">
            ${[
              ["CHIAN_1", `Chian Homestay (${chian1Count})`],
              ["CHIAN_HOTEL", hotelPhotos.length ? `Chian Boutique Hotel&Cafe (${hotelPhotos.length})` : t("Chian Boutique Hotel&Cafe (Sắp cập nhật)", "Chian Boutique Hotel&Cafe (Soon)")],
              ["CHIAN_2", `Chian Dorm&Cafe Hang Múa (${chian2Count})`],
            ]
              .map(
                ([k, lbl]) =>
                  `<button class="chip ${state.galBranch === k ? "active" : ""}" data-gbranch="${k}">${esc(lbl)}</button>`
              )
              .join("")}
          </div>
        </div>
        ${
          !isHotelTab || hotelPhotos.length
            ? (() => {
                const activeAlbumCount =
                  state.galAlbum === "ALL"
                    ? branchUniqueAll.length
                    : branchFiltered.filter((p) => p.album === state.galAlbum).length;
                return `<div class="album-dropdown ${state.galAlbumOpen ? "open" : ""}" id="galAlbumDropdown">
                  <button type="button" class="album-dropdown-trigger" id="galAlbumTrigger" aria-haspopup="listbox" aria-expanded="${state.galAlbumOpen ? "true" : "false"}">
                    <span>${t("Album", "Album")}: ${esc(albumLabel(state.galAlbum))} (${activeAlbumCount})</span>
                    <span class="album-dropdown-caret" aria-hidden="true">▾</span>
                  </button>
                  <div class="album-dropdown-menu" role="listbox" aria-label="${t("Chọn album ảnh", "Select photo album")}">
                    ${albumsAvailable
                      .map((a) => {
                        const cnt = a === "ALL" ? branchUniqueAll.length : branchFiltered.filter((p) => p.album === a).length;
                        const isActive = state.galAlbum === a;
                        return `<button type="button" role="option" aria-selected="${isActive ? "true" : "false"}" class="album-dropdown-item ${isActive ? "active" : ""}" data-galbum="${esc(a)}">
                          <span>${isActive ? "✓ " : ""}${esc(albumLabel(a))}</span>
                          <span class="album-count-pill">${cnt}</span>
                        </button>`;
                      })
                      .join("")}
                  </div>
                </div>`;
              })()
            : ""
        }
      </div>

      ${
        isHotelTab && hotelPhotos.length === 0
          ? `<div class="card hotel-placeholder-card">
              <span class="badge badge-coming-soon">${t("Sắp đi vào hoạt động", "Opening soon")}</span>
              <h2 class="section-title">Chian Boutique Hotel&amp;Cafe</h2>
              <p style="max-width:560px; margin:0; color:var(--text-muted); font-size:14px;">
                ${t(
                  "Bộ sưu tập ảnh thực tế của Chian Boutique Hotel&Cafe (75 Đường Trịnh Tú, Trung tâm Hoa Lư — cách Phố cổ Hoa Lư 950m) đang được hoàn thiện và sẽ sớm được cập nhật tại đây.",
                  "Authentic photography for Chian Boutique Hotel&Cafe (75 Trinh Tu St, Central Hoa Lu — 950m from Hoa Lu Old Town) is being prepared and will be published here soon."
                )}
              </p>
              <div class="hotel-placeholder-preview">
                <img src="assets/img/chian_hotel_facade.jpg?v=44" alt="Chian Boutique Hotel&amp;Cafe" />
                <div class="hotel-placeholder-overlay">${t("Ảnh thực tế Chian Boutique Hotel&Cafe đang cập nhật", "Chian Boutique Hotel&Cafe Gallery Coming Soon")}</div>
              </div>
              <div style="display:flex; gap:10px; flex-wrap:wrap; justify-content:center; margin-top:4px;">
                <button class="btn btn-primary" id="hotelGalleryBookBtn">${t("Đặt phòng Chian Hotel", "Book Chian Hotel")}</button>
                <a class="btn btn-outline" href="https://maps.app.goo.gl/zynbY59mpFyYX5Pt5" target="_blank" rel="noopener">${t("Xem vị trí 75 Trịnh Tú ↗", "View 75 Trinh Tu Map ↗")}</a>
              </div>
            </div>`
          : `<div class="gallery-grid editorial">
              ${visible
                .map(
                  (p, idx) => `
                  <div class="gallery-item" data-gal-idx="${idx}">
                    <img src="${esc(p.image)}" alt="${esc(p.title)}" loading="lazy" />
                    <div class="gallery-caption">${esc(isEn() ? albumLabel(p.album) : p.title)}</div>
                  </div>`
                )
                .join("")}
            </div>
            ${
              finalPhotos.length > state.galLimit
                ? `<div class="load-more-wrap">
                    <button class="btn btn-primary" id="galLoadMoreBtn">
                      ${t(`Xem thêm ảnh (${finalPhotos.length - state.galLimit} ảnh còn lại)`, `Load more (${finalPhotos.length - state.galLimit} remaining)`)}
                    </button>
                  </div>`
                : ""
            }`
      }
    `;

    initCoverVideo(el.querySelector("#galleryCoverVideo"));

    el.querySelectorAll("[data-gbranch]").forEach((btn) => {
      btn.onclick = () => {
        state.galBranch = btn.getAttribute("data-gbranch");
        state.galAlbum = "ALL";
        state.galAlbumOpen = false;
        state.galLimit = 36;
        renderGallery();
      };
    });
    const albumDropdown = el.querySelector("#galAlbumDropdown");
    const albumTrigger = el.querySelector("#galAlbumTrigger");
    if (albumDropdown && albumTrigger) {
      albumTrigger.onclick = (e) => {
        e.stopPropagation();
        state.galAlbumOpen = !state.galAlbumOpen;
        albumDropdown.classList.toggle("open", state.galAlbumOpen);
        albumTrigger.setAttribute("aria-expanded", state.galAlbumOpen ? "true" : "false");
      };
    }
    el.querySelectorAll("[data-galbum]").forEach((btn) => {
      btn.onclick = (e) => {
        e.stopPropagation();
        state.galAlbum = btn.getAttribute("data-galbum");
        state.galAlbumOpen = false;
        state.galLimit = 36;
        renderGallery();
      };
    });
    el.querySelectorAll("[data-glayout]").forEach((btn) => {
      btn.onclick = () => {
        state.galLayout = btn.getAttribute("data-glayout");
        renderGallery();
      };
    });
    const more = el.querySelector("#galLoadMoreBtn");
    if (more) {
      more.onclick = () => {
        state.galLimit += 48;
        renderGallery();
      };
    }
    const hotelBookBtn = el.querySelector("#hotelGalleryBookBtn");
    if (hotelBookBtn) {
      hotelBookBtn.onclick = () => {
        state.bookingTab = "kiotviet_hotel";
        switchTab("booking");
      };
    }
    el.querySelectorAll("[data-gal-idx]").forEach((item) => {
      item.onclick = () => openLightbox(finalPhotos, Number(item.getAttribute("data-gal-idx")));
    });
  }

  // ---------- 4. BOOKING (Full-viewport single-scroll embedded KiotViet portal) ----------
  function syncBookingViewportHeight() {
    const vv = window.visualViewport;
    const h = vv && vv.scale <= 1.01 ? Math.floor(vv.height) : window.innerHeight;
    if (h > 0) {
      document.documentElement.style.setProperty("--booking-vh", `${h}px`);
    }
  }

  function initBookingViewportSync() {
    const onResize = () => {
      syncBookingViewportHeight();
    };
    window.addEventListener("resize", onResize, { passive: true });
    window.addEventListener("orientationchange", () => {
      syncBookingViewportHeight();
      setTimeout(syncBookingViewportHeight, 120);
      setTimeout(syncBookingViewportHeight, 350);
    });
    if (window.visualViewport) {
      window.visualViewport.addEventListener("resize", onResize, { passive: true });
      window.visualViewport.addEventListener("scroll", onResize, { passive: true });
    }
    syncBookingViewportHeight();
  }

  function renderBooking() {
    syncBookingViewportHeight();
    const el = document.getElementById("tab-booking");
    const hotelKiotUrl = DATA.meta.chianHotelKiotVietUrl || "https://bookhotel.kiotviet.vn/chianhotel";
    const isHotelKiot = state.bookingTab === "kiotviet_hotel";
    const activeKiotUrl = isHotelKiot ? hotelKiotUrl : DATA.meta.kiotVietUrl;

    el.innerHTML = `
      <div class="kiotviet-topbar">
        <div class="kiotviet-topbar-inner">
          <button type="button" class="booking-back-btn" id="bookingBackBtn" aria-label="${t("Quay lại", "Back")}">
            <span aria-hidden="true">←</span>
            <span class="booking-back-label">${t("Quay lại", "Back")}</span>
          </button>
          <div class="segmented-tabs kiotviet-branch-tabs">
            <button class="seg-btn ${!isHotelKiot ? "active" : ""}" data-btab="kiotviet">${t("Chian Homestay", "Chian Homestay")}</button>
            <button class="seg-btn ${isHotelKiot ? "active" : ""}" data-btab="kiotviet_hotel">${t("Chian Hotel", "Chian Hotel")}</button>
          </div>
          <a class="booking-ext-btn" href="${esc(activeKiotUrl)}" target="_blank" rel="noopener" title="${t("Mở trang đặt phòng trong tab mới", "Open booking in new tab")}">
            <span class="booking-ext-label">${t("Mở tab mới", "New tab")}</span>
            <span aria-hidden="true">↗</span>
          </a>
        </div>
      </div>

      <div class="kiotviet-fullbleed">
        <iframe
          src="${esc(activeKiotUrl)}"
          title="${isHotelKiot ? "Đặt phòng Chian Hotel" : "Đặt phòng Chian Homestay"}"
          loading="eager"
          referrerpolicy="no-referrer-when-downgrade"
          allow="payment *; geolocation *"
        ></iframe>
      </div>
    `;

    const backBtn = el.querySelector("#bookingBackBtn");
    if (backBtn) {
      backBtn.onclick = () => {
        const dest = state.prevTab && state.prevTab !== "booking" ? state.prevTab : "home";
        switchTab(dest);
      };
    }

    el.querySelectorAll("[data-btab]").forEach((btn) => {
      btn.onclick = () => {
        state.bookingTab = btn.getAttribute("data-btab") === "kiotviet_hotel" ? "kiotviet_hotel" : "kiotviet";
        renderBooking();
      };
    });
  }

  // ---------- 5. VIETNAM HISTORY (Clean: no Vàng Son references, auto-advancing 5-photo slideshows) ----------
  function startHistoryCardSlideshow(containerEl) {
    stopHistoryCardSlideshow();
    const wraps = Array.from(containerEl.querySelectorAll(".history-card-img[data-hist-slides]"));
    if (!wraps.length) return;
    const states = wraps
      .map((wrap, idx) => {
        let slides = [];
        try {
          slides = JSON.parse(wrap.getAttribute("data-hist-slides") || "[]");
        } catch {
          slides = [];
        }
        return {
          wrap,
          img: wrap.querySelector("img"),
          badge: wrap.querySelector(".hist-photo-count"),
          dots: Array.from(wrap.querySelectorAll(".hist-card-dot")),
          slides,
          index: 0,
          offset: idx % 3,
          hovered: false,
        };
      })
      .filter((s) => s.img && s.slides.length > 1);

    states.forEach((s) => {
      s.wrap.addEventListener("mouseenter", () => { s.hovered = true; });
      s.wrap.addEventListener("mouseleave", () => { s.hovered = false; });
    });

    let tick = 0;
    state.histCardTimer = setInterval(() => {
      if (state.activeTab !== "history" || document.hidden) return;
      const modalOpen = document.getElementById("detailModal")?.classList.contains("open");
      const lbOpen = document.getElementById("lightbox")?.classList.contains("open");
      if (modalOpen || lbOpen) return;

      const phase = tick % 3;
      tick += 1;
      states.forEach((s) => {
        if (s.hovered || s.offset !== phase) return;
        const rect = s.wrap.getBoundingClientRect();
        if (rect.bottom < -60 || rect.top > window.innerHeight + 60) return;

        s.index = (s.index + 1) % s.slides.length;
        const nextSrc = s.slides[s.index];
        s.img.classList.add("is-fading");
        setTimeout(() => {
          s.img.removeAttribute("data-hist-fallback");
          s.img.src = nextSrc;
          s.img.classList.remove("is-fading");
          if (s.badge) s.badge.textContent = `${s.index + 1}/${s.slides.length}`;
          s.dots.forEach((d, di) => d.classList.toggle("active", di === s.index));
        }, 160);
      });
    }, 1450);
  }

  function renderHistory() {
    stopHistoryCardSlideshow();
    const el = document.getElementById("tab-history");
    const H = DATA.history;

    const eraLabel = (g) => {
      if (g === "ALL") return t("Tất cả", "All");
      if (g === "ANCIENT") return t("Dựng nước", "Founding");
      if (g === "MEDIEVAL") return t("Trung đại", "Dynasties");
      return t("Cận – Hiện đại", "Modern");
    };
    const regionLabel = (r) => {
      if (r === "ALL") return t("Tất cả", "All");
      if (r === "HOA_LU") return t("Hoa Lư – NB", "Hoa Lu – NB");
      if (r === "NORTH") return t("Miền Bắc", "North");
      if (r === "CENTRAL") return t("Miền Trung", "Central");
      return t("Miền Nam", "South");
    };
    const srcTagLabel = (s) => {
      if (s === "OFFICIAL_HISTORY") return t("Chính sử", "Official History");
      if (s === "ANECDOTE") return t("Giai thoại", "Anecdote");
      return t("Truyền thuyết", "Legend");
    };
    const renderDots = (imgs) =>
      imgs.length > 1
        ? `<span class="hist-card-dots" aria-hidden="true">${imgs
            .map((_, di) => `<span class="hist-card-dot ${di === 0 ? "active" : ""}"></span>`)
            .join("")}</span>`
        : "";

    let bodyHtml = "";
    if (state.historySubTab === "timeline") {
      const items =
        state.historyEra === "ALL" ? H.chapters : H.chapters.filter((c) => c.eraGroup === state.historyEra);
      bodyHtml = `
        <div class="chip-row" style="margin-bottom:16px;">
          ${["ALL", "ANCIENT", "MEDIEVAL", "MODERN"]
            .map((e) => `<button class="chip ${state.historyEra === e ? "active" : ""}" data-hera="${e}">${eraLabel(e)}</button>`)
            .join("")}
        </div>
        <div class="grid-3">
          ${items
            .map((c) => {
              const slides = c.images && c.images.length ? c.images : [c.image];
              return `
              <article class="card chapter-card ${c.highlightHoaLu ? "hoa-lu-highlight" : ""}" data-open-chapter="${esc(c.id)}">
                <div class="history-card-img" data-hist-slides="${esc(JSON.stringify(slides))}">
                  <img src="${esc(slides[0])}" alt="${esc(isEn() ? c.titleEn : c.titleVi)}" loading="lazy" data-hist-img="1" />
                  <span class="badge branch-img-badge">${esc(c.orderLabel)} &bull; ${esc(c.yearSpan)}</span>
                  ${renderDots(slides)}
                  ${slides.length > 1 ? `<span class="badge hist-photo-count">1/${slides.length}</span>` : ""}
                  ${c.highlightHoaLu ? `<span class="badge badge-gold branch-img-badge" style="left:auto; right:12px;">★ Hoa Lư</span>` : ""}
                </div>
                <div class="history-card-body">
                  <h3 class="branch-title" style="font-size:17.5px;">${esc(isEn() ? c.titleEn : c.titleVi)}</h3>
                  <p style="margin:0; font-size:12px; color:var(--secondary); font-weight:600;">${esc(isEn() ? c.capitalEn : c.capitalVi)}</p>
                  <p style="margin:4px 0 0; font-size:13px; color:var(--text-muted);">${esc(isEn() ? c.summaryEn : c.summaryVi)}</p>
                </div>
              </article>`;
            })
            .join("")}
        </div>
      `;
    } else if (state.historySubTab === "figures") {
      bodyHtml = `
        <div class="grid-3">
          ${H.figures
            .map((f) => {
              const slides = f.images && f.images.length ? f.images : [f.image];
              return `
              <article class="card chapter-card ${f.highlightHoaLu ? "hoa-lu-highlight" : ""}" data-open-figure="${esc(f.id)}">
                <div class="history-card-img history-figure-img" data-hist-slides="${esc(JSON.stringify(slides))}">
                  <img src="${esc(slides[0])}" alt="${esc(isEn() ? f.nameEn : f.nameVi)}" loading="lazy" data-hist-img="1" />
                  <span class="badge branch-img-badge ${f.sourceTag === "OFFICIAL_HISTORY" ? "badge-olive" : "badge-secondary"}">${esc(srcTagLabel(f.sourceTag))}</span>
                  ${renderDots(slides)}
                  ${slides.length > 1 ? `<span class="badge hist-photo-count">1/${slides.length}</span>` : ""}
                </div>
                <div class="history-card-body">
                  <h3 class="branch-title" style="font-size:17.5px;">${esc(isEn() ? f.nameEn : f.nameVi)}</h3>
                  <p style="margin:0; font-size:12px; color:var(--secondary); font-weight:600;">${esc(isEn() ? f.dynastyEn : f.dynastyVi)} &bull; ${esc(f.years)}</p>
                  <p style="margin:4px 0 0; font-size:13px; color:var(--text-muted);">${esc(isEn() ? f.roleEn : f.roleVi)}</p>
                </div>
              </article>`;
            })
            .join("")}
        </div>
      `;
    } else if (state.historySubTab === "heritage") {
      const items =
        state.historyRegion === "ALL" ? H.sites : H.sites.filter((s) => s.region === state.historyRegion);
      bodyHtml = `
        <div class="chip-row" style="margin-bottom:16px;">
          ${["ALL", "HOA_LU", "NORTH", "CENTRAL", "SOUTH"]
            .map((r) => `<button class="chip ${state.historyRegion === r ? "active" : ""}" data-hreg="${r}">${regionLabel(r)}</button>`)
            .join("")}
        </div>
        <div class="grid-3">
          ${items
            .map((s) => {
              const slides = s.images && s.images.length ? s.images : [s.image];
              return `
              <article class="card chapter-card ${s.region === "HOA_LU" ? "hoa-lu-highlight" : ""}" data-open-site="${esc(s.id)}">
                <div class="history-card-img" data-hist-slides="${esc(JSON.stringify(slides))}">
                  <img src="${esc(slides[0])}" alt="${esc(isEn() ? s.nameEn : s.nameVi)}" loading="lazy" data-hist-img="1" />
                  <span class="badge branch-img-badge">${esc(regionLabel(s.region))}</span>
                  ${renderDots(slides)}
                  ${slides.length > 1 ? `<span class="badge hist-photo-count">1/${slides.length}</span>` : ""}
                  ${s.isNationalTreasure ? `<span class="badge badge-gold branch-img-badge" style="left:auto; right:12px;">${t("Bảo vật QG", "Treasure")}</span>` : ""}
                </div>
                <div class="history-card-body">
                  <h3 class="branch-title" style="font-size:17.5px;">${esc(isEn() ? s.nameEn : s.nameVi)}</h3>
                  <p style="margin:0; font-size:12px; color:var(--secondary); font-weight:600;">${esc(isEn() ? s.locationEn : s.locationVi)}</p>
                  <p class="hist-card-excerpt">${esc((isEn() ? s.descriptionEn : s.descriptionVi).split(/\n\n+/)[0])}</p>
                </div>
              </article>`;
            })
            .join("")}
        </div>
      `;
    } else {
      const total = H.quiz.length;
      if (state.quizFinished) {
        bodyHtml = `
          <div class="card quiz-box" style="text-align:center;">
            <p class="eyebrow">${t("Hoàn thành trắc nghiệm", "Quiz complete")}</p>
            <h2 class="section-title" style="font-size:36px; margin:8px 0;">${state.quizScore} / ${total}</h2>
            <p style="color:var(--text-muted); margin-bottom:20px;">
              ${
                state.quizScore >= Math.ceil(total * 0.8)
                  ? t("Xuất sắc! Bạn rất am hiểu lịch sử Việt Nam & Cố đô Hoa Lư.", "Outstanding! You know Vietnamese & Hoa Lu history deeply.")
                  : t("Làm tốt lắm! Thử lại để chinh phục điểm tối đa nhé.", "Great try! Play again to aim for a perfect score.")
              }
            </p>
            <button class="btn btn-primary" id="quizRestartBtn">${t("Làm lại từ đầu", "Restart quiz")}</button>
          </div>
        `;
      } else {
        const q = H.quiz[state.quizIndex];
        const opts = isEn() ? q.optionsEn : q.optionsVi;
        bodyHtml = `
          <div class="card quiz-box">
            <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:10px; font-size:12.5px; color:var(--text-muted);">
              <strong>${t(`Câu ${state.quizIndex + 1} / ${total}`, `Question ${state.quizIndex + 1} / ${total}`)}</strong>
              <span>${t("Điểm:", "Score:")} <strong>${state.quizScore}</strong></span>
            </div>
            <h3 class="section-title" style="font-size:21px; margin-bottom:16px;">${esc(isEn() ? q.questionEn : q.questionVi)}</h3>
            <div style="display:flex; flex-direction:column; gap:10px;">
              ${opts
                .map((opt, idx) => {
                  let cls = "";
                  if (state.quizSelected !== null) {
                    if (idx === q.correctIndex) cls = "correct";
                    else if (idx === state.quizSelected) cls = "wrong";
                  }
                  return `<button class="quiz-option ${cls}" data-qopt="${idx}" ${state.quizSelected !== null ? "disabled" : ""}>${esc(opt)}</button>`;
                })
                .join("")}
            </div>
            ${
              state.quizSelected !== null
                ? `<div style="margin-top:16px; padding:14px; border-radius:12px; background:var(--surface-mid); font-size:13.5px;">
                    <strong>${state.quizSelected === q.correctIndex ? t("✓ Chính xác!", "✓ Correct!") : t("✗ Chưa đúng", "✗ Not quite")}</strong>
                    <p style="margin:4px 0 12px; color:var(--text-muted);">${esc(isEn() ? q.explanationEn : q.explanationVi)}</p>
                    <button class="btn btn-primary btn-sm" id="quizNextBtn">${state.quizIndex + 1 < total ? t("Câu tiếp theo →", "Next question →") : t("Xem kết quả", "View score")}</button>
                  </div>`
                : ""
            }
          </div>
        `;
      }
    }

    el.innerHTML = `
      <div class="history-hero">
        <img src="assets/img/hist_den_vua_dinh.jpg" alt="Cố đô Hoa Lư" data-hist-img="1" />
        <div class="history-hero-overlay"></div>
        <div class="history-hero-body">
          <p class="eyebrow" style="color:var(--gold);">${t("SỬ VIỆT • CỐ ĐÔ HOA LƯ", "VIETNAM HISTORY • HOA LU CAPITAL")}</p>
          <h1 class="page-title" style="color:#fff8f0;">${t("Hành trình ngàn năm dựng nước & giữ nước", "A thousand-year journey of heritage")}</h1>
          <p style="margin:6px 0 0; opacity:0.9; font-size:14px;">${t(
            `${H.chapters.length} hồi sử • ${H.figures.length} nhân vật • ${H.sites.length} di tích & ảnh thật tự động chuyển đổi`,
            `${H.chapters.length} chapters • ${H.figures.length} figures • ${H.sites.length} heritage sites with auto-slideshow`
          )}</p>
        </div>
      </div>

      <div style="margin:20px 0 18px;">
        <div class="segmented-tabs">
          <button class="seg-btn ${state.historySubTab === "timeline" ? "active" : ""}" data-htab="timeline">${t("Dòng thời gian", "Timeline")}</button>
          <button class="seg-btn ${state.historySubTab === "figures" ? "active" : ""}" data-htab="figures">${t("Nhân vật", "Figures")}</button>
          <button class="seg-btn ${state.historySubTab === "heritage" ? "active" : ""}" data-htab="heritage">${t("Di tích & Di vật", "Heritage")}</button>
          <button class="seg-btn ${state.historySubTab === "quiz" ? "active" : ""}" data-htab="quiz">${t("Trắc nghiệm", "Quiz")}</button>
        </div>
      </div>

      ${bodyHtml}
    `;

    el.querySelectorAll("[data-htab]").forEach((btn) => {
      btn.onclick = () => { state.historySubTab = btn.getAttribute("data-htab"); renderHistory(); };
    });
    el.querySelectorAll("[data-hera]").forEach((btn) => {
      btn.onclick = () => { state.historyEra = btn.getAttribute("data-hera"); renderHistory(); };
    });
    el.querySelectorAll("[data-hreg]").forEach((btn) => {
      btn.onclick = () => { state.historyRegion = btn.getAttribute("data-hreg"); renderHistory(); };
    });
    el.querySelectorAll("[data-open-chapter]").forEach((card) => {
      card.onclick = () => openHistoryModal("chapter", card.getAttribute("data-open-chapter"));
    });
    el.querySelectorAll("[data-open-figure]").forEach((card) => {
      card.onclick = () => openHistoryModal("figure", card.getAttribute("data-open-figure"));
    });
    el.querySelectorAll("[data-open-site]").forEach((card) => {
      card.onclick = () => openHistoryModal("site", card.getAttribute("data-open-site"));
    });
    el.querySelectorAll("[data-qopt]").forEach((btn) => {
      btn.onclick = () => {
        const idx = Number(btn.getAttribute("data-qopt"));
        state.quizSelected = idx;
        if (idx === H.quiz[state.quizIndex].correctIndex) state.quizScore += 1;
        renderHistory();
      };
    });
    const nextBtn = el.querySelector("#quizNextBtn");
    if (nextBtn) {
      nextBtn.onclick = () => {
        if (state.quizIndex + 1 < H.quiz.length) {
          state.quizIndex += 1;
          state.quizSelected = null;
        } else {
          state.quizFinished = true;
        }
        renderHistory();
      };
    }
    const restartBtn = el.querySelector("#quizRestartBtn");
    if (restartBtn) {
      restartBtn.onclick = () => {
        state.quizIndex = 0;
        state.quizSelected = null;
        state.quizScore = 0;
        state.quizFinished = false;
        renderHistory();
      };
    }

    startHistoryCardSlideshow(el);
  }

  function openHistoryModal(type, id) {
    stopHistoryModalSlideshow();
    state.histModalPaused = false;
    const H = DATA.history;
    const modalBody = document.getElementById("detailModalContent");
    let itemTitle = "";
    let imgs = [];
    let bodyContent = "";

    const renderRichParagraphs = (text) => {
      const paras = String(text || "")
        .split(/\n\n+/)
        .map((p) => p.trim())
        .filter(Boolean);
      return `<div class="hist-rich-text">${paras.map((p) => `<p>${esc(p)}</p>`).join("")}</div>`;
    };
    const renderBulletBox = (title, items) => {
      if (!items || !items.length) return "";
      return `
        <div class="hist-section-box">
          <div class="eyebrow" style="margin-bottom:8px;">${esc(title)}</div>
          <ul class="hist-bullet-list">${items.map((it) => `<li>${esc(it)}</li>`).join("")}</ul>
        </div>
      `;
    };

    if (type === "chapter") {
      const c = H.chapters.find((x) => x.id === id);
      if (!c) return;
      itemTitle = isEn() ? c.titleEn : c.titleVi;
      imgs = c.images && c.images.length ? c.images : [c.image];
      const milestones = isEn() ? c.keyMilestonesEn : c.keyMilestonesVi;
      const legacy = isEn() ? c.legacyEn : c.legacyVi;
      bodyContent = `
        <div class="modal-body" style="padding-top:16px;">
          <p class="eyebrow">${esc(c.orderLabel)} &bull; ${esc(c.yearSpan)} &bull; ${esc(isEn() ? c.capitalEn : c.capitalVi)}</p>
          <h2 class="section-title">${esc(itemTitle)}</h2>
          ${renderRichParagraphs(isEn() ? c.storyEn : c.storyVi)}
          ${renderBulletBox(t("Mốc lịch sử nổi bật", "Key historical milestones"), milestones)}
          <div class="grid-2" style="margin-top:14px;">
            <div class="card" style="padding:14px; background:var(--surface-mid);">
              <div class="eyebrow">${t("Việt Nam", "Vietnam")}</div>
              <div style="font-size:13.5px; line-height:1.55;">${esc(isEn() ? c.vietnamEventEn : c.vietnamEventVi)}</div>
            </div>
            <div class="card" style="padding:14px; background:var(--surface-mid);">
              <div class="eyebrow">${t("Thế giới cùng thời", "World context")}</div>
              <div style="font-size:13.5px; line-height:1.55;">${esc(isEn() ? c.worldEventEn : c.worldEventVi)}</div>
            </div>
          </div>
          ${
            legacy
              ? `<div class="hist-legacy-box">
                  <div class="eyebrow" style="margin-bottom:4px;">${t("Giá trị & Dấu ấn lịch sử", "Enduring legacy")}</div>
                  <p style="margin:0; font-size:13.5px; line-height:1.6;">${esc(legacy)}</p>
                </div>`
              : ""
          }
        </div>
      `;
    } else if (type === "figure") {
      const f = H.figures.find((x) => x.id === id);
      if (!f) return;
      itemTitle = isEn() ? f.nameEn : f.nameVi;
      imgs = f.images && f.images.length ? f.images : [f.image];
      const achievements = isEn() ? f.achievementsEn : f.achievementsVi;
      const quote = isEn() ? f.famousQuoteEn : f.famousQuoteVi;
      bodyContent = `
        <div class="modal-body" style="padding-top:16px;">
          <p class="eyebrow">${esc(isEn() ? f.dynastyEn : f.dynastyVi)} &bull; ${esc(f.years)}</p>
          <h2 class="section-title">${esc(itemTitle)}</h2>
          <p style="font-weight:600; color:var(--secondary); margin:6px 0 12px;">${esc(isEn() ? f.roleEn : f.roleVi)}</p>
          ${quote ? `<blockquote class="hist-quote-box">${esc(quote)}</blockquote>` : ""}
          ${renderRichParagraphs(isEn() ? f.bioEn : f.bioVi)}
          ${renderBulletBox(t("Công lao & Dấu ấn tiêu biểu", "Major achievements"), achievements)}
          <div class="card" style="padding:12px 14px; background:var(--surface-mid); font-size:13px; margin-top:14px; line-height:1.55;">
            <strong>${t("Ghi chú sử liệu:", "Historical note:")}</strong> ${esc(isEn() ? f.sourceNoteEn : f.sourceNoteVi)}
          </div>
        </div>
      `;
    } else {
      const s = H.sites.find((x) => x.id === id);
      if (!s) return;
      itemTitle = isEn() ? s.nameEn : s.nameVi;
      imgs = s.images && s.images.length ? s.images : [s.image];
      const highlights = isEn() ? s.highlightsEn : s.highlightsVi;
      const visitInfo = isEn() ? s.visitInfoEn : s.visitInfoVi;
      bodyContent = `
        <div class="modal-body" style="padding-top:16px;">
          <p class="eyebrow">${esc(isEn() ? s.locationEn : s.locationVi)} &bull; ${esc(isEn() ? s.periodEn : s.periodVi)}</p>
          <h2 class="section-title">${esc(itemTitle)}</h2>
          ${renderRichParagraphs(isEn() ? s.descriptionEn : s.descriptionVi)}
          ${renderBulletBox(t("Điểm đặc sắc không thể bỏ qua", "Notable highlights"), highlights)}
          ${
            visitInfo
              ? `<div class="hist-legacy-box">
                  <div class="eyebrow" style="margin-bottom:4px;">${t("Thông tin tham quan", "Visitor guide")}</div>
                  <p style="margin:0; font-size:13.5px; line-height:1.6;">${esc(visitInfo)}</p>
                </div>`
              : ""
          }
          <div class="card" style="padding:12px 14px; background:var(--tertiary-container); color:var(--on-tertiary-container); font-size:13px; margin-top:12px; line-height:1.55;">
            <strong>${t("Gợi ý cảm nhận:", "Observation tip:")}</strong> ${esc(isEn() ? s.observationTipEn : s.observationTipVi)}
          </div>
        </div>
      `;
    }

    state.modalGallery = imgs;
    state.modalGalleryIdx = 0;

    modalBody.innerHTML = `
      <div class="carousel-wrap hist-carousel-wrap ${type === "figure" ? "is-figure" : ""}">
        <img id="histCarouselImg" src="${esc(imgs[0])}" alt="${esc(itemTitle)}" style="cursor:zoom-in;" data-hist-img="1" />
        ${
          imgs.length > 1
            ? `<button class="carousel-nav prev" id="histModalPrev" aria-label="${t("Ảnh trước", "Previous photo")}">❮</button>
               <button class="carousel-nav next" id="histModalNext" aria-label="${t("Ảnh sau", "Next photo")}">❯</button>`
            : ""
        }
        ${imgs.length > 1 ? `<span class="badge branch-img-badge" style="top:auto; bottom:12px; left:12px;" id="histImgCounter">1 / ${imgs.length}</span>` : ""}
      </div>
      ${
        imgs.length > 1
          ? `<div class="hist-thumb-strip" role="tablist" aria-label="${t("Chọn ảnh minh họa", "Select photo")}">
              ${imgs
                .map(
                  (src, idx) => `
                  <button type="button" class="hist-thumb-btn ${idx === 0 ? "active" : ""}" data-hist-thumb="${idx}" aria-label="${esc(itemTitle)} — ${idx + 1}/${imgs.length}">
                    <img src="${esc(src)}" alt="${esc(itemTitle)} ${idx + 1}" data-hist-img="1" />
                  </button>`
                )
                .join("")}
            </div>`
          : ""
      }
      ${bodyContent}
    `;

    const mainImg = modalBody.querySelector("#histCarouselImg");
    const counter = modalBody.querySelector("#histImgCounter");
    const thumbBtns = modalBody.querySelectorAll("[data-hist-thumb]");

    const setHistPhoto = (nextIdx, animate = false) => {
      state.modalGalleryIdx = (nextIdx + imgs.length) % imgs.length;
      if (mainImg) {
        if (animate) {
          mainImg.classList.add("is-fading");
          setTimeout(() => {
            mainImg.removeAttribute("data-hist-fallback");
            mainImg.src = imgs[state.modalGalleryIdx];
            mainImg.classList.remove("is-fading");
          }, 150);
        } else {
          mainImg.removeAttribute("data-hist-fallback");
          mainImg.src = imgs[state.modalGalleryIdx];
        }
      }
      if (counter) counter.textContent = `${state.modalGalleryIdx + 1} / ${imgs.length}`;
      thumbBtns.forEach((b) => {
        b.classList.toggle("active", Number(b.getAttribute("data-hist-thumb")) === state.modalGalleryIdx);
      });
    };

    const prevBtn = modalBody.querySelector("#histModalPrev");
    const nextBtn = modalBody.querySelector("#histModalNext");
    if (prevBtn) prevBtn.onclick = () => setHistPhoto(state.modalGalleryIdx - 1);
    if (nextBtn) nextBtn.onclick = () => setHistPhoto(state.modalGalleryIdx + 1);
    thumbBtns.forEach((b) => {
      b.onclick = () => setHistPhoto(Number(b.getAttribute("data-hist-thumb")));
    });
    if (mainImg) {
      let histSwipeStartX = 0;
      let histSwipeStartY = 0;
      let histDidSwipe = false;
      mainImg.addEventListener(
        "touchstart",
        (e) => {
          if (e.touches.length !== 1) return;
          histSwipeStartX = e.touches[0].clientX;
          histSwipeStartY = e.touches[0].clientY;
          histDidSwipe = false;
        },
        { passive: true }
      );
      mainImg.addEventListener(
        "touchend",
        (e) => {
          if (imgs.length <= 1 || !e.changedTouches.length) return;
          const dx = e.changedTouches[0].clientX - histSwipeStartX;
          const dy = e.changedTouches[0].clientY - histSwipeStartY;
          if (Math.abs(dx) > 42 && Math.abs(dx) > Math.abs(dy) * 1.2) {
            histDidSwipe = true;
            setHistPhoto(state.modalGalleryIdx + (dx < 0 ? 1 : -1));
          }
        },
        { passive: true }
      );
      mainImg.onclick = () => {
        if (histDidSwipe) {
          histDidSwipe = false;
          return;
        }
        const list = imgs.map((src, i) => ({
          image: src,
          title: `${itemTitle} (${i + 1}/${imgs.length})`,
          album: "HISTORY",
        }));
        openLightbox(list, state.modalGalleryIdx);
      };
    }

    openModal();
  }

  // ---------- 6. CONTACT & INTERACTIVE NINH BINH MAP ----------
  function mercY(lat) {
    const rad = (lat * Math.PI) / 180;
    return Math.log(Math.tan(rad) + 1 / Math.cos(rad));
  }

  function projectPct(bounds, lat, lng) {
    const x = ((lng - bounds.lngWest) / (bounds.lngEast - bounds.lngWest)) * 100;
    const myN = mercY(bounds.latNorth);
    const myS = mercY(bounds.latSouth);
    const y = ((myN - mercY(lat)) / (myN - myS)) * 100;
    return { x, y };
  }

  function inBounds(bounds, lat, lng) {
    return lat >= bounds.latSouth && lat <= bounds.latNorth && lng >= bounds.lngWest && lng <= bounds.lngEast;
  }

  function renderDiscoveryMapSection(containerEl, mode = "contact") {
    if (!containerEl) return;
    destroyActiveLeafletMap();

    const spots = DATA.ninhBinhSpots;
    const selectedSpot = spots.find((s) => s.id === state.selectedSpotId) || spots[0];
    const originObj = DATA.maps.origins.find((o) => o.id === state.mapOrigin) || DATA.maps.origins[0];
    const bounds = DATA.maps.overview;
    const hasLeaflet = typeof window.L !== "undefined";
    const visibleSpots =
      state.mapCategory === "ALL" ? spots : spots.filter((s) => s.category === state.mapCategory);

    const originPt = projectPct(bounds, originObj.lat, originObj.lng);
    const spotPt = projectPct(bounds, selectedSpot.lat, selectedSpot.lng);
    const selKm = spotDistanceKm(selectedSpot, originObj.id);
    const selMin = minutesEst(selKm);
    const dirUrl = `https://www.google.com/maps/dir/?api=1&origin=${originObj.lat},${originObj.lng}&destination=${selectedSpot.lat},${selectedSpot.lng}&travelmode=driving`;
    const isHomeMode = mode === "home";

    containerEl.innerHTML = `
      <div class="section-header">
        <div>
          <p class="eyebrow">${t("Bản đồ vị trí • Toàn tỉnh Ninh Bình", "Location map • Ninh Binh Province")}</p>
          <h2 class="section-title">${t(
            isHomeMode ? "Bản đồ khám phá vị trí & điểm du lịch" : "Các địa điểm nổi tiếng tại Ninh Bình",
            isHomeMode ? "Location & Ninh Binh Discovery Map" : "Famous Attractions in Ninh Binh"
          )}</h2>
        </div>
      </div>

      <div class="card map-card">
        ${
          hasLeaflet
            ? `<div class="leaflet-map-viewport">
                <div class="leaflet-map-canvas" data-leaflet-canvas="1"></div>
                <div class="map-layer-toggle" role="group" aria-label="Map style">
                  <button type="button" class="map-layer-btn ${state.mapLayer === "road" ? "active" : ""}" data-map-layer="road">${t("Bản đồ", "Map")}</button>
                  <button type="button" class="map-layer-btn ${state.mapLayer === "satellite" ? "active" : ""}" data-map-layer="satellite">${t("Vệ tinh", "Satellite")}</button>
                </div>
                <div class="map-zoom-controls" aria-label="Map zoom controls">
                  <button type="button" class="map-zoom-btn" data-map-zoom="in" title="${t("Phóng to", "Zoom in")}">+</button>
                  <button type="button" class="map-zoom-btn" data-map-zoom="out" title="${t("Thu nhỏ", "Zoom out")}">−</button>
                  <button type="button" class="map-zoom-btn reset" data-map-zoom="reset" title="${t("Toàn tỉnh Ninh Bình", "Full Ninh Binh view")}">100%</button>
                </div>
              </div>`
            : `<div class="map-viewport-wrap">
                <div class="map-viewport" data-aspect="${bounds.aspectRatio}" style="aspect-ratio:${bounds.aspectRatio};">
                  <div class="map-stage ${state.mapZoom > 1 ? "zoomed" : ""}" style="--pin-scale:${(1 / state.mapZoom).toFixed(4)}; transform: translate(${state.mapPanX}px, ${state.mapPanY}px) scale(${state.mapZoom});">
                    <img src="${esc(bounds.image)}" alt="Bản đồ Ninh Bình" draggable="false" />
                    <svg class="map-route-svg" viewBox="0 0 100 100" preserveAspectRatio="none">
                      <line x1="${originPt.x}" y1="${originPt.y}" x2="${spotPt.x}" y2="${spotPt.y}" stroke="#c0392b" stroke-width="${Math.max(0.32, 0.65 / Math.sqrt(state.mapZoom))}" stroke-dasharray="1.8 1.2" />
                    </svg>
                    ${spots
                      .filter((s) => inBounds(bounds, s.lat, s.lng))
                      .map((s) => {
                        const pt = projectPct(bounds, s.lat, s.lng);
                        const active = s.id === selectedSpot.id;
                        return `
                          <button class="map-pin ${active ? "active" : ""}" style="left:${pt.x}%; top:${pt.y}%;" data-pin-spot="${esc(s.id)}" title="${esc(s.nameVi)}">
                            <span class="pin-dot spot ${active ? "active" : ""}"></span>
                            <span class="pin-label">${esc(SHORT_PIN_LABELS[s.id] || s.nameVi)}</span>
                          </button>`;
                      })
                      .join("")}
                    ${DATA.maps.origins
                      .filter((o) => inBounds(bounds, o.lat, o.lng))
                      .map((o) => {
                        const pt = projectPct(bounds, o.lat, o.lng);
                        const cls = o.id === "CHIAN_1" ? "origin-c1" : o.id === "CHIAN_2" ? "origin-c2" : "origin-ch";
                        const posCls = o.id === "CHIAN_HOTEL" ? "lbl-top-right" : "lbl-right";
                        const label = originName(o);
                        return `
                          <button class="map-pin origin ${posCls} ${o.id === originObj.id ? "active" : ""}" style="left:${pt.x}%; top:${pt.y}%;" data-pin-origin="${esc(o.id)}" title="${esc(label)}">
                            <span class="pin-dot ${cls}" aria-hidden="true">★</span>
                            <span class="pin-label">${esc(label)}</span>
                          </button>`;
                      })
                      .join("")}
                  </div>
                </div>
              </div>`
        }

        <!-- Origin comparison strip -->
        <div class="origin-compare-strip">
          ${DATA.maps.origins
            .map((o) => {
              const km = spotDistanceKm(selectedSpot, o.id);
              const min = minutesEst(km);
              const sub = isEn() ? (o.subEn || "") : (o.subVi || "");
              return `
                <button class="origin-compare-box ${o.id === originObj.id ? "active" : ""}" data-select-origin="${esc(o.id)}">
                  <div style="font-size:12.5px; font-weight:700;">${esc(originName(o))}</div>
                  ${sub ? `<div style="font-size:11px; opacity:0.78;">${esc(sub)}</div>` : ""}
                  <div style="font-size:18px; font-weight:800; margin-top:3px;">${km.toFixed(1)} km <span style="font-size:12px; font-weight:600; opacity:0.8;">(~${min} ${t("phút", "min")})</span></div>
                </button>`;
            })
            .join("")}
        </div>

        <!-- Selected Spot Detail -->
        <div class="selected-spot-panel">
          <div class="selected-spot-media">
            <img src="${esc(selectedSpot.image)}" alt="${esc(isEn() ? selectedSpot.nameEn : selectedSpot.nameVi)}" />
          </div>
          <div style="display:flex; flex-direction:column; gap:6px;">
            <div style="display:flex; gap:6px; flex-wrap:wrap; align-items:center;">
              <span class="badge badge-secondary">${esc(spotCatLabel(selectedSpot.category))}</span>
              <span class="badge badge-olive">${esc(isEn() ? selectedSpot.ticketEn : selectedSpot.ticketVi)}</span>
            </div>
            <h3 class="branch-title" style="font-size:21px;">${esc(isEn() ? selectedSpot.nameEn : selectedSpot.nameVi)}</h3>
            <p style="margin:0; font-size:13.5px; color:var(--text-muted);">${esc(isEn() ? selectedSpot.descriptionEn : selectedSpot.descriptionVi)}</p>
            <div style="font-size:12.5px; color:var(--text-muted);">
              🎟 ${esc(isEn() ? selectedSpot.ticketDetailEn : selectedSpot.ticketDetailVi)} &bull; 🕒 ${esc(isEn() ? selectedSpot.openHoursEn : selectedSpot.openHoursVi)}
            </div>
            <div style="margin-top:6px;">
              <a href="${esc(dirUrl)}" target="_blank" rel="noopener" class="btn btn-primary btn-sm">
                🧭 ${t(`Chỉ đường từ ${originName(originObj)} (${selKm.toFixed(1)} km • ~${selMin} phút) ↗`, `Directions from ${originName(originObj)} (${selKm.toFixed(1)} km • ~${selMin} min) ↗`)}
              </a>
            </div>
          </div>
        </div>
      </div>

      <!-- Category filter -->
      <div class="chip-row" style="margin:14px 0 10px;">
        ${["ALL", "HERITAGE", "NATURE", "SPIRITUAL", "CHECKIN"]
          .map(
            (c) =>
              `<button class="chip ${state.mapCategory === c ? "active" : ""}" data-spotcat="${c}">${esc(spotCatLabel(c))}</button>`
          )
          .join("")}
      </div>

      ${
        isHomeMode
          ? `<div class="home-spot-strip">
              ${visibleSpots
                .map((s) => {
                  const km = spotDistanceKm(s, originObj.id);
                  return `
                    <button type="button" class="home-spot-chip-card ${s.id === selectedSpot.id ? "active" : ""}" data-pick-spot="${esc(s.id)}">
                      <img src="${esc(s.image)}" alt="${esc(isEn() ? s.nameEn : s.nameVi)}" loading="lazy" />
                      <div class="home-spot-chip-meta">
                        <span class="home-spot-chip-name">${esc(isEn() ? s.nameEn : s.nameVi)}</span>
                        <span class="home-spot-chip-dist">${km.toFixed(1)} km &bull; ${esc(isEn() ? s.ticketEn : s.ticketVi)}</span>
                      </div>
                    </button>`;
                })
                .join("")}
            </div>`
          : `<div class="grid-3">
              ${visibleSpots
                .map((s) => {
                  const km = spotDistanceKm(s, originObj.id);
                  return `
                    <article class="card spot-card ${s.id === selectedSpot.id ? "active" : ""}" data-pick-spot="${esc(s.id)}">
                      <div class="spot-card-img">
                        <img src="${esc(s.image)}" alt="${esc(isEn() ? s.nameEn : s.nameVi)}" loading="lazy" />
                        <span class="badge branch-img-badge ${s.isFreeEntry ? "badge-olive" : ""}">${esc(isEn() ? s.ticketEn : s.ticketVi)}</span>
                      </div>
                      <div class="spot-card-body">
                        <div style="font-size:11px; font-weight:700; color:var(--secondary); text-transform:uppercase;">
                          ${esc(spotCatLabel(s.category))} &bull; ${km.toFixed(1)} km ${t("từ", "from")} ${esc(originName(originObj))}
                        </div>
                        <h4 style="margin:0; font-family:var(--font-display); font-size:17px;">${esc(isEn() ? s.nameEn : s.nameVi)}</h4>
                        <p style="margin:0; font-size:12.5px; color:var(--text-muted);">${esc(isEn() ? s.descriptionEn : s.descriptionVi)}</p>
                        <div style="font-size:11.5px; color:var(--text-muted); margin-top:auto; padding-top:4px;">🕒 ${esc(isEn() ? s.openHoursEn : s.openHoursVi)}</div>
                      </div>
                    </article>`;
                })
                .join("")}
            </div>`
      }
    `;

    // Mount razor-sharp multi-zoom Leaflet map with Google Maps Vietnamese tiles + OSM fallback
    if (hasLeaflet) {
      const mapEl = containerEl.querySelector("[data-leaflet-canvas]");
      if (mapEl) {
        const L = window.L;
        const provinceBounds = L.latLngBounds(
          [bounds.latSouth, bounds.lngWest],
          [bounds.latNorth, bounds.lngEast]
        );
        const map = L.map(mapEl, {
          zoomControl: false,
          attributionControl: true,
          minZoom: 10,
          maxZoom: 19,
          scrollWheelZoom: true,
          tap: true,
        });
        state.leafletMap = map;

        const langCode = isEn() ? "en" : "vi";
        const gLyrs = state.mapLayer === "satellite" ? "y" : "m";
        const googleTileUrl = `https://mt{s}.google.com/vt/lyrs=${gLyrs}&hl=${langCode}&scale=2&x={x}&y={y}&z={z}`;
        const primaryLayer = L.tileLayer(googleTileUrl, {
          subdomains: ["0", "1", "2", "3"],
          maxZoom: 20,
          tileSize: 256,
          attribution: "© Google Maps",
        });

        let tileErrCount = 0;
        let switchedFallback = false;
        primaryLayer.on("tileerror", () => {
          tileErrCount += 1;
          if (tileErrCount >= 4 && !switchedFallback) {
            switchedFallback = true;
            map.removeLayer(primaryLayer);
            L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
              maxZoom: 19,
              attribution: "© OpenStreetMap",
            }).addTo(map);
          }
        });
        primaryLayer.addTo(map);

        if (state.mapCenter && Number.isFinite(state.mapZoomLevel)) {
          map.setView(state.mapCenter, state.mapZoomLevel, { animate: false });
        } else {
          map.fitBounds(provinceBounds, { padding: [14, 14] });
        }

        const saveView = () => {
          const c = map.getCenter();
          state.mapCenter = [c.lat, c.lng];
          state.mapZoomLevel = map.getZoom();
        };
        map.on("moveend", saveView);
        map.on("zoomend", saveView);

        // Route dashed line between active Chian branch and selected spot
        L.polyline(
          [
            [originObj.lat, originObj.lng],
            [selectedSpot.lat, selectedSpot.lng],
          ],
          {
            color: "#c0392b",
            weight: 3,
            opacity: 0.88,
            dashArray: "7 6",
          }
        ).addTo(map);

        // 13 Ninh Binh attraction markers
        spots.forEach((s) => {
          const active = s.id === selectedSpot.id;
          const icon = L.divIcon({
            className: "leaflet-chian-marker",
            iconSize: [0, 0],
            iconAnchor: [0, 0],
            html: `
              <button type="button" class="map-pin ${active ? "active" : ""}" title="${esc(s.nameVi)}">
                <span class="pin-dot spot ${active ? "active" : ""}"></span>
                <span class="pin-label">${esc(SHORT_PIN_LABELS[s.id] || s.nameVi)}</span>
              </button>`,
          });
          const m = L.marker([s.lat, s.lng], {
            icon,
            zIndexOffset: active ? 600 : 100,
          }).addTo(map);
          m.on("click", () => {
            saveView();
            state.selectedSpotId = s.id;
            renderDiscoveryMapSection(containerEl, mode);
          });
        });

        // 3 Chian branch markers (exact Google Maps pin coordinates + full names)
        DATA.maps.origins.forEach((o) => {
          const cls = o.id === "CHIAN_1" ? "origin-c1" : o.id === "CHIAN_2" ? "origin-c2" : "origin-ch";
          const posCls = o.id === "CHIAN_HOTEL" ? "lbl-top-right" : "lbl-right";
          const label = originName(o);
          const isActiveOrig = o.id === originObj.id;
          const icon = L.divIcon({
            className: "leaflet-chian-marker",
            iconSize: [0, 0],
            iconAnchor: [0, 0],
            html: `
              <button type="button" class="map-pin origin ${posCls} ${isActiveOrig ? "active" : ""}" title="${esc(label)}">
                <span class="pin-dot ${cls}" aria-hidden="true">★</span>
                <span class="pin-label">${esc(label)}</span>
              </button>`,
          });
          const m = L.marker([o.lat, o.lng], {
            icon,
            zIndexOffset: isActiveOrig ? 900 : 750,
          }).addTo(map);
          m.on("click", () => {
            saveView();
            state.mapOrigin = o.id;
            renderDiscoveryMapSection(containerEl, mode);
          });
        });

        const zoomInBtn = containerEl.querySelector('[data-map-zoom="in"]');
        const zoomOutBtn = containerEl.querySelector('[data-map-zoom="out"]');
        const zoomResetBtn = containerEl.querySelector('[data-map-zoom="reset"]');
        if (zoomInBtn) zoomInBtn.onclick = () => map.zoomIn();
        if (zoomOutBtn) zoomOutBtn.onclick = () => map.zoomOut();
        if (zoomResetBtn) {
          zoomResetBtn.onclick = () => {
            state.mapCenter = null;
            state.mapZoomLevel = null;
            map.fitBounds(provinceBounds, { padding: [14, 14] });
          };
        }

        containerEl.querySelectorAll("[data-map-layer]").forEach((btn) => {
          btn.onclick = () => {
            saveView();
            state.mapLayer = btn.getAttribute("data-map-layer");
            renderDiscoveryMapSection(containerEl, mode);
          };
        });

        // Ensure accurate tile sizing after 16:9 layout & tab slide transition settle
        setTimeout(() => {
          if (state.leafletMap === map) {
            map.invalidateSize();
            if (!state.mapCenter || !Number.isFinite(state.mapZoomLevel)) {
              map.fitBounds(provinceBounds, { padding: [16, 16] });
            }
          }
        }, 260);
      }
    }

    containerEl.querySelectorAll("[data-pin-spot]").forEach((btn) => {
      btn.onclick = () => {
        state.selectedSpotId = btn.getAttribute("data-pin-spot");
        renderDiscoveryMapSection(containerEl, mode);
      };
    });
    containerEl.querySelectorAll("[data-pick-spot]").forEach((btn) => {
      btn.onclick = () => {
        state.selectedSpotId = btn.getAttribute("data-pick-spot");
        renderDiscoveryMapSection(containerEl, mode);
        if (!isHomeMode) {
          containerEl.scrollIntoView({ behavior: "smooth", block: "start" });
        }
      };
    });
    containerEl.querySelectorAll("[data-pin-origin], [data-select-origin]").forEach((btn) => {
      btn.onclick = () => {
        state.mapOrigin = btn.getAttribute("data-pin-origin") || btn.getAttribute("data-select-origin");
        renderDiscoveryMapSection(containerEl, mode);
      };
    });
    containerEl.querySelectorAll("[data-spotcat]").forEach((btn) => {
      btn.onclick = () => {
        state.mapCategory = btn.getAttribute("data-spotcat");
        renderDiscoveryMapSection(containerEl, mode);
      };
    });
  }

  function renderContact() {
    const el = document.getElementById("tab-contact");
    destroyActiveLeafletMap();

    el.innerHTML = `
      <div class="page-header">
        <div>
          <p class="eyebrow">${t("Giới thiệu & Liên hệ", "About & Contact")}</p>
          <h1 class="page-title">${t("Chian Homes Ninh Bình", "Chian Homes Ninh Binh")}</h1>
        </div>
      </div>

      <!-- Brand Card (NO "Câu chuyện của Chian Homes", matching Android app) -->
      <div class="card brand-contact-card">
        <div class="brand-contact-left">
          <img src="${esc(DATA.meta.logoWordmark)}" alt="Chian Homes" class="brand-contact-logo" />
        </div>
        <div class="brand-contact-actions">
          <a href="tel:${esc(DATA.meta.hotlineTel)}" class="btn btn-primary contact-action-btn">📞 ${esc(DATA.meta.hotlineDisplay)}</a>
          <a href="${esc(DATA.meta.zaloUrl)}" target="_blank" rel="noopener" class="btn btn-secondary contact-action-btn">💬 Zalo</a>
          <a href="mailto:${esc(DATA.meta.email)}" class="btn btn-outline contact-action-btn contact-email-btn">✉ ${esc(DATA.meta.email)}</a>
        </div>
      </div>

      <!-- Branch Locations (Compact 3-Tab Switcher) -->
      <div class="section-block">
        <div class="section-header">
          <div>
            <p class="eyebrow">${t("Hệ thống cơ sở Chian", "Our locations")}</p>
            <h2 class="section-title">${t("Bản đồ & Chỉ đường", "Maps & Directions")}</h2>
          </div>
        </div>
        ${(() => {
          const activeRaw = DATA.branches.find((x) => x.id === state.contactBranchTab) || DATA.branches[0];
          const b = branchObj(activeRaw);
          const tabMeta = (br) => {
            if (br.id === "CHIAN_1") return ["Chian Homestay", t("45 Đinh Điền • 400m Phố cổ", "45 Dinh Dien • 400m Old Town")];
            if (br.id === "CHIAN_HOTEL") return ["Chian Boutique Hotel&Cafe", t("75 Trịnh Tú • 950m Phố cổ", "75 Trinh Tu • 950m Old Town")];
            return ["Chian Dorm&Cafe Hang Múa", t("Cạnh Hang Múa", "Near Mua Cave")];
          };
          return `
            <div class="contact-branches-wrap">
              <div class="contact-branch-tabs" role="tablist" aria-label="${t("Chọn cơ sở Chian", "Select Chian property")}">
                ${DATA.branches
                  .map((br) => {
                    const [lbl, sub] = tabMeta(br);
                    const isAct = br.id === b.id;
                    return `<button type="button" role="tab" aria-selected="${isAct ? "true" : "false"}" class="contact-branch-tab ${isAct ? "active" : ""}" data-cbranch="${esc(br.id)}">
                      <span>${esc(lbl)}</span>
                      <small>${esc(sub)}</small>
                    </button>`;
                  })
                  .join("")}
              </div>

              <article class="card contact-branch-panel" role="tabpanel">
                <div class="contact-branch-media">
                  <img src="${esc(b.image)}" alt="${esc(b.name)}" loading="lazy" ${b.id === "CHIAN_HOTEL" ? 'style="object-position:center 48%;"' : ""} />
                  <span class="badge ${b.isComingSoon ? "badge-coming-soon" : ""} branch-img-badge">
                    ${b.isComingSoon ? t("Sắp đi vào hoạt động", "Coming soon") : esc(b.distanceNote)}
                  </span>
                </div>
                <div class="contact-branch-info">
                  <div style="display:flex; justify-content:space-between; gap:8px; align-items:flex-start; flex-wrap:wrap;">
                    <div>
                      <h3 class="branch-title" style="font-size:20px; margin:0 0 2px;">${esc(b.name)}</h3>
                      <p class="branch-sub" style="margin:0;">${esc(b.subtitle)}</p>
                    </div>
                  </div>
                  <p class="branch-meta" style="margin:0;">📍 ${esc(b.address)}</p>
                  <p style="margin:0; font-size:12.5px; color:var(--text-muted);">🕒 ${t("Nhận phòng 14:00 • Trả phòng 12:00", "Check-in 14:00 • Check-out 12:00")}</p>
                  <ul class="bullet-list" style="margin:2px 0 4px;">
                    ${b.highlights.map((h) => `<li>${esc(h)}</li>`).join("")}
                  </ul>
                  <div style="margin-top:auto; padding-top:6px; display:flex; gap:8px; flex-wrap:wrap;">
                    <a class="btn btn-primary btn-sm" target="_blank" rel="noopener" href="${esc(b.mapsUrl || b.geoUri)}">${t("Chỉ đường Google Maps ↗", "Google Maps Directions ↗")}</a>
                    ${
                      b.id === "CHIAN_HOTEL"
                        ? `<button type="button" class="btn btn-outline btn-sm" id="contactBranchBookHotel">${t("Đặt phòng Chian Hotel", "Book Chian Hotel")}</button>`
                        : b.id === "CHIAN_1"
                          ? `<button type="button" class="btn btn-outline btn-sm" id="contactBranchViewRooms">${t("Xem phòng Chian Homestay", "View Rooms")}</button>`
                          : `<button type="button" class="btn btn-outline btn-sm" id="contactBranchLocateMap">${t("Định vị trên bản đồ ↓", "Locate on Map ↓")}</button>`
                    }
                  </div>
                </div>
              </article>
            </div>`;
        })()}
      </div>

      <!-- Famous Attractions in Ninh Binh + Sharp Multi-Zoom Google Maps Layer -->
      <div class="section-block" id="ninh-binh-guide"></div>

      <!-- Policies FAQ -->
      <div class="section-block">
        <div class="section-header">
          <div>
            <p class="eyebrow">${t("Giải đáp nhanh", "Quick answers")}</p>
            <h2 class="section-title">${t("Chính sách lưu trú", "Stay Policies")}</h2>
          </div>
        </div>
        <div style="display:flex; flex-direction:column; gap:10px;">
          ${DATA.policies
            .map((raw, i) => {
              const p = policyObj(raw);
              return `
                <div class="faq-item ${i === 0 ? "open" : ""}">
                  <button class="faq-btn">
                    <span>${esc(p.question)}</span>
                    <span>▾</span>
                  </button>
                  <div class="faq-body">${esc(p.answer)}${
                    p.id === "privacy"
                      ? `<div style="margin-top:10px;"><a href="privacy.html" target="_blank" rel="noopener" style="color:var(--primary); font-weight:700; text-decoration:underline;">${t(
                          "Xem toàn văn trang Chính sách quyền riêng tư ↗",
                          "View full Privacy Policy page ↗"
                        )}</a></div>`
                      : ""
                  }</div>
                </div>`;
            })
            .join("")}
        </div>
      </div>

      ${renderPlayStoreBanner()}
    `;

    const contactMapSection = el.querySelector("#ninh-binh-guide");
    if (contactMapSection) {
      renderDiscoveryMapSection(contactMapSection, "contact");
    }

    el.querySelectorAll("[data-cbranch]").forEach((btn) => {
      btn.onclick = () => {
        const bid = btn.getAttribute("data-cbranch");
        state.contactBranchTab = bid;
        state.mapOrigin = bid;
        renderContact();
      };
    });
    const cbRooms = el.querySelector("#contactBranchViewRooms");
    if (cbRooms) {
      cbRooms.onclick = () => {
        state.roomBranch = "CHIAN_1";
        state.roomCapacity = "ANY";
        switchTab("rooms");
      };
    }
    const cbHotel = el.querySelector("#contactBranchBookHotel");
    if (cbHotel) {
      cbHotel.onclick = () => {
        state.bookingTab = "kiotviet_hotel";
        switchTab("booking");
      };
    }
    const cbLocate = el.querySelector("#contactBranchLocateMap");
    if (cbLocate) {
      cbLocate.onclick = () => {
        state.mapOrigin = state.contactBranchTab;
        if (contactMapSection) {
          renderDiscoveryMapSection(contactMapSection, "contact");
          contactMapSection.scrollIntoView({ behavior: "smooth", block: "start" });
        }
      };
    }
    el.querySelectorAll(".faq-btn").forEach((btn) => {
      btn.onclick = () => btn.parentElement.classList.toggle("open");
    });
  }

  // ---------- Modal & Lightbox Controls ----------
  function openModal() {
    document.getElementById("detailModal").classList.add("open");
    document.body.style.overflow = "hidden";
  }
  function closeModal() {
    stopHistoryModalSlideshow();
    document.getElementById("detailModal").classList.remove("open");
    document.body.style.overflow = "";
  }
  // Lightbox Zoom (2-finger pinch + double-tap + wheel) & 1-Finger Swipe Navigation
  const lbZoom = { scale: 1, tx: 0, ty: 0 };

  function clampLbPan() {
    const stage = document.getElementById("lightboxStage");
    const img = document.getElementById("lightboxImg");
    if (!stage || !img) return;
    const maxX = Math.max(0, (img.offsetWidth * lbZoom.scale - stage.clientWidth) / 2);
    const maxY = Math.max(0, (img.offsetHeight * lbZoom.scale - stage.clientHeight) / 2);
    lbZoom.tx = Math.max(-maxX, Math.min(maxX, lbZoom.tx));
    lbZoom.ty = Math.max(-maxY, Math.min(maxY, lbZoom.ty));
  }

  function applyLbTransform(animate = false) {
    const lb = document.getElementById("lightbox");
    const img = document.getElementById("lightboxImg");
    if (!img) return;
    img.style.transition = animate ? "transform 0.22s cubic-bezier(0.22, 1, 0.36, 1)" : "none";
    img.style.transform = `translate3d(${lbZoom.tx.toFixed(1)}px, ${lbZoom.ty.toFixed(1)}px, 0) scale(${lbZoom.scale.toFixed(3)})`;
    if (lb) lb.classList.toggle("is-zoomed", lbZoom.scale > 1.05);
  }

  function resetLbTransform(animate = false) {
    lbZoom.scale = 1;
    lbZoom.tx = 0;
    lbZoom.ty = 0;
    applyLbTransform(animate);
  }

  function stepLightbox(delta) {
    if (!state.lightboxList.length) return;
    state.lightboxIndex = (state.lightboxIndex + delta + state.lightboxList.length) % state.lightboxList.length;
    updateLightbox();
  }

  function openLightbox(list, index) {
    state.lightboxList = list;
    state.lightboxIndex = index;
    resetLbTransform(false);
    updateLightbox();
    document.getElementById("lightbox").classList.add("open");
    document.body.style.overflow = "hidden";
  }

  function updateLightbox() {
    const p = state.lightboxList[state.lightboxIndex];
    if (!p) return;
    resetLbTransform(false);
    const img = document.getElementById("lightboxImg");
    img.src = p.image;
    img.alt = p.title || "";
    document.getElementById("lightboxCaption").textContent = isEn() ? albumLabel(p.album) : p.title;
    document.getElementById("lightboxCounter").textContent = `${state.lightboxIndex + 1} / ${state.lightboxList.length}`;
    const hasMulti = state.lightboxList.length > 1;
    const prevEl = document.getElementById("lightboxPrev");
    const nextEl = document.getElementById("lightboxNext");
    if (prevEl) prevEl.style.display = hasMulti ? "" : "none";
    if (nextEl) nextEl.style.display = hasMulti ? "" : "none";
  }

  function closeLightbox() {
    resetLbTransform(false);
    document.getElementById("lightbox").classList.remove("open");
    const modalStillOpen = document.getElementById("detailModal")?.classList.contains("open");
    document.body.style.overflow = modalStillOpen ? "hidden" : "";
  }

  function initLightboxGestures() {
    const stage = document.getElementById("lightboxStage");
    const img = document.getElementById("lightboxImg");
    if (!stage || !img) return;

    let mode = "none"; // "pinch" | "pan" | "swipe"
    let startDist = 1;
    let startScale = 1;
    let startTx = 0;
    let startTy = 0;
    let startMidX = 0;
    let startMidY = 0;
    let startX = 0;
    let startY = 0;
    let startTime = 0;
    let lastDx = 0;
    let lastTapTime = 0;
    let lastTapX = 0;
    let lastTapY = 0;
    let moved = false;

    const getTouchDist = (t0, t1) => Math.hypot(t1.clientX - t0.clientX, t1.clientY - t0.clientY);

    stage.addEventListener(
      "touchstart",
      (e) => {
        if (!document.getElementById("lightbox").classList.contains("open")) return;
        moved = false;
        if (e.touches.length === 2) {
          e.preventDefault();
          mode = "pinch";
          const [t0, t1] = [e.touches[0], e.touches[1]];
          startDist = Math.max(10, getTouchDist(t0, t1));
          startScale = lbZoom.scale;
          startTx = lbZoom.tx;
          startTy = lbZoom.ty;
          startMidX = (t0.clientX + t1.clientX) / 2;
          startMidY = (t0.clientY + t1.clientY) / 2;
        } else if (e.touches.length === 1) {
          const t0 = e.touches[0];
          startX = t0.clientX;
          startY = t0.clientY;
          startTx = lbZoom.tx;
          startTy = lbZoom.ty;
          startTime = Date.now();
          lastDx = 0;
          mode = lbZoom.scale > 1.02 ? "pan" : "swipe";
        }
      },
      { passive: false }
    );

    stage.addEventListener(
      "touchmove",
      (e) => {
        if (!document.getElementById("lightbox").classList.contains("open")) return;
        if (e.touches.length === 2) {
          e.preventDefault();
          moved = true;
          const [t0, t1] = [e.touches[0], e.touches[1]];
          if (mode !== "pinch") {
            mode = "pinch";
            startDist = Math.max(10, getTouchDist(t0, t1));
            startScale = lbZoom.scale;
            startTx = lbZoom.tx;
            startTy = lbZoom.ty;
            startMidX = (t0.clientX + t1.clientX) / 2;
            startMidY = (t0.clientY + t1.clientY) / 2;
            return;
          }
          const dist = getTouchDist(t0, t1);
          const midX = (t0.clientX + t1.clientX) / 2;
          const midY = (t0.clientY + t1.clientY) / 2;
          const nextScale = Math.max(1, Math.min(4.5, startScale * (dist / startDist)));
          const rect = stage.getBoundingClientRect();
          const cx = rect.left + rect.width / 2;
          const cy = rect.top + rect.height / 2;
          lbZoom.scale = nextScale;
          lbZoom.tx = (midX - cx) - ((startMidX - cx - startTx) / startScale) * nextScale;
          lbZoom.ty = (midY - cy) - ((startMidY - cy - startTy) / startScale) * nextScale;
          clampLbPan();
          applyLbTransform(false);
        } else if (e.touches.length === 1) {
          const t0 = e.touches[0];
          const dx = t0.clientX - startX;
          const dy = t0.clientY - startY;
          if (Math.hypot(dx, dy) > 6) moved = true;
          if (mode === "pan" && lbZoom.scale > 1.02) {
            e.preventDefault();
            lbZoom.tx = startTx + dx;
            lbZoom.ty = startTy + dy;
            clampLbPan();
            applyLbTransform(false);
          } else if (mode === "swipe" && lbZoom.scale <= 1.02) {
            if (Math.abs(dx) > 8 && Math.abs(dx) > Math.abs(dy)) {
              e.preventDefault();
              lastDx = dx;
              img.style.transition = "none";
              img.style.transform = `translate3d(${dx.toFixed(1)}px, 0, 0) scale(1)`;
            }
          }
        }
      },
      { passive: false }
    );

    const onTouchEnd = (e) => {
      if (!document.getElementById("lightbox").classList.contains("open")) return;
      if (e.touches.length === 1 && mode === "pinch") {
        const t0 = e.touches[0];
        startX = t0.clientX;
        startY = t0.clientY;
        startTx = lbZoom.tx;
        startTy = lbZoom.ty;
        mode = lbZoom.scale > 1.02 ? "pan" : "none";
        return;
      }
      if (e.touches.length > 0) return;

      if (mode === "swipe") {
        const elapsed = Date.now() - startTime;
        if (
          state.lightboxList.length > 1 &&
          (Math.abs(lastDx) > 48 || (Math.abs(lastDx) > 22 && elapsed < 240))
        ) {
          stepLightbox(lastDx < 0 ? 1 : -1);
          mode = "none";
          return;
        }
        if (Math.abs(lastDx) > 0) {
          resetLbTransform(true);
        } else if (!moved && e.changedTouches.length === 1) {
          const t0 = e.changedTouches[0];
          const now = Date.now();
          if (now - lastTapTime < 280 && Math.hypot(t0.clientX - lastTapX, t0.clientY - lastTapY) < 34) {
            e.preventDefault();
            lastTapTime = 0;
            const rect = stage.getBoundingClientRect();
            const cx = rect.left + rect.width / 2;
            const cy = rect.top + rect.height / 2;
            lbZoom.scale = 2.4;
            lbZoom.tx = -(t0.clientX - cx) * (lbZoom.scale - 1);
            lbZoom.ty = -(t0.clientY - cy) * (lbZoom.scale - 1);
            clampLbPan();
            applyLbTransform(true);
          } else {
            lastTapTime = now;
            lastTapX = t0.clientX;
            lastTapY = t0.clientY;
          }
        }
      } else if (mode === "pan" && !moved && e.changedTouches.length === 1) {
        const t0 = e.changedTouches[0];
        const now = Date.now();
        if (now - lastTapTime < 280 && Math.hypot(t0.clientX - lastTapX, t0.clientY - lastTapY) < 34) {
          e.preventDefault();
          lastTapTime = 0;
          resetLbTransform(true);
        } else {
          lastTapTime = now;
          lastTapX = t0.clientX;
          lastTapY = t0.clientY;
        }
      } else if (lbZoom.scale < 1.06) {
        resetLbTransform(true);
      } else {
        clampLbPan();
        applyLbTransform(true);
      }
      mode = "none";
    };

    stage.addEventListener("touchend", onTouchEnd, { passive: false });
    stage.addEventListener("touchcancel", onTouchEnd, { passive: false });

    // Desktop mouse wheel zoom & double-click zoom
    stage.addEventListener(
      "wheel",
      (e) => {
        if (!document.getElementById("lightbox").classList.contains("open")) return;
        e.preventDefault();
        const factor = e.deltaY < 0 ? 1.18 : 1 / 1.18;
        const nextScale = Math.max(1, Math.min(4.5, lbZoom.scale * factor));
        if (nextScale <= 1.02) {
          resetLbTransform(true);
        } else {
          const rect = stage.getBoundingClientRect();
          const cx = rect.left + rect.width / 2;
          const cy = rect.top + rect.height / 2;
          const ratio = nextScale / lbZoom.scale;
          lbZoom.tx = (e.clientX - cx) - ((e.clientX - cx) - lbZoom.tx) * ratio;
          lbZoom.ty = (e.clientY - cy) - ((e.clientY - cy) - lbZoom.ty) * ratio;
          lbZoom.scale = nextScale;
          clampLbPan();
          applyLbTransform(false);
        }
      },
      { passive: false }
    );

    img.addEventListener("dblclick", (e) => {
      e.preventDefault();
      if (lbZoom.scale > 1.05) {
        resetLbTransform(true);
      } else {
        const rect = stage.getBoundingClientRect();
        const cx = rect.left + rect.width / 2;
        const cy = rect.top + rect.height / 2;
        lbZoom.scale = 2.4;
        lbZoom.tx = -(e.clientX - cx) * (lbZoom.scale - 1);
        lbZoom.ty = -(e.clientY - cy) * (lbZoom.scale - 1);
        clampLbPan();
        applyLbTransform(true);
      }
    });

    stage.addEventListener("click", (e) => {
      if (e.target === stage && lbZoom.scale <= 1.02 && !moved) closeLightbox();
    });
  }

  initLightboxGestures();

  // ---------- Boot ----------
  document.getElementById("detailModalClose").onclick = closeModal;
  document.getElementById("detailModal").onclick = (e) => {
    if (e.target.id === "detailModal") closeModal();
  };
  document.getElementById("lightboxClose").onclick = closeLightbox;
  document.getElementById("lightbox").onclick = (e) => {
    if (e.target.id === "lightbox") closeLightbox();
  };
  document.getElementById("lightboxPrev").onclick = () => stepLightbox(-1);
  document.getElementById("lightboxNext").onclick = () => stepLightbox(1);
  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") {
      if (state.galAlbumOpen) {
        state.galAlbumOpen = false;
        const dd = document.getElementById("galAlbumDropdown");
        const trig = document.getElementById("galAlbumTrigger");
        if (dd) dd.classList.remove("open");
        if (trig) trig.setAttribute("aria-expanded", "false");
      }
      if (document.getElementById("detailModal").classList.contains("open")) {
        closeModal();
      } else if (document.getElementById("lightbox").classList.contains("open")) {
        closeLightbox();
      }
    } else if (document.getElementById("lightbox").classList.contains("open")) {
      if (e.key === "ArrowLeft") document.getElementById("lightboxPrev").click();
      if (e.key === "ArrowRight") document.getElementById("lightboxNext").click();
    }
  });

  // Close collapsible Gallery album dropdown when clicking outside
  document.addEventListener("click", (e) => {
    if (!state.galAlbumOpen) return;
    if (e.target && e.target.closest && e.target.closest(".album-dropdown")) return;
    state.galAlbumOpen = false;
    const dd = document.getElementById("galAlbumDropdown");
    const trig = document.getElementById("galAlbumTrigger");
    if (dd) dd.classList.remove("open");
    if (trig) trig.setAttribute("aria-expanded", "false");
  });

  // Auto-recover Sử Việt images (retry once with cache-bust, then verified heritage fallback)
  document.addEventListener(
    "error",
    (e) => {
      const img = e.target;
      if (!img || img.tagName !== "IMG" || img.getAttribute("data-hist-img") !== "1") return;
      const step = img.getAttribute("data-hist-fallback") || "0";
      if (step === "0") {
        img.setAttribute("data-hist-fallback", "1");
        const base = (img.getAttribute("src") || "").split("?")[0];
        if (base) {
          img.src = `${base}?v=34`;
          return;
        }
      }
      if (step !== "2") {
        img.setAttribute("data-hist-fallback", "2");
        img.src = "assets/img/nb_hoa_lu.jpg";
      }
    },
    true
  );

  // Ambient Vietnamese Tet canvas: falling Hoa Dao (peach) & Hoa Mai (apricot) blossoms + golden sparkles (light)
  // & warm floating Hoi An lantern embers + twinkling stars (dark)
  function initAmbientCanvas() {
    const canvas = document.getElementById("ambientCanvas");
    if (!canvas) return;
    if (window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches) return;
    const ctx = canvas.getContext("2d");
    if (!ctx) return;

    let w = 0, h = 0;
    const resize = () => {
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      w = window.innerWidth;
      h = window.innerHeight;
      canvas.width = Math.floor(w * dpr);
      canvas.height = Math.floor(h * dpr);
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    };
    resize();
    window.addEventListener("resize", resize);

    const daoColors = ["#f497b6", "#fbc4d5", "#ec7fa2"];
    const maiColors = ["#f7c948", "#ffd866", "#eab308"];
    const petals = Array.from({ length: 30 }, (_, i) => {
      const isMai = i % 3 === 0;
      const palette = isMai ? maiColors : daoColors;
      return {
        x: Math.random(),
        y: Math.random(),
        r: isMai ? 4.2 + Math.random() * 3.8 : 4.5 + Math.random() * 4.5,
        vy: 0.018 + Math.random() * 0.025,
        sway: 0.015 + Math.random() * 0.028,
        freq: 0.48 + Math.random() * 0.65,
        phase: Math.random() * Math.PI * 2,
        spin: (i % 2 === 0 ? 1 : -1) * (0.4 + Math.random() * 0.8),
        color: palette[i % palette.length],
        isMai,
        isFullFlower: i % 5 === 0,
        alpha: 0.42 + Math.random() * 0.36,
      };
    });

    const goldDust = Array.from({ length: 18 }, () => ({
      x: Math.random(),
      y: Math.random(),
      r: 1.2 + Math.random() * 1.8,
      vy: 0.008 + Math.random() * 0.016,
      tw: 1.8 + Math.random() * 2.4,
      phase: Math.random() * Math.PI * 2,
    }));

    const stars = Array.from({ length: 34 }, () => ({
      x: Math.random(),
      y: Math.random(),
      r: 1.0 + Math.random() * 1.9,
      vy: 0.01 + Math.random() * 0.024,
      tw: 1.2 + Math.random() * 2.2,
      phase: Math.random() * Math.PI * 2,
      alpha: 0.3 + Math.random() * 0.5,
      gold: Math.random() < 0.52,
    }));

    const lanternEmbers = Array.from({ length: 14 }, () => ({
      x: Math.random(),
      y: Math.random(),
      r: 2.2 + Math.random() * 3.2,
      vy: 0.012 + Math.random() * 0.018,
      sway: 0.012 + Math.random() * 0.02,
      phase: Math.random() * Math.PI * 2,
    }));

    const shooters = [
      { sx: 0.14, sy: 0.06, len: 130, cycle: 7.5, offset: 0.8 },
      { sx: 0.56, sy: 0.10, len: 150, cycle: 9.2, offset: 4.1 },
    ];

    let lastTs = performance.now();
    let elapsed = 0;

    function frame(ts) {
      const dt = Math.min((ts - lastTs) / 1000, 0.06);
      lastTs = ts;
      elapsed += dt;
      ctx.clearRect(0, 0, w, h);

      if (state.theme === "dark") {
        for (const s of stars) {
          const yNorm = ((s.y + elapsed * s.vy) % 1.08) - 0.04;
          const xNorm = (s.x + Math.sin(elapsed * 0.35 + s.phase) * 0.008 + 1) % 1;
          const twinkle = 0.55 + 0.45 * Math.sin(elapsed * s.tw + s.phase);
          const a = Math.max(0.08, Math.min(0.88, s.alpha * twinkle));
          const cx = xNorm * w;
          const cy = yNorm * h;
          ctx.fillStyle = s.gold ? `rgba(255,223,155,${(a * 0.28).toFixed(3)})` : `rgba(255,248,238,${(a * 0.28).toFixed(3)})`;
          ctx.beginPath();
          ctx.arc(cx, cy, s.r * 2.5, 0, Math.PI * 2);
          ctx.fill();
          ctx.fillStyle = s.gold ? `rgba(255,223,155,${a.toFixed(3)})` : `rgba(255,248,238,${a.toFixed(3)})`;
          ctx.beginPath();
          ctx.arc(cx, cy, s.r, 0, Math.PI * 2);
          ctx.fill();
        }
        // Rising warm Hoi An lantern glow orbs in night mode
        for (const em of lanternEmbers) {
          const yNorm = 1.06 - ((em.y + elapsed * em.vy) % 1.12);
          const xNorm = (em.x + Math.sin(elapsed * 0.65 + em.phase) * em.sway + 1) % 1;
          const pulse = 0.45 + 0.45 * Math.sin(elapsed * 2.2 + em.phase);
          const cx = xNorm * w;
          const cy = yNorm * h;
          const grd = ctx.createRadialGradient(cx, cy, 0, cx, cy, em.r * 3.4);
          grd.addColorStop(0, `rgba(255,228,148,${(0.62 * pulse).toFixed(3)})`);
          grd.addColorStop(0.5, `rgba(235,96,42,${(0.28 * pulse).toFixed(3)})`);
          grd.addColorStop(1, "rgba(235,96,42,0)");
          ctx.fillStyle = grd;
          ctx.beginPath();
          ctx.arc(cx, cy, em.r * 3.4, 0, Math.PI * 2);
          ctx.fill();
        }
        for (const sh of shooters) {
          const t = (elapsed + sh.offset) % sh.cycle;
          const dur = 1.05;
          if (t < dur) {
            const p = t / dur;
            const fade = Math.sin(p * Math.PI);
            const hx = (sh.sx + p * 0.36) * w;
            const hy = (sh.sy + p * 0.24) * h;
            const tx = hx - sh.len * 0.84;
            const ty = hy - sh.len * 0.54;
            const grad = ctx.createLinearGradient(tx, ty, hx, hy);
            grad.addColorStop(0, "rgba(255,240,200,0)");
            grad.addColorStop(1, `rgba(255,230,174,${(fade * 0.72).toFixed(3)})`);
            ctx.strokeStyle = grad;
            ctx.lineWidth = 2;
            ctx.lineCap = "round";
            ctx.beginPath();
            ctx.moveTo(tx, ty);
            ctx.lineTo(hx, hy);
            ctx.stroke();
            ctx.fillStyle = `rgba(255,248,232,${(fade * 0.92).toFixed(3)})`;
            ctx.beginPath();
            ctx.arc(hx, hy, 2.2, 0, Math.PI * 2);
            ctx.fill();
          }
        }
      } else {
        // Subtle floating golden Tet sparkles
        for (const gd of goldDust) {
          const yNorm = ((gd.y + elapsed * gd.vy) % 1.08) - 0.04;
          const xNorm = (gd.x + Math.sin(elapsed * 0.45 + gd.phase) * 0.014 + 1) % 1;
          const a = 0.22 + 0.32 * (0.5 + 0.5 * Math.sin(elapsed * gd.tw + gd.phase));
          ctx.fillStyle = `rgba(232,175,45,${a.toFixed(3)})`;
          ctx.beginPath();
          ctx.arc(xNorm * w, yNorm * h, gd.r, 0, Math.PI * 2);
          ctx.fill();
        }
        // Falling Hoa Dao (pink) & Hoa Mai (gold) blossoms
        for (const p of petals) {
          const yNorm = ((p.y + elapsed * p.vy) % 1.12) - 0.06;
          const sway = Math.sin(elapsed * p.freq + p.phase) * p.sway;
          const drift = Math.cos(elapsed * 0.22 + p.phase) * 0.012;
          const cx = ((p.x + sway + drift + 1) % 1) * w;
          const cy = yNorm * h;
          const angle = p.phase + elapsed * p.spin;
          const r = p.r;
          ctx.save();
          ctx.translate(cx, cy);
          ctx.rotate(angle);
          ctx.globalAlpha = p.alpha;
          ctx.fillStyle = p.color;
          if (p.isFullFlower) {
            for (let k = 0; k < 5; k++) {
              ctx.save();
              ctx.rotate((k * Math.PI * 2) / 5);
              ctx.beginPath();
              ctx.ellipse(0, -r * 0.58, r * 0.34, r * 0.52, 0, 0, Math.PI * 2);
              ctx.fill();
              ctx.restore();
            }
            ctx.fillStyle = p.isMai ? "rgba(196,30,36,0.75)" : "rgba(255,212,92,0.88)";
            ctx.beginPath();
            ctx.arc(0, 0, r * 0.28, 0, Math.PI * 2);
            ctx.fill();
          } else {
            ctx.beginPath();
            ctx.moveTo(0, -r * 0.55);
            ctx.bezierCurveTo(r * 0.85, -r * 1.1, r * 0.95, r * 0.45, 0, r * 0.95);
            ctx.bezierCurveTo(-r * 0.95, r * 0.45, -r * 0.85, -r * 1.1, 0, -r * 0.55);
            ctx.fill();
            ctx.fillStyle = p.isMai ? "rgba(255,248,210,0.65)" : "rgba(255,245,248,0.55)";
            ctx.beginPath();
            ctx.arc(0, -r * 0.12, r * 0.22, 0, Math.PI * 2);
            ctx.fill();
          }
          ctx.restore();
        }
      }
      requestAnimationFrame(frame);
    }
    requestAnimationFrame(frame);
  }

  // ---------- Background Tet Instrumental Music: Đoản Xuân Ca (Hòa tấu) ----------
  function initBgmPlayer() {
    const audio = document.getElementById("bgmAudio");
    const btn = document.getElementById("bgmToggleBtn");
    if (!audio || !btn) return;

    const TARGET_VOLUME = 0.55;
    audio.loop = true;
    audio.preload = "auto";
    audio.muted = false;
    audio.defaultMuted = false;
    audio.volume = TARGET_VOLUME;

    let userMuted = false;
    try {
      userMuted = sessionStorage.getItem("chian_bgm_muted") === "1";
    } catch {
      userMuted = false;
    }

    const setUserMuted = (val) => {
      userMuted = !!val;
      try {
        sessionStorage.setItem("chian_bgm_muted", userMuted ? "1" : "0");
      } catch {
        /* ignore */
      }
    };

    const DOC_UNLOCK_EVENTS = [
      "touchstart",
      "touchmove",
      "pointerdown",
      "pointermove",
      "mousedown",
      "wheel",
      "touchend",
      "pointerup",
      "click",
      "keydown",
    ];
    const WIN_UNLOCK_EVENTS = ["scroll", "touchstart", "touchmove", "wheel"];
    const CONTINUOUS_EVENTS = new Set(["touchmove", "pointermove", "scroll", "wheel"]);
    let unlockBound = false;
    let audioCtx = null;
    let isAttempting = false;
    let lastContinuousAttempt = 0;

    const wakeAudioContext = () => {
      try {
        const Ctx = window.AudioContext || window.webkitAudioContext;
        if (!Ctx) return;
        if (!audioCtx) audioCtx = new Ctx();
        if (audioCtx.state === "suspended") audioCtx.resume().catch(() => {});
      } catch {
        /* ignore */
      }
    };

    const syncBtn = () => {
      const playing = !audio.paused && !audio.muted;
      btn.classList.toggle("is-playing", playing);
      btn.classList.toggle("is-muted", userMuted);
      btn.setAttribute("aria-pressed", playing ? "true" : "false");
      btn.title = playing
        ? t("Đang phát: Đoản Xuân Ca - Hòa tấu (Nhấn để tắt)", "Playing: Doan Xuan Ca Instrumental (Tap to mute)")
        : t("Nhạc nền Tết: Đoản Xuân Ca - Hòa tấu (Nhấn để phát)", "Tet BGM: Doan Xuan Ca Instrumental (Tap to play)");
    };

    const bindUnlock = () => {
      if (unlockBound || userMuted) return;
      unlockBound = true;
      DOC_UNLOCK_EVENTS.forEach((ev) => {
        document.addEventListener(ev, onFirstInteract, { capture: true, passive: true });
      });
      WIN_UNLOCK_EVENTS.forEach((ev) => {
        window.addEventListener(ev, onFirstInteract, { capture: true, passive: true });
      });
    };

    const removeUnlock = () => {
      if (!unlockBound) return;
      unlockBound = false;
      DOC_UNLOCK_EVENTS.forEach((ev) => {
        document.removeEventListener(ev, onFirstInteract, true);
      });
      WIN_UNLOCK_EVENTS.forEach((ev) => {
        window.removeEventListener(ev, onFirstInteract, true);
      });
    };

    const tryStart = (fromGesture = false) => {
      if (userMuted || document.hidden) {
        syncBtn();
        return;
      }
      if (!audio.paused && !audio.muted) {
        removeUnlock();
        syncBtn();
        return;
      }
      if (isAttempting && !fromGesture) return;
      if (fromGesture) wakeAudioContext();
      audio.muted = false;
      audio.volume = TARGET_VOLUME;
      if (audio.readyState === 0 && !isAttempting) {
        try {
          audio.load();
        } catch {
          /* ignore */
        }
      }
      isAttempting = true;
      const p = audio.play();
      if (p && typeof p.then === "function") {
        p.then(() => {
          isAttempting = false;
          removeUnlock();
          syncBtn();
        }).catch(() => {
          isAttempting = false;
          syncBtn();
          bindUnlock();
        });
      } else {
        isAttempting = false;
        if (!audio.paused) {
          removeUnlock();
          syncBtn();
        } else {
          bindUnlock();
        }
      }
    };

    function onFirstInteract(e) {
      if (e && e.target && e.target.closest && e.target.closest("#bgmToggleBtn")) return;
      if (userMuted) {
        removeUnlock();
        return;
      }
      if (!audio.paused && !audio.muted) {
        removeUnlock();
        syncBtn();
        return;
      }
      if (e && CONTINUOUS_EVENTS.has(e.type)) {
        const now = Date.now();
        if (now - lastContinuousAttempt < 120) return;
        lastContinuousAttempt = now;
      }
      // Fires immediately on touch-down / swipe / scroll without waiting for finger lift;
      // keeps listeners active until audio.play() resolves across all mobile & desktop browsers.
      tryStart(true);
    }

    btn.onclick = () => {
      if (!audio.paused && !audio.muted) {
        setUserMuted(true);
        removeUnlock();
        audio.pause();
        syncBtn();
      } else {
        setUserMuted(false);
        tryStart(true);
      }
    };

    audio.addEventListener("play", syncBtn);
    audio.addEventListener("playing", () => {
      removeUnlock();
      syncBtn();
    });
    audio.addEventListener("pause", syncBtn);
    audio.addEventListener("canplay", () => {
      if (!userMuted && audio.paused) tryStart(false);
    }, { once: true });
    audio.addEventListener("ended", () => {
      if (!userMuted) {
        audio.currentTime = 0;
        tryStart(false);
      }
    });

    window.addEventListener("load", () => {
      if (!userMuted && audio.paused) tryStart(false);
    }, { once: true });

    window.addEventListener("pageshow", () => {
      if (!userMuted && audio.paused) tryStart(false);
    });

    document.addEventListener("visibilitychange", () => {
      if (document.hidden) {
        if (!audio.paused) audio.pause();
      } else if (!userMuted) {
        tryStart(false);
      }
    });

    syncBtn();
    if (!userMuted) {
      bindUnlock();
      tryStart(false);
    }
  }

  document.querySelectorAll("[data-tab]").forEach((btn) => {
    btn.onclick = () => switchTab(btn.getAttribute("data-tab"));
  });

  document.getElementById("langToggleBtn").onclick = () => {
    state.lang = state.lang === "vi" ? "en" : "vi";
    saveJson("chian_lang", state.lang);
    applyThemeAndLang();
    renderTab(state.activeTab);
    updateWeatherUI();
  };

  document.getElementById("themeToggleBtn").onclick = () => {
    state.theme = state.theme === "light" ? "dark" : "light";
    saveJson("chian_theme", state.theme);
    applyThemeAndLang();
  };

  const validTabs = ["home", "rooms", "gallery", "booking", "history", "contact"];
  const initialHash = location.hash.replace("#", "");
  applyThemeAndLang();
  initBookingViewportSync();
  switchTab(validTabs.includes(initialHash) ? initialHash : "home", false);
  initAmbientCanvas();
  initWeatherAutoSync();
  initBgmPlayer();
})();
