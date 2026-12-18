package com.pcforge.model;

/** Đơn hàng sau khi đặt thành công. Mã đơn có dạng PF + 8 chữ số. */
public class Order {
    private final String orderId;
    private final long subtotal, shipping, total;

    public Order(String orderId, long subtotal, long shipping) {
        this.orderId = orderId; this.subtotal = subtotal; this.shipping = shipping; this.total = subtotal + shipping;
    }
    public String getOrderId() { return orderId; }
    public long getSubtotal() { return subtotal; }
    public long getShipping() { return shipping; }
    public long getTotal() { return total; }
}
