/**
 * Cloudflare Worker Proxy for KiotViet Hotel Public API (Chian Hotel)
 *
 * Security:
 * - Never hardcode KiotViet credentials in frontend JS or in this file.
 * - Configure secrets via Wrangler CLI:
 *     npx wrangler secret put KIOTVIET_PUBLIC_API_KEY
 *     npx wrangler secret put KIOTVIET_CLIENT_ID
 * - Strict CORS allowlist limited to chianhomes.com origins.
 */

const KIOTVIET_HOTEL_BASE = "https://api-integration-hotel.kiotviet.vn/public";

const ALLOWED_ORIGINS = new Set([
  "https://chianhomes.com",
  "https://www.chianhomes.com",
  "http://chianhomes.com",
  "http://www.chianhomes.com",
]);

function getAllowedOrigin(request, env) {
  const origin = request.headers.get("Origin") || "";
  if (ALLOWED_ORIGINS.has(origin)) return origin;
  if (env && env.EXTRA_ALLOWED_ORIGIN && origin === env.EXTRA_ALLOWED_ORIGIN) {
    return origin;
  }
  return "";
}

function corsHeaders(allowedOrigin) {
  const headers = {
    "Content-Type": "application/json; charset=utf-8",
    "Vary": "Origin",
    "X-Content-Type-Options": "nosniff",
  };
  if (allowedOrigin) {
    headers["Access-Control-Allow-Origin"] = allowedOrigin;
    headers["Access-Control-Allow-Methods"] = "GET, POST, OPTIONS";
    headers["Access-Control-Allow-Headers"] = "Content-Type, Accept";
    headers["Access-Control-Max-Age"] = "86400";
  }
  return headers;
}

function jsonResponse(data, status, allowedOrigin) {
  return new Response(JSON.stringify(data), {
    status,
    headers: corsHeaders(allowedOrigin),
  });
}

function isValidDateTime(str) {
  return typeof str === "string" && /^\d{4}-\d{2}-\d{2}( \d{2}:\d{2}(:\d{2})?)?$/.test(str.trim());
}

function normalizeDateTime(str, defaultTime) {
  const clean = String(str || "").trim();
  if (/^\d{4}-\d{2}-\d{2}$/.test(clean)) return `${clean} ${defaultTime}`;
  if (/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}$/.test(clean)) return `${clean}:00`;
  return clean;
}

function kiotHeaders(env) {
  const h = {
    "PublicApiKey": env.KIOTVIET_PUBLIC_API_KEY,
    "Accept": "application/json",
    "Content-Type": "application/json",
  };
  if (env.KIOTVIET_CLIENT_ID) {
    h["ClientId"] = env.KIOTVIET_CLIENT_ID;
  }
  return h;
}

export default {
  async fetch(request, env) {
    const allowedOrigin = getAllowedOrigin(request, env);

    if (request.method === "OPTIONS") {
      if (!allowedOrigin) {
        return new Response(null, { status: 403 });
      }
      return new Response(null, { status: 204, headers: corsHeaders(allowedOrigin) });
    }

    if (!env || !env.KIOTVIET_PUBLIC_API_KEY) {
      return jsonResponse(
        { ok: false, message: "Server API key is not configured yet." },
        503,
        allowedOrigin
      );
    }

    const url = new URL(request.url);
    const path = url.pathname.replace(/\/+$/, "");

    try {
      // 1. GET /api/branches -> list hotel branches from KiotViet Hotel
      if (request.method === "GET" && path === "/api/branches") {
        const upstream = await fetch(`${KIOTVIET_HOTEL_BASE}/branches`, {
          method: "GET",
          headers: kiotHeaders(env),
        });
        const body = await upstream.json().catch(() => ({}));
        if (!upstream.ok) {
          return jsonResponse(
            { ok: false, message: "Không thể tải danh sách chi nhánh từ KiotViet.", status: upstream.status },
            502,
            allowedOrigin
          );
        }
        return jsonResponse({ ok: true, data: body.data || body }, 200, allowedOrigin);
      }

      // 2. GET /api/rooms?startDate=...&endDate=...&branchId=... -> live room classes & availability
      if (request.method === "GET" && path === "/api/rooms") {
        const rawStart = url.searchParams.get("startDate") || "";
        const rawEnd = url.searchParams.get("endDate") || "";
        const branchId = url.searchParams.get("branchId") || "";

        if (!isValidDateTime(rawStart) || !isValidDateTime(rawEnd)) {
          return jsonResponse(
            { ok: false, message: "Ngày nhận phòng hoặc trả phòng không hợp lệ." },
            400,
            allowedOrigin
          );
        }

        const startDate = normalizeDateTime(rawStart, "14:00:00");
        const endDate = normalizeDateTime(rawEnd, "12:00:00");
        const qs = new URLSearchParams({
          startDate,
          endDate,
          pageSize: "50",
        });
        if (/^\d+$/.test(branchId)) {
          qs.set("branchIds", branchId);
        }

        const upstream = await fetch(`${KIOTVIET_HOTEL_BASE}/room-class?${qs.toString()}`, {
          method: "GET",
          headers: kiotHeaders(env),
        });
        const body = await upstream.json().catch(() => ({}));
        if (!upstream.ok) {
          return jsonResponse(
            { ok: false, message: "Không thể tải phòng trống từ KiotViet Hotel.", status: upstream.status },
            502,
            allowedOrigin
          );
        }
        return jsonResponse({ ok: true, data: body.data || body }, 200, allowedOrigin);
      }

      // 3. POST /api/orders -> create reservation directly in KiotViet Hotel
      if (request.method === "POST" && path === "/api/orders") {
        const contentLength = Number(request.headers.get("content-length") || "0");
        if (contentLength > 16_384) {
          return jsonResponse({ ok: false, message: "Dữ liệu gửi lên quá lớn." }, 413, allowedOrigin);
        }

        const payload = await request.json().catch(() => null);
        if (!payload || typeof payload !== "object") {
          return jsonResponse({ ok: false, message: "Dữ liệu đặt phòng không hợp lệ." }, 400, allowedOrigin);
        }

        const phone = String(payload.phone || "").replace(/[^\d+]/g, "").slice(0, 20);
        const customerName = String(payload.customerName || "").trim().slice(0, 120);
        const email = String(payload.email || "").trim().slice(0, 120);
        const note = String(payload.note || "").trim().slice(0, 500);
        const branchId = Number(payload.branchId);
        const checkInTime = normalizeDateTime(payload.checkInTime, "14:00:00");
        const checkOutTime = normalizeDateTime(payload.checkOutTime, "12:00:00");

        if (phone.length < 8 || customerName.length < 2) {
          return jsonResponse(
            { ok: false, message: "Vui lòng nhập đầy đủ họ tên và số điện thoại hợp lệ." },
            400,
            allowedOrigin
          );
        }
        if (!isValidDateTime(checkInTime) || !isValidDateTime(checkOutTime) || checkOutTime <= checkInTime) {
          return jsonResponse(
            { ok: false, message: "Thời gian trả phòng phải sau thời gian nhận phòng." },
            400,
            allowedOrigin
          );
        }
        if (!Number.isInteger(branchId) || branchId <= 0) {
          return jsonResponse(
            { ok: false, message: "Thiếu mã chi nhánh khách sạn (branchId)." },
            400,
            allowedOrigin
          );
        }

        const rawDetails = Array.isArray(payload.orderDetails) ? payload.orderDetails : [];
        const orderDetails = rawDetails
          .map((item) => ({
            roomClassId: Number(item && item.roomClassId),
            quantity: Number(item && item.quantity),
          }))
          .filter(
            (d) =>
              Number.isInteger(d.roomClassId) &&
              d.roomClassId > 0 &&
              Number.isInteger(d.quantity) &&
              d.quantity >= 1 &&
              d.quantity <= 20
          );

        if (orderDetails.length === 0) {
          return jsonResponse(
            { ok: false, message: "Vui lòng chọn ít nhất 1 hạng phòng." },
            400,
            allowedOrigin
          );
        }

        const kiotBody = {
          phone,
          customerName,
          email: email || undefined,
          checkInTime,
          checkOutTime,
          branchId,
          note: note || undefined,
          orderDetails,
        };

        const upstream = await fetch(`${KIOTVIET_HOTEL_BASE}/order`, {
          method: "POST",
          headers: kiotHeaders(env),
          body: JSON.stringify(kiotBody),
        });
        const body = await upstream.json().catch(() => ({}));
        if (!upstream.ok) {
          return jsonResponse(
            {
              ok: false,
              message: body.responseStatus?.message || body.message || "KiotViet Hotel từ chối đơn đặt phòng.",
              status: upstream.status,
            },
            upstream.status >= 400 && upstream.status < 500 ? 400 : 502,
            allowedOrigin
          );
        }

        return jsonResponse({ ok: true, data: body.data || body }, 200, allowedOrigin);
      }

      return jsonResponse({ ok: false, message: "Endpoint không tồn tại." }, 404, allowedOrigin);
    } catch {
      return jsonResponse(
        { ok: false, message: "Lỗi kết nối máy chủ KiotViet Hotel. Vui lòng thử lại." },
        502,
        allowedOrigin
      );
    }
  },
};
