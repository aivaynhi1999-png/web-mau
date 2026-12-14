# web-mau – 6 website mẫu một trang (3 mẫu nền + 3 mẫu mùa Tết) cho SMB Việt Nam

Portfolio demo cho dịch vụ làm web một trang cho quán nhỏ chỉ có Facebook/Zalo (kế hoạch: `/workspace/company-os/chien-luoc/KE_HOACH_MXH.md`, phương án B). **Toàn bộ nội dung là minh họa/hư cấu.**

| Mẫu | Thương hiệu hư cấu | Thư mục |
|---|---|---|
| Quán cà phê | Hiên Mật Ong Coffee & Bakery | `cafe/` |
| Spa / Salon | Ngọc Lục Bình Spa & Salon | `spa/` |
| Homestay Đà Lạt | Gió Ngàn Thông Homestay | `homestay/` |
| Thuê áo dài Tết (mẫu Tết 2027) | Mai Vàng – Thuê áo dài Tết | `ao-dai-tet/` |
| Ưu đãi Tết quán cà phê (voucher QR mẫu) | Nắng Xuân Coffee | `cafe-tet/` |
| Pet spa & khách sạn thú cưng dịp Tết | Bé Cún Pet Spa & Hotel | `pet-spa/` |

Trang tổng hợp: `index.html`. HTML/CSS tĩnh, JS chỉ có ở homestay (công cụ tính tiền ~10 dòng). Không tracker, không cookie, không phông ngoài, không bản đồ nhúng (nút mở Google Maps).

## Chạy thử tại máy
```
python3 -m http.server 8099      # rồi mở http://127.0.0.1:8099/
```

## Kiểm thử (cần Chrome; `cd tools && npm i` một lần)
```
tools/run-lighthouse.sh http://127.0.0.1:8099 local   # Lighthouse mobile, 4 hạng mục, lưu JSON+HTML
node tools/check.mjs http://127.0.0.1:8099 .          # ảnh chụp 360px/1280px, tràn ngang, ảnh lỗi, lỗi console, link nội bộ
node tools/test-homestay.mjs http://127.0.0.1:8099    # hành vi công cụ tính tiền
npx html-validate@10 index.html */index.html           # cấu hình .htmlvalidate.json
```
Kết quả nằm ở `*/lighthouse/`, `lighthouse-hub/`, `*/screenshots/`, `validation/`; quy trình 9 bước và bằng chứng từng bước ở `*/PROCESS_EVIDENCE.md`.

## Triển khai
`deploy-pages.sh` tạo repo public `aivaynhi1999-png/web-mau` và bật GitHub Pages từ `main` (đã được Li duyệt đăng công khai ngày 14/12/2026 11:55 ICT). Địa chỉ: https://aivaynhi1999-png.github.io/web-mau/

## Thay cho khách thật
Đổi tên, giá, ảnh (ảnh khách cung cấp hoặc ảnh Unsplash có ghi nguồn), số điện thoại/Zalo/Messenger ở đầu mỗi `index.html`, địa chỉ và giờ mở cửa, JSON-LD, tên miền trong thẻ canonical/og.

## Ảnh
Unsplash (xem `CREDITS.md`). Đã cắt tỉ lệ, nén WebP (≤ ~124 KB/ảnh).

## Mẫu mùa Tết 2027 (thêm 14/12/2026)
Ba trang `ao-dai-tet/`, `cafe-tet/`, `pet-spa/` cùng khung với 3 mẫu nền. Mọi số liệu ghi là "mẫu"; số Zalo để dạng `09xx xxx xxx`; không có số điện thoại thật. Mã QR trong `cafe-tet/img/` là mã mẫu (chứa chuỗi chữ, không dẫn tới trang nào). Kiểm thử: `node tools/check-tet.mjs http://127.0.0.1:8099 .`
