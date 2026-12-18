# PCForge - JUnit 5 kiểm thử đơn vị TẤT CẢ chức năng (không cần bật web)

Sinh viên: Nguyễn Quốc Nhật Phong - TD10743 - FPT Polytechnic

Không dùng trình duyệt/Selenium. Logic nghiệp vụ của web được viết lại bằng Java thuần (package `controller`) và kiểm thử bằng JUnit 5.

| Lớp kiểm thử | Chức năng | Test case |
|---|---|---|
| ProductControllerTest | Tìm kiếm, lọc, sắp xếp, chi tiết, liên quan | TC_01 - TC_08 |
| CartControllerTest | Giỏ hàng, phí ship | TC_09 - TC_16 |
| PCBuilderControllerTest | Xây dựng cấu hình, tương thích | TC_17 - TC_23 |
| CheckoutControllerTest | Thanh toán | TC_24 - TC_31 |
| ContactControllerTest | Liên hệ | TC_32 - TC_35 |
| AuthControllerTest | Đăng ký / đăng nhập | TC_AUTH_01 - 11 |

## Chạy trong Eclipse
1. File > Import > Maven > Existing Maven Projects > chọn thư mục này > Finish.
   (Nếu báo "Project ... already exists": ở bước Import đặt Name template là `[artifactId]-v2`, hoặc xóa project cũ khỏi Workspace.)
2. Project > Properties > Java Compiler: JDK 17 trở lên.
3. Chuột phải project > Run As > JUnit Test. Kết quả xanh ở tab JUnit.
4. Hoặc dùng dòng lệnh: `mvn test`.

Lần đầu Eclipse/Maven cần Internet để tải JUnit 5.10.2.
