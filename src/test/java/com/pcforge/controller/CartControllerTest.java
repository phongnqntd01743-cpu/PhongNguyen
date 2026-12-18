package com.pcforge.controller;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CartController - Giỏ hàng (TC_09 - TC_16)")
class CartControllerTest {
    private CartController cart;

    @BeforeEach
    void setUp() { cart = new CartController(); }

    @Test @DisplayName("TC_09: Thêm sản phẩm id 1 với số lượng 2 -> tạm tính 17.980.000 đ")
    void tc09_add() {
        assertTrue(cart.addToCart(1, 2));
        assertEquals(1, cart.getItems().size());
        assertEquals(2, cart.getTotalQuantity());
        assertEquals(17_980_000, cart.calculateSubtotal());
    }

    @Test @DisplayName("TC_10: Thêm cùng sản phẩm hai lần -> cộng dồn số lượng")
    void tc10_merge() {
        cart.addToCart(22, 1);
        cart.addToCart(22, 2);
        assertEquals(1, cart.getItems().size());
        assertEquals(3, cart.getTotalQuantity());
        assertEquals(2_370_000, cart.calculateSubtotal());
    }

    @Test @DisplayName("TC_11: Không cho thêm vượt tồn kho (biên stock = 7)")
    void tc11_stock() {
        assertTrue(cart.addToCart(5, 7));
        assertFalse(cart.addToCart(5, 1));
        assertEquals(7, cart.getTotalQuantity());
    }

    @ParameterizedTest(name = "TC_12: addToCart(id=1, qty={0}) -> false")
    @CsvSource({"0", "-1", "-100"})
    @DisplayName("TC_12: Số lượng không hợp lệ bị từ chối")
    void tc12_invalidQty(int qty) {
        assertFalse(cart.addToCart(1, qty));
        assertTrue(cart.isEmpty());
    }

    @Test @DisplayName("TC_12b: Sản phẩm không tồn tại bị từ chối")
    void tc12_unknownProduct() {
        assertFalse(cart.addToCart(999, 1));
        assertTrue(cart.isEmpty());
    }

    @Test @DisplayName("TC_13: Cập nhật số lượng, kẹp trong [1, tồn kho]")
    void tc13_update() {
        cart.addToCart(5, 2);
        cart.updateQuantity(5, 1);
        assertEquals(3, cart.getTotalQuantity());
        cart.updateQuantity(5, -10);
        assertEquals(1, cart.getTotalQuantity());
        cart.updateQuantity(5, 100);
        assertEquals(7, cart.getTotalQuantity());
    }

    @Test @DisplayName("TC_14: Xóa từng sản phẩm và xóa toàn bộ giỏ")
    void tc14_remove() {
        cart.addToCart(1, 1);
        cart.addToCart(2, 1);
        cart.removeItem(1);
        assertEquals(1, cart.getItems().size());
        cart.clearCart();
        assertTrue(cart.isEmpty());
        assertEquals(0, cart.calculateSubtotal());
    }

    @ParameterizedTest(name = "TC_15: tạm tính {0} -> ship {1}")
    @CsvSource({"0,0", "990000,30000", "999999,30000", "1000000,0", "1390000,0"})
    @DisplayName("TC_15: Phí vận chuyển - giá trị biên 1.000.000 đ")
    void tc15_shipping(long subtotal, long ship) {
        assertEquals(ship, cart.calculateShipping(subtotal));
    }

    @Test @DisplayName("TC_16: Tổng thanh toán = tạm tính + phí ship")
    void tc16_total() {
        cart.addToCart(22, 1);                       // 790.000 đ -> còn phí ship 30.000
        assertEquals(790_000, cart.calculateSubtotal());
        assertEquals(820_000, cart.calculateTotal());
        cart.addToCart(1, 1);                        // vượt 1.000.000 đ -> miễn phí ship
        assertEquals(cart.calculateSubtotal(), cart.calculateTotal());
    }
}
