# PROCESS_EVIDENCE – Gió Ngàn Thông Homestay (homestay Đà Lạt)
Quy trình: `/workspace/company-os/playbooks/quy-trinh-web-9-buoc.md`. Kiểm tra theo `reality-checker.md`. Thực hiện ngày 14/12/2026 (ICT, UTC+7). Mẫu portfolio, không có khách thật.

| Bước | Việc | Bằng chứng | Trạng thái |
|---|---|---|---|
| 1. Nhận yêu cầu | Quản gia giao việc (phương án B, `KE_HOACH_MXH.md` mục B): web 1 trang tiếng Việt cho homestay Đà Lạt, mobile-first, host miễn phí, hạn ~17/12, không đăng/gửi gì ra ngoài khi chưa có duyệt. Mục tiêu: có 3 web mẫu công khai để gửi khách. Ngân sách: 0 đồng. | Văn bản yêu cầu nằm trong lệnh giao việc (không lưu thành file riêng) | Xong |
| 2. PRD 1 trang | Trang: 1 trang + hub. Tính năng: hero, hero → 3 phòng có giá/đêm → công cụ tính tiền → tiện nghi → gallery 6 ảnh → 3 đánh giá mẫu → nhận/trả phòng + bản đồ; nút Gọi/Zalo/Messenger cố định ở đáy màn hình điện thoại; SEO (title, meta, OG, JSON-LD); không tracker/cookie. Nghiệm thu: Lighthouse mobile ≥90/≥95/≥95/≥95, HTML 0 lỗi, 0 ảnh/link nội bộ hỏng, không tràn ngang ở 360px. JS ~10 dòng cho công cụ tính tiền (kiểm thử 6/6 PASS, local và live). | Tiêu chí nghiệm thu nằm trong mục "Nghiệm thu" bên dưới | Xong; **chưa có duyệt riêng của Li/Quản gia cho PRD** (mẫu nội bộ, Quản gia giao đúng phạm vi này) |
| 3. Nhận diện | Bảng màu: nền cát #f7f3ea, xanh rừng #1f5a3d, chữ #1d2b22. Phông: phông hệ thống đậm (sans-serif). Tương phản chữ/nền kiểm bằng Lighthouse Accessibility. **Không có 2–3 trang tham khảo cụ thể** (CHƯA làm phần này, bố cục tự định hướng) | `style.css` (biến CSS đầu file) | Xong một phần; **chưa có duyệt riêng cho bước 3** |
| 4. Wireframe + nội dung | Bố cục dọc theo thứ tự mục ở bước 2; nội dung tiếng Việt viết tay, giá VND minh họa, đánh giá ghi rõ "mẫu"; tên thương hiệu hư cấu, tra web không thấy trùng đúng tên (không phải tra nhãn hiệu chính thức) | `index.html` | Xong |
| 5. Code frontend | HTML/CSS tĩnh, 10 ảnh Unsplash (1 hero, 3 phòng, 6 gallery) (WebP, srcset, lazy), ảnh Unsplash có ghi nguồn ở chân trang + `../CREDITS.md`, JSON-LD schema.org | `index.html`, `style.css`, `img/`; không dùng framework | Xong |
| 6. Backend/form | Không cần. Liên hệ qua tel:, Zalo, Messenger (số/đường dẫn minh họa 0900 000 000). | – | Không áp dụng |
| 7. Kiểm thử | Lighthouse mobile (v13.8.0, throttling mặc định mô phỏng, Moto G Power) local: P 99 / A 100 / BP 100 / SEO 100, LCP 2.0 s, TBT 10 ms, CLS 0, 285 KB. html-validate (recommended): 0 lỗi. Chrome thật 360px và 1280px: không tràn ngang, 0 ảnh hỏng, 0 lỗi console, 0 link nội bộ hỏng. Công cụ tính tiền: 6/6 PASS. | `lighthouse/mobile-local.report.{json,html}`, `screenshots/mobile-360.png`, `screenshots/desktop-1280.png`, `../validation/` | Xong |
| 8. Deploy | GitHub Pages, repo `aivaynhi1999-png/web-mau`, nhánh main. **Li duyệt đăng công khai 14/12/2026 11:55 ICT** (tin chuyển qua bot điều phối). Lighthouse mobile bản LIVE: P 100 / A 100 / BP 100 / SEO 100, LCP 1.5 s, TBT 0 ms, CLS 0, 271 KB. Chưa gắn tên miền riêng (chưa có). | Link: https://aivaynhi1999-png.github.io/web-mau/homestay/ ; `lighthouse/mobile-live.report.{json,html}`, `screenshots/mobile-360-live.png`, `../validation/browser-check-live.json` | Xong (HTTP 200, ảnh tải đủ) |
| 9. Bàn giao | Khi bán cho khách thật: đổi tên/giá/ảnh/số điện thoại theo mục "Thay cho khách thật" trong `../README.md`; gói sửa theo vòng và bảo trì chưa định giá (chờ Li/Quản gia). | `../README.md` | Phần mẫu xong; báo giá/bảo trì **CHƯA làm** |

## Nghiệm thu so với yêu cầu
- Điểm Lighthouse local (1 lần chạy mỗi URL) và live đều ≥ 98 ở cả 4 hạng mục; dao động 1–2 điểm giữa các lần chạy là bình thường (spa local chạy lần 2 ra P 98 vì TBT 130 ms, live ra 100).
- Ảnh chụp mobile 360px xem bằng mắt: không chữ bị cắt, nút bấm đủ lớn (≥44–48px). Thanh nút cố định ở đáy che một phần hero trong ảnh chụp toàn trang (hiện tượng của ảnh chụp, không phải lỗi hiển thị thực).

## Giới hạn / việc CHƯA kiểm
- Chưa thử trên điện thoại thật hoặc Safari/iOS; chỉ Chrome headless.
- Số điện thoại 0900 000 000, Zalo, Messenger, địa chỉ, giá, đánh giá đều là minh họa; link Zalo/Messenger chưa thử với tài khoản thật.
- Ảnh Unsplash không phải ảnh của một cơ sở thật; một số ảnh gallery (đồi cỏ, núi) không chắc chụp ở Đà Lạt – đã ghi chú "ảnh minh họa" trên trang.
- Chưa đo lượng truy cập thực tế (không dùng analytics, có chủ đích).

## Cập nhật 14/12/2026 ~12:15 ICT – nút Zalo/Messenger trỏ trang demo
- Mọi nút Zalo/Messenger (kể cả "Hỏi phòng trống qua Zalo", "Đặt combo qua Zalo" và nút ở trang tổng hợp) nay trỏ `lien-he-mau.html` (trang dùng chung ở gốc). Nút Gọi giữ nguyên `tel:0900000000`.
- Trang mới: https://aivaynhi1999-png.github.io/web-mau/lien-he-mau.html – có nhãn "Website mẫu – nội dung minh họa", giải thích đây là demo, link về trang tổng hợp và về 3 mẫu.
- html-validate 5 trang: 0 lỗi. Live: 5 URL trả 200; không còn link `zalo.me`/`m.me`; Chrome 360/1280px: 0 ảnh hỏng, 0 lỗi console, 0 link nội bộ hỏng. Công cụ tính tiền homestay 6/6 PASS.
- Lighthouse mobile live sau sửa (báo cáo `*/lighthouse/mobile-live-lienhe.report.*`): xem `validation/lighthouse-live-lienhe-summary.txt`. Trang `lien-he-mau.html` cố ý đặt `noindex` nên SEO của riêng nó là 60 (audit is-crawlable); trang này không phải trang bán hàng.
