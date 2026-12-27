# Website Chian Homes (Sẵn sàng đẩy lên GitHub Pages)

Toàn bộ website tĩnh nằm gọn trong thư mục `docs/`, dùng **đúng bảng màu, phông chữ, 236 ảnh thực tế, bản đồ Ninh Bình, dữ liệu phòng, thư viện 171 ảnh và Sử Việt Cố đô Hoa Lư** giống ứng dụng Chian Homes (không cần cài Node.js hay build bước trung gian).

## Cách đưa lên GitHub Pages (3 bước)

1. **Tạo repository mới trên GitHub** (ví dụ: `chianhomes-web`), chọn chế độ **Public**.
2. **Upload toàn bộ nội dung bên trong thư mục `docs/`** lên nhánh `main` của repository (gồm `index.html`, `styles.css`, `app.js`, `data.js`, `.nojekyll`, và thư mục `assets/`).
   - Hoặc nếu bạn đẩy **cả project Android** lên GitHub, chỉ cần giữ nguyên thư mục `docs/`.
3. Vào **Settings → Pages → Build and deployment**:
   - **Source:** `Deploy from a branch`
   - **Branch:** `main`
   - **Folder:** `/ (root)` *(nếu upload ruột `docs/` lên repo riêng)* **hoặc** `/docs` *(nếu đẩy cả project Android)*
   - Nhấn **Save**. Sau khoảng 1–2 phút, GitHub sẽ cấp đường link `https://<ten-tai-khoan>.github.io/<ten-repo>/`.

## Gắn tên miền riêng (tùy chọn)
Trong mục **Settings → Pages → Custom domain**, nhập `www.chianhomes.com` và cấu hình bản ghi `CNAME` / `A` theo hướng dẫn của GitHub.
