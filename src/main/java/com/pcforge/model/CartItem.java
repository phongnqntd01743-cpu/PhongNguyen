package com.pcforge.model;

/** Một dòng trong giỏ hàng: sản phẩm + số lượng. */
public class CartItem {
    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) { this.product = product; this.quantity = quantity; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public long getLineTotal() { return product.getPrice() * quantity; }
}
