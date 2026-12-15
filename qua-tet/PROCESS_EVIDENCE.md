# QUY TRÌNH 9 BƯỚC – mẫu "Mứt Nhà An – Hộp quà Tết 2027" (nháp, chưa công khai)
Cập nhật: 15/12/2026 ~08:20 ICT. Nhánh: draft-qua-tet (repo web-mau-smb), commit 05aec8f. KHÔNG push.

| Bước | Nội dung | Bằng chứng | Trạng thái |
|---|---|---|---|
| 1. Nhận yêu cầu | Mẫu 1 trang cho tiệm bánh mứt/đặc sản bán hộp quà Tết; Quản gia duyệt kèo 1 ngày 15/12; hạn mùa quà Tết tháng 1 đến đầu 2/2027 | /workspace/company-os/chien-luoc/keo-moi/xuong-san-pham-so.md | Xong |
| 2. PRD 1 trang | 1 trang: hero, 3 hộp quà có giá, ngày chốt đơn, cách đặt 3 bước, hình ảnh, hỏi đáp, liên hệ, khối "Dành cho chủ tiệm" có giá gói. Nghiệm thu: mobile không tràn, Lighthouse ≥90, html-validate sạch, ghi rõ mẫu minh họa | trang qua-tet/index.html | Xong (Quản gia duyệt kèo; Li duyệt ở bước công khai) |
| 3. Nhận diện | Dùng lại bộ màu Tết của cafe-tet (đỏ #b8321f, nền kem), phông hệ thống; tham khảo 3 mẫu Tết đã live: /web-mau/ao-dai-tet/, /cafe-tet/, /pet-spa/ | qua-tet/style.css | Xong |
| 4. Wireframe + chữ | Bố cục theo cafe-tet; chữ tiếng Việt, mọi dữ liệu tiệm ghi "(mẫu)" | index.html | Xong |
| 5. Code frontend | HTML/CSS tĩnh, ảnh WebP, không JS, không tracker | index.html, style.css, img/ | Xong |
| 6. Backend/form | Không cần form; nút Zalo/Messenger dẫn tới trang giải thích lien-he-mau.html (giống các mẫu khác) | browser-check.json: bấm nút Zalo → lien-he-mau.html | Xong |
| 7. Kiểm thử | html-validate sạch (3 file); stylelint sạch; JSON-LD hợp lệ; Lighthouse mobile trang mẫu 100/100/100/100, trang tổng 100/100/100/100; 360/390/1280px không tràn ngang, 0 ảnh lỗi, 0 lỗi console, 0 link hỏng | evidence/ | Xong |
| 8. Deploy | CHƯA làm: chờ Li duyệt công khai. Chuẩn bị sẵn trên nhánh draft-qua-tet, đã gắn vào trang tổng, lien-he-mau và sitemap | git branch | Chờ Li |
| 9. Bàn giao | Tin mời + bài quảng bá nháp; hướng dẫn gắn vào hub nằm trong báo cáo | TIN-MOI-MESSENGER.md, BAI-QUANG-BA-X-FB.md | Nháp |

## Kiểm tra thực tế (reality-checker) – 15/12/2026 ~08:20 ICT
Yêu cầu gốc: "hoàn thiện mẫu Mứt Nhà An tới 9/10… html-validate sạch, JSON-LD hợp lệ, Lighthouse mobile có số thật, ảnh chụp 360px và 390px… ghi rõ mẫu minh họa. Giá gói 690.000₫/990.000₫, giá chính VND, thanh toán chuyển khoản. Không nhắc Pi hay tiền mã hóa, không link sàn."
- Mở trang thật trên máy chủ cục bộ http://127.0.0.1:8198/qua-tet/ : HTTP 200. Ảnh chụp: evidence/qua-tet-mobile-360*.png, qua-tet-mobile-390*.png, qua-tet-desktop-1280.png.
- Luồng chính: bấm nút Zalo ở hero → sang lien-he-mau.html (HTTP 200), trang nói rõ nút chỉ minh họa. PASS.
- Mobile: 360px và 390px tràn ngang 0px. Vòng đầu phát hiện nút Messenger/Zalo ở hero bị thanh nút cố định che ở 360px → đã sửa (thanh nút còn 2 nút, tăng khoảng đệm đáy hero, ẩn nút Messenger lặp trong hero trên điện thoại). Đo lại: đáy nút Zalo 666px, đỉnh thanh nút 712px (360px); 693px và 776px (390px). PASS.
- Form: không có form. KHÔNG ÁP DỤNG.
- Tải: Lighthouse LCP 1,8 s (mô phỏng di động). PASS.
- Quảng cáo vs thực tế: trang ghi "Website mẫu – nội dung minh họa"; giá hộp quà là giá mẫu; giá gói 690.000₫/990.000₫ khớp bảng giá đã duyệt. Khớp.
- Link chết / nội dung mẫu sót: 0 link hỏng; dữ liệu mẫu được ghi rõ là mẫu.
- Link live công khai: CHƯA CÓ (chưa được duyệt công khai). Link Facebook Li Web trả 301 (chuyển hướng đăng nhập khi không đăng nhập), link X trả 200.
Kết luận: ĐẠT ở mức bản nháp cục bộ; chưa thể ghi "live".
