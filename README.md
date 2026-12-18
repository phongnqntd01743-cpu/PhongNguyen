# PCForge – Selenium + JUnit 5 (đăng ký / đăng nhập) – TD10743

Kiểm thử web PCForge (thư mục webapp/, đã có register.html, login.html, account.html) bằng Selenium WebDriver + JUnit 5.
Có thêm bộ JUnit 5 thuần (AuthController) kiểm thử logic đăng ký, đăng nhập bằng Java.

## Cấu trúc
- webapp/ : website PCForge (web thật cần kiểm thử)
- src/test/java/com/pcforge/ui/ : Selenium (base, pages, tests, utils) – 11 TC, 17 lượt
  - tests/AuthUiTest.java (TC_UI_01..10), tests/EndToEndUiTest.java (TC_UI_11)
- src/main/java + src/test/java/com/pcforge/controller/AuthControllerTest.java : JUnit 5 thuần – 11 TC, 17 lượt

## Chạy trong Eclipse
1. File > Import > Maven > Existing Maven Projects > chọn thư mục này (nếu báo trùng tên: Advanced > Name template `[artifactId]-v2`).
2. Dùng JDK 17+; máy cần Google Chrome (Selenium Manager tự tải chromedriver, cần Internet lần đầu).
3. Bấm phải AuthUiTest.java (hoặc EndToEndUiTest.java, AuthControllerTest.java) > Run As > JUnit Test.
4. Mặc định Chrome THẬT sẽ tự mở, tự gõ, tự bấm cho bạn xem (mỗi thao tác dừng 0,7 giây). Muốn chậm hơn/nhanh hơn: Run > Run Configurations > Arguments > VM arguments: `-Dslow=1500` (hoặc `-Dslow=0` để chạy nhanh). Muốn chạy ẩn: `-Dheadless=true`.

Lưu ý: Eclipse phải chạy từ thư mục gốc dự án (mặc định đúng) để tìm thấy webapp/.

## Chạy bằng Maven
    mvn clean test                          (tất cả)
    mvn clean test -Dgroups=smoke           (3 TC smoke: TC_UI_01, 05, 11)
    mvn clean test -DexcludedGroups=ui      (chỉ JUnit thuần, không mở Chrome)
    mvn clean test                          (mặc định mở Chrome thật; trên GitHub Actions tự chạy ẩn)
    mvn clean test -Dheadless=true          (chạy ẩn)
    mvn clean test -Dslow=1500              (chậm hơn để xem rõ)

Báo cáo: target/surefire-reports/. Ảnh chụp khi test lỗi: target/screenshots/.
