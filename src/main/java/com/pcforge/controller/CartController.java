package com.pcforge.controller;

import com.pcforge.data.ProductRepository;
import com.pcforge.model.CartItem;
import com.pcforge.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Giỏ hàng: thêm, cập nhật số lượng, xóa, tính tạm tính / phí ship / tổng (tương ứng js/app.js, js/cart.js). */
public class CartController {
    public static final long FREE_SHIP_THRESHOLD = 1_000_000L;
    public static final long SHIPPING_FEE = 30_000L;

    private final List<Product> catalog;
    private final List<CartItem> items = new ArrayList<>();

    public CartController() { this(ProductRepository.findAll()); }
    public CartController(List<Product> catalog) { this.catalog = catalog; }

    /** Thêm sản phẩm. Trả false nếu số lượng <= 0, sản phẩm không tồn tại hoặc tổng số lượng vượt tồn kho (DEF_01 đã sửa). */
    public boolean addToCart(int productId, int quantity) {
        if (quantity <= 0) return false;
        Optional<Product> p = catalog.stream().filter(x -> x.getId() == productId).findFirst();
        if (p.isEmpty()) return false;
        Optional<CartItem> existing = find(productId);
        int newQty = (existing.isPresent() ? existing.get().getQuantity() : 0) + quantity;
        if (newQty > p.get().getStock()) return false;
        if (existing.isPresent()) existing.get().setQuantity(newQty);
        else items.add(new CartItem(p.get(), quantity));
        return true;
    }

    /** Tăng/giảm số lượng, kẹp trong khoảng [1, tồn kho]. */
    public void updateQuantity(int productId, int delta) {
        find(productId).ifPresent(i -> {
            int q = i.getQuantity() + delta;
            i.setQuantity(Math.min(i.getProduct().getStock(), Math.max(1, q)));
        });
    }

    public void removeItem(int productId) { items.removeIf(i -> i.getProduct().getId() == productId); }
    public void clearCart() { items.clear(); }
    public List<CartItem> getItems() { return items; }
    public boolean isEmpty() { return items.isEmpty(); }
    public int getTotalQuantity() { return items.stream().mapToInt(CartItem::getQuantity).sum(); }
    public long calculateSubtotal() { return items.stream().mapToLong(CartItem::getLineTotal).sum(); }

    /** Giỏ trống = 0 đ; dưới 1.000.000 đ = 30.000 đ; từ 1.000.000 đ trở lên = miễn phí. */
    public long calculateShipping(long subtotal) {
        if (subtotal <= 0) return 0;
        return subtotal >= FREE_SHIP_THRESHOLD ? 0 : SHIPPING_FEE;
    }

    public long calculateTotal() {
        long sub = calculateSubtotal();
        return sub + calculateShipping(sub);
    }

    private Optional<CartItem> find(int productId) {
        return items.stream().filter(i -> i.getProduct().getId() == productId).findFirst();
    }
}
