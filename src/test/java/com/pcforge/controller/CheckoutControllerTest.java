package com.pcforge.controller;

import com.pcforge.model.Order;
import com.pcforge.model.ValidationResult;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CheckoutController - Thanh toán (TC_24 - TC_31)")
class CheckoutControllerTest {
    private static final String NAME = "Nguyễn Quốc Nhật Phong", EMAIL = "phong@gmail.com", PHONE = "0905123456",
            CITY = "Đà Nẵng", ADDR = "137 Nguyễn Thị Thập", PAY = "COD";

    private CartController cart;
    private CheckoutController co;

    @BeforeEach
    void setUp() { cart = new CartController(); co = new CheckoutController(cart); }

    private ValidationResult v(String n, String e, String p, String c, String a, String pay) {
        return co.validateCheckoutForm(n, e, p, c, a, pay);
    }

    @Test @DisplayName("TC_24: Đặt hàng thành công -> mã PF + 8 số, ship 0, giỏ được xóa")
    void tc24_success() {
        cart.addToCart(1, 1);
        Order o = co.placeOrder(NAME, EMAIL, PHONE, CITY, ADDR, PAY);
        assertNotNull(o);
        assertTrue(o.getOrderId().matches("PF\\d{8}"));
        assertEquals(0, o.getShipping());
        assertEquals(8_990_000, o.getTotal());
        assertTrue(cart.isEmpty());
    }

    @Test @DisplayName("TC_25: Giỏ trống -> IllegalStateException")
    void tc25_emptyCart() {
        assertThrows(IllegalStateException.class, () -> co.placeOrder(NAME, EMAIL, PHONE, CITY, ADDR, PAY));
    }

    @ParameterizedTest(name = "TC_26: họ tên \"{0}\" -> hợp lệ = {1}")
    @CsvSource({"A,false", "An,true"})
    @DisplayName("TC_26: Họ tên - biên 2 ký tự")
    void tc26_name(String name, boolean ok) {
        assertEquals(ok, v(name, EMAIL, PHONE, CITY, ADDR, PAY).isValid());
    }

    @ParameterizedTest(name = "TC_27: email \"{0}\" không hợp lệ")
    @ValueSource(strings = {"phonggmail.com", "phong @gmail.com"})
    @DisplayName("TC_27: Email sai định dạng")
    void tc27_email(String email) {
        ValidationResult r = v(NAME, email, PHONE, CITY, ADDR, PAY);
        assertFalse(r.isValid());
        assertEquals("Email không hợp lệ.", r.get("email"));
    }

    @ParameterizedTest(name = "TC_28: SĐT {0} -> hợp lệ = {1}")
    @CsvSource({"091234567,false", "0912345678,true", "09123456789,true", "091234567890,false", "1912345678,false"})
    @DisplayName("TC_28: Số điện thoại - biên 10/11 chữ số, bắt đầu bằng 0")
    void tc28_phone(String phone, boolean ok) {
        assertEquals(ok, v(NAME, EMAIL, phone, CITY, ADDR, PAY).isValid());
    }

    @ParameterizedTest(name = "TC_29: địa chỉ {0} ký tự -> hợp lệ = {1}")
    @CsvSource({"4,false", "5,true"})
    @DisplayName("TC_29: Địa chỉ - biên 5 ký tự")
    void tc29_address(int len, boolean ok) {
        assertEquals(ok, v(NAME, EMAIL, PHONE, CITY, "a".repeat(len), PAY).isValid());
    }

    @ParameterizedTest(name = "TC_30: thanh toán \"{0}\" -> hợp lệ = {1}")
    @CsvSource(value = {"'',false", "CRYPTO,false", "COD,true", "BANK,true", "EWALLET,true"})
    @DisplayName("TC_30: Phương thức thanh toán")
    void tc30_payment(String pay, boolean ok) {
        assertEquals(ok, v(NAME, EMAIL, PHONE, CITY, ADDR, pay).isValid());
    }

    @Test @DisplayName("TC_31: Form rỗng -> 6 lỗi, không tạo đơn, giữ nguyên giỏ")
    void tc31_allEmpty() {
        assertEquals(6, v("", "", "", "", "", "").getErrors().size());
        cart.addToCart(1, 1);
        assertNull(co.placeOrder("", "", "", "", "", ""));
        assertEquals(1, cart.getItems().size());
        assertTrue(co.getOrders().isEmpty());
    }
}
