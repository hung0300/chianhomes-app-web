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
    galBranch: "ALL",
    galAlbum: "ALL",
    galAlbumOpen: false,
    galLayout: "editorial", // Editorial / Magazine only
    galLimit: 36,

    // Booking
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

    // Dedicated Chian Hotel Direct KiotViet API Booking
    hotelProxyUrl: loadJson("chian_hotel_proxy_url", (DATA.meta && DATA.meta.chianHotelApiProxyUrl) || ""),
    hotelBranches: [],
    hotelBranchId: null,
    hotelRooms: [],
    hotelQty: {},
    hotelLoading: false,
    hotelSubmitting: false,
    hotelError: "",
    hotelBookingResult: null,
    hotelCheckIn: formatDateInput(1),
    hotelCheckOut: formatDateInput(2),
    hotelGuests: 2,
    hotelGuestName: "",
    hotelGuestPhone: "",
    hotelGuestEmail: "",
    hotelGuestNote: "",
    hotelShowFallbackIframe: false,
    hotelShowProxyPanel: false,
    hotelAutoFetched: false,

    // History
    historySubTab: "timeline", // 'timeline' | 'figures' | 'heritage' | 'quiz'
    historyEra: "ALL",
    historyRegion: "ALL",
    quizIndex: 0,
    quizSelected: null,
    quizScore: 0,
    quizFinished: false,

    // Ninh Binh Map (always full province, crisp multi-zoom Google Maps tiles)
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
    CHIAN_2_NATURE: ["Chian 2 Hang Múa", "Mua Cave Cafe"],
  };
  function albumLabel(code) {
    const pair = ALBUM_LABELS[code] || [code, code];
    return isEn() ? pair[1] : pair[0];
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

  function switchTab(tab, scrollTop = true) {
    const prevIdx = TAB_ORDER.indexOf(state.activeTab);
    const nextIdx = TAB_ORDER.indexOf(tab);
    const dirClass = prevIdx !== -1 && nextIdx !== -1 && prevIdx !== nextIdx
      ? (nextIdx > prevIdx ? "slide-right" : "slide-left")
      : "";

    state.activeTab = tab;
    document.querySelectorAll(".tab-panel").forEach((p) => {
      p.classList.remove("active", "slide-right", "slide-left");
    });
    const target = document.getElementById("tab-" + tab);
    if (target) {
      void target.offsetWidth;
      target.classList.add("active");
      if (dirClass) target.classList.add(dirClass);
    }

    document.querySelectorAll("[data-tab]").forEach((btn) => {
      if (btn.classList.contains("nav-link") || btn.classList.contains("bottom-nav-btn")) {
        btn.classList.toggle("active", btn.getAttribute("data-tab") === tab);
      }
    });
    renderTab(tab);
    if (scrollTop) window.scrollTo({ top: 0, behavior: "smooth" });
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
          ["☕", "Chian 2 Cafe & Koi", "Riverside nature cafe, Koi pond & campfire"],
          ["🍽", "Local Dining", "Vietnamese dishes, snacks, cocktails & craft beer"],
          ["🛵", "Motorbikes & Tours", "Scooter rentals & Trang An / Mua Cave tickets"],
          ["🅿️", "Free Parking", "24/7 secure parking for bikes and cars"],
        ]
      : [
          ["🏊", "Hồ bơi sân vườn", "Hồ bơi lớn & bể bơi 4 mùa mini riêng"],
          ["📶", "Wi-Fi tốc độ cao", "Phủ sóng toàn khuôn viên phòng & cafe"],
          ["☕", "Chian 2 Cafe & Koi", "Cafe ven sông, hồ cá Koi & đốt lửa trại"],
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
    const featuredRooms = DATA.rooms.slice(0, 3);

    el.innerHTML = `
      <div class="hero-wrap">
        <img src="${esc(DATA.meta.heroImage)}" alt="Chian Homes Ninh Bình" class="hero-bg" />
        <div class="hero-scrim"></div>
        <div class="hero-content">
          <div class="hero-top-row">
            <span class="hero-pill">📍 ${t("Hoa Lư • Ninh Bình", "Hoa Lu • Ninh Binh")}</span>
            <span class="hero-pill">★ ${esc(DATA.meta.ratingScore)} &bull; ${DATA.meta.reviewCount} ${t("đánh giá", "reviews")}</span>
          </div>
          <div class="hero-logo-row">
            <img src="${esc(DATA.meta.logoWordmark)}" alt="Chian Homes" class="hero-wordmark" />
          </div>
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
                ["CHIAN_1", t("Chian 1 Hoa Lư", "Chian 1")],
                ["CHIAN_HOTEL", t("Chian Hotel", "Chian Hotel")],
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
                    <img src="${esc(b.image)}" alt="${esc(b.name)}" loading="lazy" />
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

      <!-- Featured Rooms -->
      <div class="section-block">
        <div class="section-header">
          <div>
            <p class="eyebrow">${t("Hạng phòng tiêu biểu", "Signature stays")}</p>
            <h2 class="section-title">${t("Nghỉ dưỡng tinh tế & tiện nghi", "Warm, organic comfort")}</h2>
          </div>
          <button class="btn btn-ghost" id="homeAllRooms">${t("Tất cả phòng →", "All rooms →")}</button>
        </div>
        <div class="grid-3">
          ${featuredRooms.map((r) => roomCardHtml(r)).join("")}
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

    el.querySelector("#heroBookBtn").onclick = () => switchTab("booking");
    el.querySelector("#heroRoomsBtn").onclick = () => switchTab("rooms");
    el.querySelector("#homeGoContact").onclick = () => switchTab("contact");
    el.querySelector("#homeAllRooms").onclick = () => switchTab("rooms");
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
        state.mapOrigin = btn.getAttribute("data-go-contact-origin");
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

    bindRoomCardActions(el);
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
            ${r.branchId === "CHIAN_2" ? "Chian 2 Hang Múa" : "Chian 1 Hoa Lư"} &bull; ${r.roomCount} ${t("căn", "units")}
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
            ["CHIAN_1", t("Chian 1 Hoa Lư", "Chian 1 Hoa Lu")],
            ["CHIAN_HOTEL", t("Chian Hotel", "Chian Hotel")],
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
                        <td>${r.branchId === "CHIAN_2" ? "Chian 2" : "Chian 1"}</td>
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
          ? `<div class="card" style="padding:28px; display:flex; gap:20px; align-items:center; flex-wrap:wrap; margin-bottom:16px;">
              <img src="assets/img/real_chian1_night_walk.jpg" alt="Chian Hotel • 75 Trịnh Tú" style="width:260px; max-width:100%; aspect-ratio:16/10; object-fit:cover; border-radius:var(--radius-md);" />
              <div style="flex:1; min-width:240px; display:flex; flex-direction:column; gap:10px;">
                <span class="badge badge-coming-soon" style="align-self:flex-start;">${t("Khách sạn boutique • Sắp khai trương", "Boutique Hotel • Coming Soon")}</span>
                <h3 style="margin:0; font-family:var(--font-display); font-size:24px;">${t("Chian Hotel • 75 Trịnh Tú", "Chian Hotel • 75 Trinh Tu")}</h3>
                <p style="margin:0; color:var(--text-muted); font-size:14px;">
                  ${t(
                    "75 Đường Trịnh Tú, Khu đô thị Xuân Thành, TP. Hoa Lư, Ninh Bình. Vui lòng mở mục Đặt Phòng để xem phòng trống và đặt trực tuyến.",
                    "75 Trinh Tu St, Xuan Thanh Urban Area, Hoa Lu City, Ninh Binh. Open Booking to check live availability and reserve online."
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

  // ---------- 3. GALLERY (HD Chian 1 first, Chian 2, Chian Hotel placeholder) ----------
  function renderGallery() {
    const el = document.getElementById("tab-gallery");
    const isHotelTab = state.galBranch === "CHIAN_HOTEL";
    const chian1Count = DATA.gallery.filter((p) => p.branchId === "CHIAN_1").length;
    const chian2Count = DATA.gallery.filter((p) => p.branchId === "CHIAN_2").length;
    const hotelPhotos = DATA.gallery.filter((p) => p.branchId === "CHIAN_HOTEL");

    const branchFiltered = DATA.gallery.filter((p) => {
      if (state.galBranch === "CHIAN_1") return p.branchId === "CHIAN_1";
      if (state.galBranch === "CHIAN_2") return p.branchId === "CHIAN_2";
      if (state.galBranch === "CHIAN_HOTEL") return p.branchId === "CHIAN_HOTEL";
      return true;
    });
    const albumsAvailable = ["ALL", ...new Set(branchFiltered.map((p) => p.album))];
    if (!albumsAvailable.includes(state.galAlbum)) state.galAlbum = "ALL";

    const finalPhotos =
      state.galAlbum === "ALL" ? branchFiltered : branchFiltered.filter((p) => p.album === state.galAlbum);
    const visible = finalPhotos.slice(0, state.galLimit);

    el.innerHTML = `
      <div class="gallery-cover">
        <img src="assets/img/real_chian1_day.jpg" alt="Chian Homes Gallery" />
        <div class="gallery-cover-overlay"></div>
        <div class="gallery-cover-inner">
          <p class="eyebrow" style="color:rgba(255,248,240,0.85);">NINH BÌNH • HOA LƯ &amp; HANG MÚA</p>
          <h1>Chian Homes</h1>
          <p style="margin:0; font-size:13px; letter-spacing:0.14em; text-transform:uppercase; opacity:0.9;">
            ${t(`BỘ SƯU TẬP ${DATA.gallery.length} ẢNH HD THỰC TẾ`, `${DATA.gallery.length} HD AUTHENTIC PHOTOGRAPHS`)}
          </p>
        </div>
      </div>

      <div class="gallery-toolbar">
        <div class="gallery-toolbar-top">
          <div class="chip-row">
            ${[
              ["ALL", `${t("TẤT CẢ", "ALL")} (${DATA.gallery.length})`],
              ["CHIAN_1", `CHIAN 1 (${chian1Count})`],
              ["CHIAN_2", `CHIAN 2 (${chian2Count})`],
              ["CHIAN_HOTEL", hotelPhotos.length ? `CHIAN HOTEL (${hotelPhotos.length})` : t("CHIAN HOTEL (Sắp cập nhật)", "CHIAN HOTEL (Soon)")],
            ]
              .map(
                ([k, lbl]) =>
                  `<button class="chip ${state.galBranch === k ? "active" : ""}" data-gbranch="${k}">${lbl}</button>`
              )
              .join("")}
          </div>
        </div>
        ${
          !isHotelTab || hotelPhotos.length
            ? (() => {
                const activeAlbumCount =
                  state.galAlbum === "ALL"
                    ? branchFiltered.length
                    : branchFiltered.filter((p) => p.album === state.galAlbum).length;
                return `<div class="album-dropdown ${state.galAlbumOpen ? "open" : ""}" id="galAlbumDropdown">
                  <button type="button" class="album-dropdown-trigger" id="galAlbumTrigger" aria-haspopup="listbox" aria-expanded="${state.galAlbumOpen ? "true" : "false"}">
                    <span>${t("Album", "Album")}: ${esc(albumLabel(state.galAlbum))} (${activeAlbumCount})</span>
                    <span class="album-dropdown-caret" aria-hidden="true">▾</span>
                  </button>
                  <div class="album-dropdown-menu" role="listbox" aria-label="${t("Chọn album ảnh", "Select photo album")}">
                    ${albumsAvailable
                      .map((a) => {
                        const cnt = a === "ALL" ? branchFiltered.length : branchFiltered.filter((p) => p.album === a).length;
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
              <h2 class="section-title">Chian Hotel &bull; 75 Trịnh Tú</h2>
              <p style="max-width:560px; margin:0; color:var(--text-muted); font-size:14px;">
                ${t(
                  "Bộ sưu tập ảnh thực tế của Chian Hotel (75 Đường Trịnh Tú, KĐT Xuân Thành, TP. Hoa Lư, Ninh Bình) đang được hoàn thiện và sẽ sớm được cập nhật tại đây.",
                  "Authentic photography for Chian Hotel (75 Trinh Tu St, Xuan Thanh Urban Area, Hoa Lu, Ninh Binh) is being prepared and will be published here soon."
                )}
              </p>
              <div class="hotel-placeholder-preview">
                <img src="assets/img/real_chian1_night_walk.jpg" alt="Chian Hotel preview" />
                <div class="hotel-placeholder-overlay">${t("Ảnh thực tế Chian Hotel đang cập nhật", "Chian Hotel Gallery Coming Soon")}</div>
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

  // ---------- 4. BOOKING (Chian Homestay full-bleed KiotViet + Dedicated Chian Hotel Direct API Booking) ----------
  function sanitizeHttpsProxyUrl(raw) {
    const clean = String(raw || "").trim().replace(/\/+$/, "");
    if (!clean) return "";
    try {
      const u = new URL(clean);
      if (u.protocol !== "https:") return "";
      const h = (u.hostname || "").toLowerCase();
      if (
        !h ||
        h === "localhost" ||
        h === "0.0.0.0" ||
        h === "::1" ||
        h === "[::1]" ||
        h.startsWith("127.") ||
        h.startsWith("10.") ||
        h.startsWith("192.168.") ||
        h.startsWith("169.254.")
      ) {
        return "";
      }
      const path = (u.pathname || "").replace(/\/+$/, "");
      return `${u.origin}${path}`;
    } catch {
      return "";
    }
  }

  function normalizeKiotHotelRooms(rawData) {
    const list = Array.isArray(rawData)
      ? rawData
      : Array.isArray(rawData?.data)
        ? rawData.data
        : Array.isArray(rawData?.items)
          ? rawData.items
          : [];
    return list
      .map((item) => {
        const id = Number(item.id ?? item.roomClassId ?? item.Id);
        if (!Number.isInteger(id) || id <= 0) return null;
        const name = String(item.name ?? item.roomClassName ?? item.Name ?? `Hạng phòng #${id}`);
        const price = Number(
          item.dailyPrice ??
            item.priceByDay ??
            item.overnightPrice ??
            item.basePrice ??
            item.price ??
            0
        );
        const rawAvail =
          item.availableRooms ??
          item.totalRoomAvailable ??
          item.emptyRoomCount ??
          item.availableCount ??
          item.totalRooms ??
          1;
        const available = Math.max(0, Number(rawAvail) || 0);
        const maxAdults = Number(item.maxAdults ?? item.standardAdults ?? item.capacity ?? 2) || 2;
        const desc = String(item.description ?? item.note ?? "").trim();
        return { id, name, price, available, maxAdults, desc };
      })
      .filter(Boolean);
  }

  async function fetchChianHotelAvailability() {
    const proxyBase = sanitizeHttpsProxyUrl(state.hotelProxyUrl);
    if (!proxyBase) {
      state.hotelError = t(
        "Vui lòng nhập địa chỉ HTTPS hợp lệ của máy chủ trung gian KiotViet Hotel.",
        "Please enter a valid HTTPS proxy URL for KiotViet Hotel."
      );
      renderBooking();
      return;
    }
    if (!state.hotelCheckIn || !state.hotelCheckOut || state.hotelCheckOut <= state.hotelCheckIn) {
      state.hotelError = t(
        "Ngày trả phòng phải sau ngày nhận phòng ít nhất 1 đêm.",
        "Check-out date must be at least 1 night after check-in."
      );
      renderBooking();
      return;
    }

    state.hotelLoading = true;
    state.hotelError = "";
    state.hotelBookingResult = null;
    renderBooking();

    try {
      if (!state.hotelBranches.length) {
        const bRes = await fetch(`${proxyBase}/api/branches`, { headers: { Accept: "application/json" } });
        const bJson = await bRes.json().catch(() => ({}));
        if (bRes.ok && bJson.ok) {
          const rawB = Array.isArray(bJson.data)
            ? bJson.data
            : Array.isArray(bJson.data?.data)
              ? bJson.data.data
              : [];
          state.hotelBranches = rawB
            .map((b) => ({
              id: Number(b.id ?? b.branchId ?? b.Id),
              name: String(b.branchName ?? b.name ?? b.Name ?? "Chian Hotel"),
              address: String(b.address ?? ""),
            }))
            .filter((b) => Number.isInteger(b.id) && b.id > 0);
          if (!state.hotelBranchId && state.hotelBranches.length) {
            const preferred =
              state.hotelBranches.find((b) => /hotel|chian/i.test(b.name)) || state.hotelBranches[0];
            state.hotelBranchId = preferred.id;
          }
        }
      }

      const qs = new URLSearchParams({
        startDate: state.hotelCheckIn,
        endDate: state.hotelCheckOut,
      });
      if (state.hotelBranchId) qs.set("branchId", String(state.hotelBranchId));

      const rRes = await fetch(`${proxyBase}/api/rooms?${qs.toString()}`, {
        headers: { Accept: "application/json" },
      });
      const rJson = await rRes.json().catch(() => ({}));
      if (!rRes.ok || !rJson.ok) {
        throw new Error(
          rJson.message ||
            t("Không thể tải danh sách phòng trống từ KiotViet Hotel.", "Could not load rooms from KiotViet Hotel.")
        );
      }

      const rooms = normalizeKiotHotelRooms(rJson.data);
      state.hotelRooms = rooms;
      const nextQty = {};
      rooms.forEach((rm) => {
        const prev = Number(state.hotelQty[rm.id] || 0);
        if (prev > 0 && rm.available > 0) {
          nextQty[rm.id] = Math.min(prev, rm.available);
        }
      });
      state.hotelQty = nextQty;
      state.hotelError = "";
    } catch (err) {
      state.hotelError =
        (err && err.message) ||
        t("Lỗi kết nối tới máy chủ KiotViet Hotel. Vui lòng thử lại.", "Failed to connect to KiotViet Hotel API.");
    } finally {
      state.hotelLoading = false;
      renderBooking();
    }
  }

  async function submitChianHotelOrder() {
    const proxyBase = sanitizeHttpsProxyUrl(state.hotelProxyUrl);
    if (!proxyBase) {
      state.hotelError = t("Chưa cấu hình địa chỉ máy chủ trung gian KiotViet Hotel.", "Proxy URL not configured.");
      renderBooking();
      return;
    }

    const name = String(state.hotelGuestName || "").trim();
    const phoneDigits = String(state.hotelGuestPhone || "").replace(/[^\d+]/g, "");
    const email = String(state.hotelGuestEmail || "").trim();
    const note = String(state.hotelGuestNote || "").trim();
    const orderDetails = Object.entries(state.hotelQty)
      .map(([id, qty]) => ({ roomClassId: Number(id), quantity: Number(qty) }))
      .filter((d) => Number.isInteger(d.roomClassId) && d.roomClassId > 0 && d.quantity > 0);

    if (orderDetails.length === 0) {
      state.hotelError = t("Vui lòng chọn ít nhất 1 hạng phòng trước khi đặt.", "Please select at least 1 room.");
      renderBooking();
      return;
    }
    if (name.length < 2) {
      state.hotelError = t("Vui lòng nhập họ tên khách lưu trú.", "Please enter guest full name.");
      renderBooking();
      return;
    }
    if (phoneDigits.length < 8) {
      state.hotelError = t("Vui lòng nhập số điện thoại hợp lệ (ít nhất 8 chữ số).", "Please enter a valid phone number.");
      renderBooking();
      return;
    }
    if (!state.hotelCheckIn || !state.hotelCheckOut || state.hotelCheckOut <= state.hotelCheckIn) {
      state.hotelError = t("Ngày trả phòng phải sau ngày nhận phòng.", "Check-out must be after check-in.");
      renderBooking();
      return;
    }
    if (!state.hotelBranchId) {
      state.hotelError = t("Thiếu thông tin chi nhánh KiotViet Hotel. Bấm 'Tìm phòng trống' để đồng bộ lại.", "Missing hotel branch ID. Please search rooms again.");
      renderBooking();
      return;
    }

    state.hotelSubmitting = true;
    state.hotelError = "";
    renderBooking();

    try {
      const res = await fetch(`${proxyBase}/api/orders`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Accept: "application/json",
        },
        body: JSON.stringify({
          phone: phoneDigits,
          customerName: name,
          email: email || undefined,
          checkInTime: `${state.hotelCheckIn} 14:00:00`,
          checkOutTime: `${state.hotelCheckOut} 12:00:00`,
          branchId: state.hotelBranchId,
          note: note ? `${note} (${state.hotelGuests} khách)` : `Đặt từ chianhomes.com (${state.hotelGuests} khách)`,
          orderDetails,
        }),
      });
      const json = await res.json().catch(() => ({}));
      if (!res.ok || !json.ok) {
        throw new Error(
          json.message ||
            t("KiotViet Hotel không thể tạo đơn đặt phòng lúc này.", "KiotViet Hotel could not create this booking.")
        );
      }

      const d = json.data || {};
      state.hotelBookingResult = {
        code: String(d.code ?? d.bookingCode ?? d.orderCode ?? d.id ?? "OK"),
        customerName: name,
        phone: phoneDigits,
        checkIn: state.hotelCheckIn,
        checkOut: state.hotelCheckOut,
        roomsSummary: orderDetails
          .map((od) => {
            const rm = state.hotelRooms.find((r) => r.id === od.roomClassId);
            return `${rm ? rm.name : "#" + od.roomClassId} × ${od.quantity}`;
          })
          .join(", "),
      };
      state.hotelQty = {};
      state.hotelError = "";
    } catch (err) {
      state.hotelError =
        (err && err.message) ||
        t("Gửi đơn đặt phòng thất bại. Vui lòng thử lại hoặc gọi hotline.", "Booking submission failed. Please try again.");
    } finally {
      state.hotelSubmitting = false;
      renderBooking();
    }
  }

  function renderBooking() {
    const el = document.getElementById("tab-booking");
    const hotelKiotUrl = DATA.meta.chianHotelKiotVietUrl || "https://bookhotel.kiotviet.vn/chianhotel";
    const isHotelKiot = state.bookingTab === "kiotviet_hotel";

    if (!isHotelKiot) {
      el.innerHTML = `
        <div class="kiotviet-topbar">
          <div class="segmented-tabs">
            <button class="seg-btn active" data-btab="kiotviet">${t("Chian Homestay", "Chian Homestay")}</button>
            <button class="seg-btn" data-btab="kiotviet_hotel">${t("Chian Hotel", "Chian Hotel")}</button>
          </div>
          <a class="btn btn-primary btn-sm" href="${esc(DATA.meta.kiotVietUrl)}" target="_blank" rel="noopener">
            ${t("Mở tab mới • Chian Homestay ↗", "Open Booking ↗")}
          </a>
        </div>

        <div class="kiotviet-fullbleed">
          <iframe src="${esc(DATA.meta.kiotVietUrl)}" title="Đặt phòng Chian Homestay" loading="eager" referrerpolicy="no-referrer-when-downgrade"></iframe>
        </div>

        <p class="kiotviet-footnote">
          ${t(
            "Nếu trang đặt phòng không tải được trên trình duyệt, bấm nút 'Mở tab mới' ở góc trên.",
            "If the embedded booking view does not load in your browser, use the 'Open' button above."
          )}
        </p>
      `;

      el.querySelectorAll("[data-btab]").forEach((btn) => {
        btn.onclick = () => {
          state.bookingTab = btn.getAttribute("data-btab") === "kiotviet_hotel" ? "kiotviet_hotel" : "kiotviet";
          renderBooking();
        };
      });
      return;
    }

    const proxyBase = sanitizeHttpsProxyUrl(state.hotelProxyUrl);
    const nights = diffNights(state.hotelCheckIn, state.hotelCheckOut);
    const selectedEntries = Object.entries(state.hotelQty)
      .map(([id, qty]) => {
        const room = state.hotelRooms.find((r) => r.id === Number(id));
        return room && Number(qty) > 0 ? { room, qty: Number(qty) } : null;
      })
      .filter(Boolean);
    const totalRoomsSelected = selectedEntries.reduce((sum, item) => sum + item.qty, 0);
    const estimatedTotal = selectedEntries.reduce((sum, item) => sum + item.room.price * item.qty * nights, 0);

    if (proxyBase && !state.hotelAutoFetched && !state.hotelLoading) {
      state.hotelAutoFetched = true;
      setTimeout(() => fetchChianHotelAvailability(), 0);
    }

    el.innerHTML = `
      <div class="kiotviet-topbar">
        <div class="segmented-tabs">
          <button class="seg-btn" data-btab="kiotviet">${t("Chian Homestay", "Chian Homestay")}</button>
          <button class="seg-btn active" data-btab="kiotviet_hotel">${t("Chian Hotel", "Chian Hotel")}</button>
        </div>
        <div style="display:flex; gap:8px; flex-wrap:wrap; align-items:center;">
          <button type="button" class="btn btn-outline btn-sm" id="hotelToggleProxyBtn">
            ${t("Kết nối API", "API Endpoint")}
          </button>
          <a class="btn btn-primary btn-sm" href="${esc(hotelKiotUrl)}" target="_blank" rel="noopener">
            ${t("Cổng KiotViet Hotel ↗", "KiotViet Portal ↗")}
          </a>
        </div>
      </div>

      <div class="hotel-booking-shell">
        <div class="card hotel-booking-banner">
          <div>
            <p class="eyebrow" style="margin:0 0 4px;">${t("ĐẶT PHÒNG TRỰC TIẾP • KIOTVIET HOTEL API", "DIRECT BOOKING • KIOTVIET HOTEL API")}</p>
            <h2 class="section-title" style="margin:0 0 4px;">Chian Hotel &bull; 75 Trịnh Tú, TP. Hoa Lư</h2>
            <p style="margin:0; font-size:13.5px; color:var(--text-muted);">
              ${t(
                "Tra cứu phòng trống theo thời gian thực và gửi đơn đặt phòng thẳng về hệ thống lễ tân KiotViet của Chian Hotel.",
                "Check live availability and send reservations straight to Chian Hotel's KiotViet desk."
              )}
            </p>
          </div>
          <div style="display:flex; gap:8px; flex-wrap:wrap;">
            <a class="btn btn-outline btn-sm" href="${esc(DATA.meta.phoneHref)}">📞 ${esc(DATA.meta.phoneDisplay)}</a>
            <a class="btn btn-outline btn-sm" href="${esc(DATA.meta.zaloUrl)}" target="_blank" rel="noopener">Zalo</a>
          </div>
        </div>

        ${
          !proxyBase || state.hotelShowProxyPanel
            ? `<div class="hotel-proxy-config">
                <div style="font-size:13px; font-weight:700;">
                  ${
                    proxyBase
                      ? t("Máy chủ trung gian KiotViet Hotel API đang kết nối:", "Connected KiotViet Hotel API Proxy:")
                      : t("Kết nối máy chủ trung gian KiotViet Hotel API (Cloudflare Worker)", "Connect KiotViet Hotel API Proxy (Cloudflare Worker)")
                  }
                </div>
                <p style="margin:0; font-size:12.5px; color:var(--text-muted);">
                  ${t(
                    "Vì bảo mật, Mã bảo mật & Client ID KiotViet được lưu hoàn toàn trên Cloudflare Worker Secrets — không lưu trên trình duyệt. Dán địa chỉ HTTPS Worker tại đây để kích hoạt đồng bộ phòng & đẩy đơn trực tiếp:",
                    "For security, KiotViet API keys live only in Cloudflare Worker Secrets — never in the browser. Paste your HTTPS Worker URL below:"
                  )}
                </p>
                <div class="hotel-proxy-row">
                  <input type="url" id="hotelProxyInput" value="${esc(state.hotelProxyUrl)}" placeholder="https://chian-hotel-kiotviet-proxy.your-name.workers.dev" />
                  <button type="button" class="btn btn-primary btn-sm" id="hotelProxySaveBtn">${t("Lưu & Đồng bộ", "Save & Sync")}</button>
                  ${
                    proxyBase
                      ? `<button type="button" class="btn btn-outline btn-sm" id="hotelProxyClearBtn">${t("Ngắt kết nối", "Disconnect")}</button>`
                      : ""
                  }
                </div>
              </div>`
            : ""
        }

        <div class="card hotel-search-bar">
          <div class="field">
            <label for="hotelCheckIn">${t("Ngày nhận phòng (14:00)", "Check-in (14:00)")}</label>
            <input type="date" id="hotelCheckIn" value="${esc(state.hotelCheckIn)}" min="${esc(formatDateInput(0))}" />
          </div>
          <div class="field">
            <label for="hotelCheckOut">${t("Ngày trả phòng (12:00)", "Check-out (12:00)")}</label>
            <input type="date" id="hotelCheckOut" value="${esc(state.hotelCheckOut)}" min="${esc(state.hotelCheckIn || formatDateInput(1))}" />
          </div>
          <div class="field">
            <label for="hotelGuests">${t("Số khách", "Guests")}</label>
            <select id="hotelGuests">
              ${[1, 2, 3, 4, 5, 6, 8, 10]
                .map((n) => `<option value="${n}" ${state.hotelGuests === n ? "selected" : ""}>${n} ${t("khách", "guests")}</option>`)
                .join("")}
            </select>
          </div>
          <button type="button" class="btn btn-primary" id="hotelSearchBtn" ${state.hotelLoading ? "disabled" : ""}>
            ${state.hotelLoading ? t("Đang tải phòng...", "Checking...") : t("Tìm phòng trống", "Check Availability")}
          </button>
        </div>

        ${
          state.hotelBranches.length > 1
            ? `<div class="chip-row">
                ${state.hotelBranches
                  .map(
                    (b) =>
                      `<button type="button" class="chip ${state.hotelBranchId === b.id ? "active" : ""}" data-hbranch="${b.id}">${esc(b.name)}</button>`
                  )
                  .join("")}
              </div>`
            : ""
        }

        ${
          state.hotelError
            ? `<div class="card" style="padding:14px 16px; border-color:var(--error); color:var(--error); font-size:13.5px; font-weight:600;">
                ${esc(state.hotelError)}
              </div>`
            : ""
        }

        ${
          state.hotelBookingResult
            ? `<div class="hotel-success-card">
                <div class="eyebrow" style="margin:0; color:inherit;">${t("✓ ĐÃ ĐẨY ĐƠN VỀ KIOTVIET HOTEL", "✓ BOOKING SENT TO KIOTVIET HOTEL")}</div>
                <h3 class="section-title" style="margin:0;">${t("Mã đặt phòng:", "Booking Code:")} ${esc(state.hotelBookingResult.code)}</h3>
                <p style="margin:0; font-size:14px;">
                  <strong>${esc(state.hotelBookingResult.customerName)}</strong> &bull; ${esc(state.hotelBookingResult.phone)}<br/>
                  ${t("Nhận phòng", "Check-in")}: <strong>${esc(state.hotelBookingResult.checkIn)} (14:00)</strong> &rarr;
                  ${t("Trả phòng", "Check-out")}: <strong>${esc(state.hotelBookingResult.checkOut)} (12:00)</strong><br/>
                  ${t("Phòng đã đặt", "Rooms")}: <strong>${esc(state.hotelBookingResult.roomsSummary)}</strong>
                </p>
                <div>
                  <button type="button" class="btn btn-primary btn-sm" id="hotelNewBookingBtn">${t("Đặt thêm đơn mới", "Create another booking")}</button>
                </div>
              </div>`
            : ""
        }

        ${
          proxyBase
            ? `<div class="hotel-booking-grid">
                <div class="hotel-room-list">
                  <div style="display:flex; justify-content:space-between; align-items:center; gap:8px;">
                    <h3 class="section-title" style="margin:0; font-size:18px;">
                      ${t(`Hạng phòng trống (${nights} đêm)`, `Available Rooms (${nights} night${nights > 1 ? "s" : ""})`)}
                    </h3>
                    <span class="badge badge-olive">${state.hotelRooms.length} ${t("hạng phòng", "types")}</span>
                  </div>
                  ${
                    state.hotelLoading
                      ? `<div class="card hotel-status-card"><p style="margin:0; color:var(--text-muted);">${t("Đang đồng bộ phòng trống trực tiếp từ KiotViet Hotel...", "Syncing live room availability from KiotViet Hotel...")}</p></div>`
                      : state.hotelRooms.length === 0
                        ? `<div class="card hotel-status-card">
                            <p style="margin:0; color:var(--text-muted);">
                              ${t(
                                "Chưa có dữ liệu hạng phòng cho ngày đã chọn. Bấm 'Tìm phòng trống' để tải lại hoặc gọi hotline để kiểm tra nhanh.",
                                "No available room classes returned for these dates. Tap 'Check Availability' to refresh."
                              )}
                            </p>
                          </div>`
                        : state.hotelRooms
                            .map((rm) => {
                              const q = Number(state.hotelQty[rm.id] || 0);
                              const soldOut = rm.available <= 0;
                              return `<div class="card hotel-room-row ${q > 0 ? "selected" : ""}">
                                <div style="flex:1; min-width:200px;">
                                  <div style="display:flex; gap:8px; align-items:center; flex-wrap:wrap;">
                                    <strong style="font-size:16px;">${esc(rm.name)}</strong>
                                    <span class="badge ${soldOut ? "badge-coming-soon" : "badge-olive"}">
                                      ${soldOut ? t("Hết phòng", "Sold out") : t(`Còn ${rm.available} phòng`, `${rm.available} left`)}
                                    </span>
                                  </div>
                                  <div style="font-size:12.5px; color:var(--text-muted); margin-top:4px;">
                                    ${t(`Tối đa ${rm.maxAdults} khách`, `Up to ${rm.maxAdults} guests`)}${rm.desc ? ` &bull; ${esc(rm.desc)}` : ""}
                                  </div>
                                  ${
                                    rm.price > 0
                                      ? `<div style="margin-top:6px; font-weight:700; color:var(--primary); font-size:15px;">
                                          ${formatVnd(rm.price)} <span style="font-size:12px; font-weight:500; color:var(--text-muted);">/ ${t("đêm", "night")}</span>
                                        </div>`
                                      : ""
                                  }
                                </div>
                                <div class="hotel-room-qty">
                                  <button type="button" class="btn btn-outline btn-sm" data-hqty-dec="${rm.id}" ${q <= 0 ? "disabled" : ""} aria-label="${t("Giảm số phòng", "Decrease rooms")}">−</button>
                                  <strong style="min-width:24px; text-align:center;">${q}</strong>
                                  <button type="button" class="btn btn-primary btn-sm" data-hqty-inc="${rm.id}" ${soldOut || q >= rm.available ? "disabled" : ""} aria-label="${t("Tăng số phòng", "Increase rooms")}">+</button>
                                </div>
                              </div>`;
                            })
                            .join("")
                  }
                </div>

                <form class="card hotel-status-card" id="hotelBookingForm" novalidate>
                  <h3 class="section-title" style="margin:0; font-size:18px;">${t("Thông tin khách đặt phòng", "Guest Details")}</h3>
                  <div class="field">
                    <label for="hotelGuestName">${t("Họ và tên *", "Full name *")}</label>
                    <input type="text" id="hotelGuestName" required maxlength="120" value="${esc(state.hotelGuestName)}" placeholder="${t("Nguyễn Văn A", "Your full name")}" />
                  </div>
                  <div class="field">
                    <label for="hotelGuestPhone">${t("Số điện thoại / Zalo *", "Phone / Zalo *")}</label>
                    <input type="tel" id="hotelGuestPhone" required maxlength="20" value="${esc(state.hotelGuestPhone)}" placeholder="09xx xxx xxx" />
                  </div>
                  <div class="field">
                    <label for="hotelGuestEmail">${t("Email nhận xác nhận (tuỳ chọn)", "Email (optional)")}</label>
                    <input type="email" id="hotelGuestEmail" maxlength="120" value="${esc(state.hotelGuestEmail)}" placeholder="email@example.com" />
                  </div>
                  <div class="field">
                    <label for="hotelGuestNote">${t("Ghi chú cho lễ tân", "Note for reception")}</label>
                    <textarea id="hotelGuestNote" rows="2" maxlength="500" placeholder="${t("Giờ đến dự kiến, yêu cầu giường phụ...", "Arrival time, extra bed request...")}">${esc(state.hotelGuestNote)}</textarea>
                  </div>

                  <div style="padding:12px 14px; border-radius:12px; background:var(--surface-mid); font-size:13px; display:flex; flex-direction:column; gap:4px;">
                    <div style="display:flex; justify-content:space-between;">
                      <span>${t("Thời gian lưu trú", "Stay")}:</span>
                      <strong>${esc(state.hotelCheckIn)} → ${esc(state.hotelCheckOut)} (${nights} ${t("đêm", "nights")})</strong>
                    </div>
                    <div style="display:flex; justify-content:space-between;">
                      <span>${t("Số phòng đã chọn", "Selected rooms")}:</span>
                      <strong>${totalRoomsSelected} ${t("phòng", "room(s)")}</strong>
                    </div>
                    ${
                      estimatedTotal > 0
                        ? `<div style="display:flex; justify-content:space-between; font-size:14.5px; margin-top:4px; padding-top:6px; border-top:1px solid var(--outline-variant);">
                            <span>${t("Tạm tính", "Estimated total")}:</span>
                            <strong style="color:var(--primary);">${formatVnd(estimatedTotal)}</strong>
                          </div>`
                        : ""
                    }
                  </div>

                  <button type="submit" class="btn btn-primary" id="hotelSubmitOrderBtn" ${state.hotelSubmitting || totalRoomsSelected === 0 ? "disabled" : ""}>
                    ${
                      state.hotelSubmitting
                        ? t("Đang gửi đơn về KiotViet...", "Sending to KiotViet...")
                        : t("Đặt phòng ngay (Gửi thẳng KiotViet)", "Book Now (Direct to KiotViet)")
                    }
                  </button>
                </form>
              </div>`
            : `<div class="card hotel-status-card">
                <div style="display:flex; justify-content:space-between; align-items:center; gap:12px; flex-wrap:wrap;">
                  <div>
                    <strong style="font-size:15.5px;">${t("Đặt phòng nhanh qua cổng KiotViet Chian Hotel", "Quick Booking via KiotViet Chian Hotel Portal")}</strong>
                    <p style="margin:4px 0 0; font-size:13px; color:var(--text-muted);">
                      ${t(
                        "Trong lúc chờ kết nối địa chỉ Cloudflare Worker API ở khung trên, quý khách vẫn có thể đặt phòng Chian Hotel ngay lập tức tại đây.",
                        "While the Cloudflare Worker API endpoint above is being connected, you can book Chian Hotel immediately below."
                      )}
                    </p>
                  </div>
                  <button type="button" class="btn btn-primary btn-sm" id="hotelFallbackToggleBtn">
                    ${state.hotelShowFallbackIframe ? t("Thu gọn cổng KiotViet", "Hide KiotViet Portal") : t("Mở cổng KiotViet ngay tại đây", "Open KiotViet Portal Here")}
                  </button>
                </div>
              </div>
              ${
                state.hotelShowFallbackIframe
                  ? `<div class="kiotviet-fullbleed">
                      <iframe src="${esc(hotelKiotUrl)}" title="Đặt phòng Chian Hotel" loading="eager" referrerpolicy="no-referrer-when-downgrade"></iframe>
                    </div>`
                  : ""
              }`
        }
      </div>
    `;

    el.querySelectorAll("[data-btab]").forEach((btn) => {
      btn.onclick = () => {
        state.bookingTab = btn.getAttribute("data-btab") === "kiotviet_hotel" ? "kiotviet_hotel" : "kiotviet";
        renderBooking();
      };
    });

    const toggleProxyBtn = el.querySelector("#hotelToggleProxyBtn");
    if (toggleProxyBtn) {
      toggleProxyBtn.onclick = () => {
        state.hotelShowProxyPanel = !state.hotelShowProxyPanel;
        renderBooking();
      };
    }

    const proxySaveBtn = el.querySelector("#hotelProxySaveBtn");
    if (proxySaveBtn) {
      proxySaveBtn.onclick = () => {
        const raw = el.querySelector("#hotelProxyInput")?.value || "";
        const valid = sanitizeHttpsProxyUrl(raw);
        if (!valid) {
          state.hotelError = t(
            "Địa chỉ máy chủ trung gian phải bắt đầu bằng https:// (ví dụ: https://chian-hotel-kiotviet-proxy.xxx.workers.dev).",
            "Proxy URL must be a public https:// endpoint."
          );
          renderBooking();
          return;
        }
        state.hotelProxyUrl = valid;
        saveJson("chian_hotel_proxy_url", valid);
        state.hotelBranches = [];
        state.hotelBranchId = null;
        state.hotelShowProxyPanel = false;
        state.hotelAutoFetched = true;
        fetchChianHotelAvailability();
      };
    }

    const proxyClearBtn = el.querySelector("#hotelProxyClearBtn");
    if (proxyClearBtn) {
      proxyClearBtn.onclick = () => {
        state.hotelProxyUrl = "";
        saveJson("chian_hotel_proxy_url", "");
        state.hotelBranches = [];
        state.hotelBranchId = null;
        state.hotelRooms = [];
        state.hotelQty = {};
        state.hotelAutoFetched = false;
        state.hotelError = "";
        renderBooking();
      };
    }

    const checkInInput = el.querySelector("#hotelCheckIn");
    if (checkInInput) {
      checkInInput.onchange = () => {
        state.hotelCheckIn = checkInInput.value;
        if (state.hotelCheckOut <= state.hotelCheckIn) {
          const d = new Date(state.hotelCheckIn);
          if (!Number.isNaN(d.getTime())) {
            d.setDate(d.getDate() + 1);
            state.hotelCheckOut = d.toISOString().slice(0, 10);
          }
        }
        renderBooking();
      };
    }
    const checkOutInput = el.querySelector("#hotelCheckOut");
    if (checkOutInput) {
      checkOutInput.onchange = () => {
        state.hotelCheckOut = checkOutInput.value;
        renderBooking();
      };
    }
    const guestsSelect = el.querySelector("#hotelGuests");
    if (guestsSelect) {
      guestsSelect.onchange = () => {
        state.hotelGuests = Number(guestsSelect.value) || 2;
      };
    }

    const searchBtn = el.querySelector("#hotelSearchBtn");
    if (searchBtn) {
      searchBtn.onclick = () => {
        if (!sanitizeHttpsProxyUrl(state.hotelProxyUrl)) {
          state.hotelShowProxyPanel = true;
          state.hotelShowFallbackIframe = true;
          state.hotelError = t(
            "Chưa kết nối địa chỉ Cloudflare Worker API. Bạn có thể dán URL Worker ở trên hoặc đặt ngay qua cổng KiotViet bên dưới.",
            "No API proxy URL configured yet. Paste your Worker URL above or use the KiotViet portal below."
          );
          renderBooking();
          return;
        }
        fetchChianHotelAvailability();
      };
    }

    el.querySelectorAll("[data-hbranch]").forEach((btn) => {
      btn.onclick = () => {
        state.hotelBranchId = Number(btn.getAttribute("data-hbranch")) || null;
        fetchChianHotelAvailability();
      };
    });

    el.querySelectorAll("[data-hqty-dec]").forEach((btn) => {
      btn.onclick = () => {
        const id = Number(btn.getAttribute("data-hqty-dec"));
        const cur = Number(state.hotelQty[id] || 0);
        if (cur <= 1) delete state.hotelQty[id];
        else state.hotelQty[id] = cur - 1;
        renderBooking();
      };
    });
    el.querySelectorAll("[data-hqty-inc]").forEach((btn) => {
      btn.onclick = () => {
        const id = Number(btn.getAttribute("data-hqty-inc"));
        const rm = state.hotelRooms.find((r) => r.id === id);
        if (!rm || rm.available <= 0) return;
        const cur = Number(state.hotelQty[id] || 0);
        if (cur < rm.available) {
          state.hotelQty[id] = cur + 1;
          renderBooking();
        }
      };
    });

    const nameEl = el.querySelector("#hotelGuestName");
    if (nameEl) nameEl.oninput = () => { state.hotelGuestName = nameEl.value; };
    const phoneEl = el.querySelector("#hotelGuestPhone");
    if (phoneEl) phoneEl.oninput = () => { state.hotelGuestPhone = phoneEl.value; };
    const emailEl = el.querySelector("#hotelGuestEmail");
    if (emailEl) emailEl.oninput = () => { state.hotelGuestEmail = emailEl.value; };
    const noteEl = el.querySelector("#hotelGuestNote");
    if (noteEl) noteEl.oninput = () => { state.hotelGuestNote = noteEl.value; };

    const formEl = el.querySelector("#hotelBookingForm");
    if (formEl) {
      formEl.onsubmit = (e) => {
        e.preventDefault();
        submitChianHotelOrder();
      };
    }

    const newBookingBtn = el.querySelector("#hotelNewBookingBtn");
    if (newBookingBtn) {
      newBookingBtn.onclick = () => {
        state.hotelBookingResult = null;
        fetchChianHotelAvailability();
      };
    }

    const fallbackBtn = el.querySelector("#hotelFallbackToggleBtn");
    if (fallbackBtn) {
      fallbackBtn.onclick = () => {
        state.hotelShowFallbackIframe = !state.hotelShowFallbackIframe;
        renderBooking();
      };
    }
  }

  // ---------- 5. VIETNAM HISTORY (Clean: no Vàng Son references) ----------
  function renderHistory() {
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
            .map(
              (c) => `
              <article class="card chapter-card ${c.highlightHoaLu ? "hoa-lu-highlight" : ""}" data-open-chapter="${esc(c.id)}">
                <div class="history-card-img">
                  <img src="${esc(c.image)}" alt="${esc(isEn() ? c.titleEn : c.titleVi)}" loading="lazy" data-hist-img="1" />
                  <span class="badge branch-img-badge">${esc(c.orderLabel)} &bull; ${esc(c.yearSpan)}</span>
                  <span class="badge hist-photo-count">${(c.images && c.images.length) || 1} ${t("ảnh", "photos")}</span>
                  ${c.highlightHoaLu ? `<span class="badge badge-gold branch-img-badge" style="left:auto; right:12px;">★ Hoa Lư</span>` : ""}
                </div>
                <div class="history-card-body">
                  <h3 class="branch-title" style="font-size:17.5px;">${esc(isEn() ? c.titleEn : c.titleVi)}</h3>
                  <p style="margin:0; font-size:12px; color:var(--secondary); font-weight:600;">${esc(isEn() ? c.capitalEn : c.capitalVi)}</p>
                  <p style="margin:4px 0 0; font-size:13px; color:var(--text-muted);">${esc(isEn() ? c.summaryEn : c.summaryVi)}</p>
                </div>
              </article>`
            )
            .join("")}
        </div>
      `;
    } else if (state.historySubTab === "figures") {
      bodyHtml = `
        <div class="grid-3">
          ${H.figures
            .map(
              (f) => `
              <article class="card chapter-card ${f.highlightHoaLu ? "hoa-lu-highlight" : ""}" data-open-figure="${esc(f.id)}">
                <div class="history-card-img">
                  <img src="${esc(f.image)}" alt="${esc(isEn() ? f.nameEn : f.nameVi)}" loading="lazy" data-hist-img="1" />
                  <span class="badge branch-img-badge ${f.sourceTag === "OFFICIAL_HISTORY" ? "badge-olive" : "badge-secondary"}">${esc(srcTagLabel(f.sourceTag))}</span>
                  <span class="badge hist-photo-count">${(f.images && f.images.length) || 1} ${t("ảnh", "photos")}</span>
                </div>
                <div class="history-card-body">
                  <h3 class="branch-title" style="font-size:17.5px;">${esc(isEn() ? f.nameEn : f.nameVi)}</h3>
                  <p style="margin:0; font-size:12px; color:var(--secondary); font-weight:600;">${esc(isEn() ? f.dynastyEn : f.dynastyVi)} &bull; ${esc(f.years)}</p>
                  <p style="margin:4px 0 0; font-size:13px; color:var(--text-muted);">${esc(isEn() ? f.roleEn : f.roleVi)}</p>
                </div>
              </article>`
            )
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
            .map(
              (s) => `
              <article class="card chapter-card ${s.region === "HOA_LU" ? "hoa-lu-highlight" : ""}" data-open-site="${esc(s.id)}">
                <div class="history-card-img">
                  <img src="${esc(s.image)}" alt="${esc(isEn() ? s.nameEn : s.nameVi)}" loading="lazy" data-hist-img="1" />
                  <span class="badge branch-img-badge">${esc(regionLabel(s.region))}</span>
                  <span class="badge hist-photo-count">${(s.images && s.images.length) || 1} ${t("ảnh", "photos")}</span>
                  ${s.isNationalTreasure ? `<span class="badge badge-gold branch-img-badge" style="left:auto; right:12px;">${t("Bảo vật QG", "Treasure")}</span>` : ""}
                </div>
                <div class="history-card-body">
                  <h3 class="branch-title" style="font-size:17.5px;">${esc(isEn() ? s.nameEn : s.nameVi)}</h3>
                  <p style="margin:0; font-size:12px; color:var(--secondary); font-weight:600;">${esc(isEn() ? s.locationEn : s.locationVi)}</p>
                  <p style="margin:4px 0 0; font-size:13px; color:var(--text-muted);">${esc(isEn() ? s.descriptionEn : s.descriptionVi)}</p>
                </div>
              </article>`
            )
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
            `${H.chapters.length} hồi sử • ${H.figures.length} nhân vật • ${H.sites.length} di tích & ảnh thật`,
            `${H.chapters.length} chapters • ${H.figures.length} figures • ${H.sites.length} real heritage sites`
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
  }

  function openHistoryModal(type, id) {
    const H = DATA.history;
    const modalBody = document.getElementById("detailModalContent");
    let itemTitle = "";
    let imgs = [];
    let bodyContent = "";

    if (type === "chapter") {
      const c = H.chapters.find((x) => x.id === id);
      if (!c) return;
      itemTitle = isEn() ? c.titleEn : c.titleVi;
      imgs = c.images && c.images.length ? c.images : [c.image];
      bodyContent = `
        <div class="modal-body" style="padding-top:16px;">
          <p class="eyebrow">${esc(c.orderLabel)} &bull; ${esc(c.yearSpan)} &bull; ${esc(isEn() ? c.capitalEn : c.capitalVi)}</p>
          <h2 class="section-title">${esc(itemTitle)}</h2>
          <p style="margin:12px 0; color:var(--text-muted);">${esc(isEn() ? c.storyEn : c.storyVi)}</p>
          <div class="grid-2" style="margin-top:14px;">
            <div class="card" style="padding:14px; background:var(--surface-mid);">
              <div class="eyebrow">${t("Việt Nam", "Vietnam")}</div>
              <div style="font-size:13.5px;">${esc(isEn() ? c.vietnamEventEn : c.vietnamEventVi)}</div>
            </div>
            <div class="card" style="padding:14px; background:var(--surface-mid);">
              <div class="eyebrow">${t("Thế giới cùng thời", "World context")}</div>
              <div style="font-size:13.5px;">${esc(isEn() ? c.worldEventEn : c.worldEventVi)}</div>
            </div>
          </div>
        </div>
      `;
    } else if (type === "figure") {
      const f = H.figures.find((x) => x.id === id);
      if (!f) return;
      itemTitle = isEn() ? f.nameEn : f.nameVi;
      imgs = f.images && f.images.length ? f.images : [f.image];
      bodyContent = `
        <div class="modal-body" style="padding-top:16px;">
          <p class="eyebrow">${esc(isEn() ? f.dynastyEn : f.dynastyVi)} &bull; ${esc(f.years)}</p>
          <h2 class="section-title">${esc(itemTitle)}</h2>
          <p style="font-weight:600; color:var(--secondary); margin:6px 0 12px;">${esc(isEn() ? f.roleEn : f.roleVi)}</p>
          <p style="margin:0 0 14px; color:var(--text-muted);">${esc(isEn() ? f.bioEn : f.bioVi)}</p>
          <div class="card" style="padding:12px 14px; background:var(--surface-mid); font-size:13px;">
            <strong>${t("Ghi chú sử liệu:", "Historical note:")}</strong> ${esc(isEn() ? f.sourceNoteEn : f.sourceNoteVi)}
          </div>
        </div>
      `;
    } else {
      const s = H.sites.find((x) => x.id === id);
      if (!s) return;
      itemTitle = isEn() ? s.nameEn : s.nameVi;
      imgs = s.images && s.images.length ? s.images : [s.image];
      bodyContent = `
        <div class="modal-body" style="padding-top:16px;">
          <p class="eyebrow">${esc(isEn() ? s.locationEn : s.locationVi)} &bull; ${esc(isEn() ? s.periodEn : s.periodVi)}</p>
          <h2 class="section-title">${esc(itemTitle)}</h2>
          <p style="margin:12px 0; color:var(--text-muted);">${esc(isEn() ? s.descriptionEn : s.descriptionVi)}</p>
          <div class="card" style="padding:12px 14px; background:var(--tertiary-container); color:var(--on-tertiary-container); font-size:13px;">
            <strong>${t("Gợi ý tham quan:", "Observation tip:")}</strong> ${esc(isEn() ? s.observationTipEn : s.observationTipVi)}
          </div>
        </div>
      `;
    }

    state.modalGallery = imgs;
    state.modalGalleryIdx = 0;

    modalBody.innerHTML = `
      <div class="carousel-wrap hist-carousel-wrap">
        <img id="histCarouselImg" src="${esc(imgs[0])}" alt="${esc(itemTitle)}" style="cursor:zoom-in;" data-hist-img="1" />
        ${
          imgs.length > 1
            ? `<button class="carousel-nav prev" id="histModalPrev" aria-label="${t("Ảnh trước", "Previous photo")}">❮</button>
               <button class="carousel-nav next" id="histModalNext" aria-label="${t("Ảnh sau", "Next photo")}">❯</button>`
            : ""
        }
        <span class="badge branch-img-badge" style="top:auto; bottom:12px; left:12px;" id="histImgCounter">1 / ${imgs.length}</span>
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
    const setHistPhoto = (nextIdx) => {
      state.modalGalleryIdx = (nextIdx + imgs.length) % imgs.length;
      if (mainImg) {
        mainImg.removeAttribute("data-hist-fallback");
        mainImg.src = imgs[state.modalGalleryIdx];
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
      mainImg.onclick = () => {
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

  function renderContact() {
    const el = document.getElementById("tab-contact");
    if (state.leafletMap) {
      try {
        state.leafletMap.remove();
      } catch {
        /* ignore cleanup error */
      }
      state.leafletMap = null;
    }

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
        <div style="display:flex; gap:10px; flex-wrap:wrap;">
          <a href="tel:${esc(DATA.meta.hotlineTel)}" class="btn btn-primary">📞 ${esc(DATA.meta.hotlineDisplay)}</a>
          <a href="${esc(DATA.meta.zaloUrl)}" target="_blank" rel="noopener" class="btn btn-secondary">Zalo</a>
          <a href="mailto:${esc(DATA.meta.email)}" class="btn btn-outline">✉ ${esc(DATA.meta.email)}</a>
          <a href="${esc(DATA.meta.websiteUrl)}" target="_blank" rel="noopener" class="btn btn-tonal">chianhomes.com ↗</a>
        </div>
      </div>

      <!-- Branch Locations -->
      <div class="section-block">
        <div class="section-header">
          <div>
            <p class="eyebrow">${t("Hệ thống cơ sở Chian", "Our locations")}</p>
            <h2 class="section-title">${t("Bản đồ & Chỉ đường", "Maps & Directions")}</h2>
          </div>
        </div>
        <div class="grid-3">
          ${DATA.branches
            .map((raw) => {
              const b = branchObj(raw);
              return `
                <article class="card" style="padding:18px; display:flex; flex-direction:column; gap:8px;">
                  <div style="display:flex; justify-content:space-between; gap:8px; align-items:flex-start;">
                    <h3 class="branch-title" style="font-size:18px;">${esc(b.name)}</h3>
                    ${b.isComingSoon ? `<span class="badge badge-coming-soon">${t("Sắp mở", "Soon")}</span>` : ""}
                  </div>
                  <p class="branch-meta">📍 ${esc(b.address)}</p>
                  <p style="margin:0; font-size:12.5px; color:var(--text-muted);">${t("Nhận phòng 14:00 • Trả phòng 12:00", "Check-in 14:00 • Check-out 12:00")}</p>
                  <div style="margin-top:auto; padding-top:8px;">
                    <a class="btn btn-outline btn-sm" target="_blank" rel="noopener" href="${esc(b.mapsUrl || b.geoUri)}">${t("Chỉ đường trên Google Maps ↗", "Directions on Google Maps ↗")}</a>
                  </div>
                </article>`;
            })
            .join("")}
        </div>
      </div>

      <!-- Famous Attractions in Ninh Binh + Sharp Multi-Zoom Google Maps Layer -->
      <div class="section-block" id="ninh-binh-guide">
        <div class="section-header">
          <div>
            <p class="eyebrow">${t("Cẩm nang du lịch • Toàn tỉnh Ninh Bình", "Travel guide • Ninh Binh Province")}</p>
            <h2 class="section-title">${t("Các địa điểm nổi tiếng tại Ninh Bình", "Famous Attractions in Ninh Binh")}</h2>
          </div>
        </div>

        <div class="card map-card" id="mapCardEl">
          ${
            hasLeaflet
              ? `<div class="leaflet-map-viewport" id="leafletMapViewport">
                  <div class="leaflet-map-canvas" id="leafletMapCanvas"></div>
                  <div class="map-layer-toggle" role="group" aria-label="Map style">
                    <button type="button" class="map-layer-btn ${state.mapLayer === "road" ? "active" : ""}" data-map-layer="road">${t("Bản đồ", "Map")}</button>
                    <button type="button" class="map-layer-btn ${state.mapLayer === "satellite" ? "active" : ""}" data-map-layer="satellite">${t("Vệ tinh", "Satellite")}</button>
                  </div>
                  <div class="map-zoom-controls" aria-label="Map zoom controls">
                    <button type="button" class="map-zoom-btn" id="mapZoomIn" title="${t("Phóng to", "Zoom in")}">+</button>
                    <button type="button" class="map-zoom-btn" id="mapZoomOut" title="${t("Thu nhỏ", "Zoom out")}">−</button>
                    <button type="button" class="map-zoom-btn reset" id="mapZoomReset" title="${t("Toàn tỉnh Ninh Bình", "Full Ninh Binh view")}">100%</button>
                  </div>
                </div>`
              : `<div class="map-viewport-wrap" id="mapViewportWrap">
                  <div class="map-viewport" id="mapViewport" data-aspect="${bounds.aspectRatio}" style="aspect-ratio:${bounds.aspectRatio};">
                    <div class="map-stage ${state.mapZoom > 1 ? "zoomed" : ""}" id="mapStage" style="--pin-scale:${(1 / state.mapZoom).toFixed(4)}; transform: translate(${state.mapPanX}px, ${state.mapPanY}px) scale(${state.mapZoom});">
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
            <img src="${esc(selectedSpot.image)}" alt="${esc(isEn() ? selectedSpot.nameEn : selectedSpot.nameVi)}" />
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

        <!-- Category filter & 13 cards -->
        <div class="chip-row" style="margin:18px 0 14px;">
          ${["ALL", "HERITAGE", "NATURE", "SPIRITUAL", "CHECKIN"]
            .map(
              (c) =>
                `<button class="chip ${state.mapCategory === c ? "active" : ""}" data-spotcat="${c}">${esc(spotCatLabel(c))}</button>`
            )
            .join("")}
        </div>

        <div class="grid-3">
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
        </div>
      </div>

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
                  <div class="faq-body">${esc(p.answer)}</div>
                </div>`;
            })
            .join("")}
        </div>
      </div>

      ${renderPlayStoreBanner()}
    `;

    const openSpotModal = (spot) => {
      if (!spot) return;
      const modalBody = document.getElementById("detailModalContent");
      const activeOrig = DATA.maps.origins.find((o) => o.id === state.mapOrigin) || DATA.maps.origins[0];
      const dUrl = `https://www.google.com/maps/dir/?api=1&origin=${activeOrig.lat},${activeOrig.lng}&destination=${spot.lat},${spot.lng}&travelmode=driving`;
      modalBody.innerHTML = `
        <img class="spot-popup-img" src="${esc(spot.image)}" alt="${esc(isEn() ? spot.nameEn : spot.nameVi)}" />
        <div style="display:flex; gap:6px; flex-wrap:wrap; margin:12px 0 8px;">
          <span class="badge badge-secondary">${esc(spotCatLabel(spot.category))}</span>
          <span class="badge badge-olive">${esc(isEn() ? spot.ticketEn : spot.ticketVi)}</span>
        </div>
        <h3 style="margin:0 0 6px; font-family:var(--font-display); font-size:22px;">${esc(isEn() ? spot.nameEn : spot.nameVi)}</h3>
        <p style="margin:0 0 10px; font-size:13.5px; color:var(--text-muted); line-height:1.55;">${esc(isEn() ? spot.descriptionEn : spot.descriptionVi)}</p>
        <div style="font-size:12.5px; color:var(--text-muted); padding:10px 12px; background:var(--surface-mid); border-radius:var(--radius-sm); display:flex; flex-direction:column; gap:4px;">
          <div>🎟 ${esc(isEn() ? spot.ticketDetailEn : spot.ticketDetailVi)}</div>
          <div>🕒 ${esc(isEn() ? spot.openHoursEn : spot.openHoursVi)}</div>
          <div>📷 ${t("Ảnh thực tế • ", "Real photo • ")}${esc(spot.photoSource || "")}</div>
        </div>
        <div class="spot-popup-origins">
          ${DATA.maps.origins.map((o) => {
            const km = spotDistanceKm(spot, o.id);
            const min = minutesEst(km);
            return `
              <div class="spot-popup-origin ${o.id === activeOrig.id ? "active" : ""}">
                <div style="font-weight:700; font-size:11.5px; opacity:0.88;">${esc(originName(o))}</div>
                <div style="font-weight:800; font-size:14px;">${km.toFixed(1)} km</div>
                <div style="font-size:11px; color:var(--text-muted);">~${min} ${t("phút", "min")}</div>
              </div>`;
          }).join("")}
        </div>
        <div style="display:flex; gap:8px; justify-content:flex-end;">
          <button class="btn btn-outline" id="spotPopupCloseBtn">${t("Đóng", "Close")}</button>
          <a href="${esc(dUrl)}" target="_blank" rel="noopener" class="btn btn-primary">🧭 ${t(`Chỉ đường từ ${originName(activeOrig)} ↗`, `Directions from ${originName(activeOrig)} ↗`)}</a>
        </div>
      `;
      modalBody.querySelector("#spotPopupCloseBtn").onclick = closeModal;
      openModal();
    };

    // Mount razor-sharp multi-zoom Leaflet map with Google Maps Vietnamese tiles + OSM fallback
    if (hasLeaflet) {
      const mapEl = el.querySelector("#leafletMapCanvas");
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
            renderContact();
            openSpotModal(s);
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
            renderContact();
          });
        });

        const zoomInBtn = el.querySelector("#mapZoomIn");
        const zoomOutBtn = el.querySelector("#mapZoomOut");
        const zoomResetBtn = el.querySelector("#mapZoomReset");
        if (zoomInBtn) zoomInBtn.onclick = () => map.zoomIn();
        if (zoomOutBtn) zoomOutBtn.onclick = () => map.zoomOut();
        if (zoomResetBtn) {
          zoomResetBtn.onclick = () => {
            state.mapCenter = null;
            state.mapZoomLevel = null;
            map.fitBounds(provinceBounds, { padding: [14, 14] });
          };
        }

        el.querySelectorAll("[data-map-layer]").forEach((btn) => {
          btn.onclick = () => {
            saveView();
            state.mapLayer = btn.getAttribute("data-map-layer");
            renderContact();
          };
        });

        // Ensure accurate tile sizing after tab slide transition settles
        setTimeout(() => {
          if (state.leafletMap === map) map.invalidateSize();
        }, 260);
      }
    }

    el.querySelectorAll("[data-pin-spot]").forEach((btn) => {
      btn.onclick = () => {
        const id = btn.getAttribute("data-pin-spot");
        state.selectedSpotId = id;
        const sp = spots.find((s) => s.id === id);
        renderContact();
        openSpotModal(sp);
      };
    });
    el.querySelectorAll("[data-pick-spot]").forEach((btn) => {
      btn.onclick = () => {
        state.selectedSpotId = btn.getAttribute("data-pick-spot");
        renderContact();
        document.getElementById("ninh-binh-guide")?.scrollIntoView({ behavior: "smooth", block: "start" });
      };
    });
    el.querySelectorAll("[data-pin-origin], [data-select-origin]").forEach((btn) => {
      btn.onclick = () => {
        state.mapOrigin = btn.getAttribute("data-pin-origin") || btn.getAttribute("data-select-origin");
        renderContact();
      };
    });
    el.querySelectorAll("[data-spotcat]").forEach((btn) => {
      btn.onclick = () => { state.mapCategory = btn.getAttribute("data-spotcat"); renderContact(); };
    });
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
    document.getElementById("detailModal").classList.remove("open");
    document.body.style.overflow = "";
  }
  function openLightbox(list, index) {
    state.lightboxList = list;
    state.lightboxIndex = index;
    updateLightbox();
    document.getElementById("lightbox").classList.add("open");
    document.body.style.overflow = "hidden";
  }
  function updateLightbox() {
    const p = state.lightboxList[state.lightboxIndex];
    if (!p) return;
    document.getElementById("lightboxImg").src = p.image;
    document.getElementById("lightboxCaption").textContent = isEn() ? albumLabel(p.album) : p.title;
    document.getElementById("lightboxCounter").textContent = `${state.lightboxIndex + 1} / ${state.lightboxList.length}`;
  }
  function closeLightbox() {
    document.getElementById("lightbox").classList.remove("open");
    document.body.style.overflow = "";
  }

  // ---------- Boot ----------
  document.getElementById("detailModalClose").onclick = closeModal;
  document.getElementById("detailModal").onclick = (e) => {
    if (e.target.id === "detailModal") closeModal();
  };
  document.getElementById("lightboxClose").onclick = closeLightbox;
  document.getElementById("lightbox").onclick = (e) => {
    if (e.target.id === "lightbox") closeLightbox();
  };
  document.getElementById("lightboxPrev").onclick = () => {
    state.lightboxIndex = (state.lightboxIndex - 1 + state.lightboxList.length) % state.lightboxList.length;
    updateLightbox();
  };
  document.getElementById("lightboxNext").onclick = () => {
    state.lightboxIndex = (state.lightboxIndex + 1) % state.lightboxList.length;
    updateLightbox();
  };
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

  // Ambient seasonal canvas: falling peach blossoms (light) & falling/shooting stars (dark)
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

    const petalColors = ["#f6a7bc", "#fbc8d6", "#ee8aa6"];
    const petals = Array.from({ length: 24 }, (_, i) => ({
      x: Math.random(),
      y: Math.random(),
      r: 4.5 + Math.random() * 4.5,
      vy: 0.02 + Math.random() * 0.026,
      sway: 0.015 + Math.random() * 0.028,
      freq: 0.5 + Math.random() * 0.65,
      phase: Math.random() * Math.PI * 2,
      spin: (i % 2 === 0 ? 1 : -1) * (0.4 + Math.random() * 0.8),
      color: petalColors[i % petalColors.length],
      alpha: 0.4 + Math.random() * 0.35,
    }));

    const stars = Array.from({ length: 34 }, () => ({
      x: Math.random(),
      y: Math.random(),
      r: 1.0 + Math.random() * 1.9,
      vy: 0.01 + Math.random() * 0.024,
      tw: 1.2 + Math.random() * 2.2,
      phase: Math.random() * Math.PI * 2,
      alpha: 0.3 + Math.random() * 0.5,
      gold: Math.random() < 0.38,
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
          ctx.beginPath();
          ctx.moveTo(0, -r * 0.55);
          ctx.bezierCurveTo(r * 0.85, -r * 1.1, r * 0.95, r * 0.45, 0, r * 0.95);
          ctx.bezierCurveTo(-r * 0.95, r * 0.45, -r * 0.85, -r * 1.1, 0, -r * 0.55);
          ctx.fill();
          ctx.fillStyle = "rgba(255,245,248,0.55)";
          ctx.beginPath();
          ctx.arc(0, -r * 0.12, r * 0.22, 0, Math.PI * 2);
          ctx.fill();
          ctx.restore();
        }
      }
      requestAnimationFrame(frame);
    }
    requestAnimationFrame(frame);
  }

  document.querySelectorAll("[data-tab]").forEach((btn) => {
    btn.onclick = () => switchTab(btn.getAttribute("data-tab"));
  });

  document.getElementById("langToggleBtn").onclick = () => {
    state.lang = state.lang === "vi" ? "en" : "vi";
    saveJson("chian_lang", state.lang);
    applyThemeAndLang();
    renderTab(state.activeTab);
  };

  document.getElementById("themeToggleBtn").onclick = () => {
    state.theme = state.theme === "light" ? "dark" : "light";
    saveJson("chian_theme", state.theme);
    applyThemeAndLang();
  };

  const validTabs = ["home", "rooms", "gallery", "booking", "history", "contact"];
  const initialHash = location.hash.replace("#", "");
  applyThemeAndLang();
  switchTab(validTabs.includes(initialHash) ? initialHash : "home", false);
  initAmbientCanvas();
})();
