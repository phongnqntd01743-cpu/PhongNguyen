package com.pcforge.controller;

import com.pcforge.model.Order;
import com.pcforge.model.ValidationResult;

import java.util.List;
import java.util.regex.Pattern;

/** Thanh toán: validate 6 trường và đặt hàng (js/checkout.js). */
public class CheckoutController {
    private static final Pattern EMAIL_RE = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE_RE = Pattern.compile("^0\\d{9,10}$");
    private static final List<String> PAYMENTS = List.of("COD", "BANK", "EWALLET");

    private final CartController cart;
    private final java.util.List<Order> orders = new java.util.ArrayList<>();
    private long sequence = 10_000_000L;

    public CheckoutController(CartController cart) { this.cart = cart; }

    public List<Order> getOrders() { return orders; }

    public ValidationResult validateCheckoutForm(String fullName, String email, String phone,
                                                 String city, String address, String payment) {
        ValidationResult r = new ValidationResult();
        if (fullName == null || fullName.trim().length() < 2) r.add("fullName", "Họ tên không hợp lệ.");
        if (email == null || !EMAIL_RE.matcher(email).matches()) r.add("email", "Email không hợp lệ.");
        if (phone == null || !PHONE_RE.matcher(phone).matches()) r.add("phone", "Số điện thoại không hợp lệ.");
        if (city == null || city.trim().length() < 2) r.add("city", "Tỉnh/Thành phố không hợp lệ.");
        if (address == null || address.trim().length() < 5) r.add("address", "Địa chỉ không hợp lệ.");
        if (payment == null || !PAYMENTS.contains(payment)) r.add("payment", "Phương thức thanh toán không hợp lệ.");
        return r;
    }

    /**
     * Đặt hàng. Giỏ trống -> IllegalStateException (DEF_02 đã sửa). Dữ liệu sai -> trả null và giữ nguyên giỏ.
     * Thành công -> tạo đơn mã PF + 8 chữ số và xóa sạch giỏ.
     */
    public Order placeOrder(String fullName, String email, String phone, String city, String address, String payment) {
        if (cart.isEmpty()) throw new IllegalStateException("Giỏ hàng đang trống, không thể đặt hàng.");
        if (!validateCheckoutForm(fullName, email, phone, city, address, payment).isValid()) return null;
        long subtotal = cart.calculateSubtotal();
        Order order = new Order("PF" + (++sequence), subtotal, cart.calculateShipping(subtotal));
        orders.add(order);
        cart.clearCart();
        return order;
    }
}
