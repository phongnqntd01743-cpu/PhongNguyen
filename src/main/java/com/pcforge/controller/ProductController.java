package com.pcforge.controller;

import com.pcforge.data.ProductRepository;
import com.pcforge.model.Product;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Tìm kiếm, lọc, sắp xếp sản phẩm và xem chi tiết (tương ứng js/products.js, js/product-detail.js). */
public class ProductController {
    public static final String ALL = "all";
    private final List<Product> products;

    public ProductController() { this(ProductRepository.findAll()); }
    public ProductController(List<Product> products) { this.products = products; }

    public List<Product> getAllProducts() { return products; }

    /**
     * @param keyword    tìm trong "tên + hãng + nhóm", không phân biệt hoa thường; rỗng = bỏ qua
     * @param category   tên nhóm hoặc "all"
     * @param brand      tên hãng hoặc "all"
     * @param priceRange "min-max" (VNĐ, gồm cả hai đầu) hoặc "all"
     * @param tagFilter  "new" | "hot" | "sale" | "all"
     * @param sortBy     "priceAsc" | "priceDesc" | "rating" | "new" | "default"
     */
    public List<Product> filterProducts(String keyword, String category, String brand,
                                        String priceRange, String tagFilter, String sortBy) {
        List<Product> list = new ArrayList<>(products);
        String text = keyword == null ? "" : keyword.trim().toLowerCase();
        if (!text.isEmpty()) {
            list.removeIf(p -> !(p.getName() + " " + p.getBrand() + " " + p.getCategory()).toLowerCase().contains(text));
        }
        if (isSet(category)) list.removeIf(p -> !p.getCategory().equals(category));
        if (isSet(brand)) list.removeIf(p -> !p.getBrand().equals(brand));
        if (isSet(priceRange)) {
            String[] r = priceRange.split("-");
            long min = Long.parseLong(r[0]), max = Long.parseLong(r[1]);
            list.removeIf(p -> p.getPrice() < min || p.getPrice() > max);
        }
        if ("new".equals(tagFilter)) list.removeIf(p -> !p.isNew());
        if ("hot".equals(tagFilter)) list.removeIf(p -> !p.isHot());
        if ("sale".equals(tagFilter)) list.removeIf(p -> !p.isSale());
        if (sortBy != null) {
            switch (sortBy) {
                case "priceAsc" -> list.sort(Comparator.comparingLong(Product::getPrice));
                case "priceDesc" -> list.sort(Comparator.comparingLong(Product::getPrice).reversed());
                case "rating" -> list.sort(Comparator.comparingDouble(Product::getRating).reversed());
                case "new" -> list.sort(Comparator.comparing((Product p) -> !p.isNew()));
                default -> { }
            }
        }
        return list;
    }

    public Optional<Product> getProductDetail(int id) {
        return products.stream().filter(p -> p.getId() == id).findFirst();
    }

    /** Tối đa 4 sản phẩm cùng nhóm, không gồm chính nó. */
    public List<Product> getRelatedProducts(int id) {
        Optional<Product> cur = getProductDetail(id);
        if (cur.isEmpty()) return List.of();
        return products.stream()
                .filter(p -> p.getCategory().equals(cur.get().getCategory()) && p.getId() != id)
                .limit(4).toList();
    }

    private static boolean isSet(String v) { return v != null && !v.isBlank() && !ALL.equals(v); }
}
