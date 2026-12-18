package com.pcforge.controller;

import com.pcforge.model.Product;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ProductController - Tìm kiếm / lọc / sắp xếp / chi tiết (TC_01 - TC_08)")
class ProductControllerTest {
    private ProductController pc;

    @BeforeEach
    void setUp() { pc = new ProductController(); }

    private static List<Integer> ids(List<Product> l) { return l.stream().map(Product::getId).toList(); }

    @Test @DisplayName("TC_01: Tìm kiếm từ khóa 'rtx' không phân biệt hoa thường")
    void tc01_search() {
        assertEquals(List.of(4, 5, 6), ids(pc.filterProducts("rtx", "all", "all", "all", "all", "default")));
        assertEquals(List.of(4, 5, 6), ids(pc.filterProducts("RTX", "all", "all", "all", "all", "default")));
    }

    @Test @DisplayName("TC_02: Từ khóa không tồn tại trả về danh sách rỗng")
    void tc02_noResult() {
        assertTrue(pc.filterProducts("khongtontai123", "all", "all", "all", "all", "default").isEmpty());
    }

    @Test @DisplayName("TC_03: Lọc kết hợp nhóm Cooler + hãng DeepCool")
    void tc03_categoryBrand() {
        assertEquals(List.of(17, 18), ids(pc.filterProducts("", "Cooler", "DeepCool", "all", "all", "default")));
    }

    @Test @DisplayName("TC_04: Khoảng giá 0 - 3.000.000 (biên trên gồm cả giá bằng 3.000.000)")
    void tc04_priceLow() {
        List<Product> r = pc.filterProducts("", "all", "all", "0-3000000", "all", "default");
        assertEquals(14, r.size());
        assertTrue(r.stream().allMatch(p -> p.getPrice() <= 3_000_000));
    }

    @Test @DisplayName("TC_05: Khoảng giá từ 15.000.000 trở lên")
    void tc05_priceHigh() {
        assertEquals(List.of(4, 5), ids(pc.filterProducts("", "all", "all", "15000000-999999999", "all", "default")));
    }

    @Test @DisplayName("TC_06: Lọc khuyến mãi + sắp xếp giá tăng dần")
    void tc06_saleSort() {
        List<Product> r = pc.filterProducts("", "all", "all", "all", "sale", "priceAsc");
        assertEquals(12, r.size());
        assertTrue(r.stream().allMatch(Product::isSale));
        assertEquals(790_000, r.get(0).getPrice());
        for (int i = 1; i < r.size(); i++) assertTrue(r.get(i - 1).getPrice() <= r.get(i).getPrice());
    }

    @Test @DisplayName("TC_07: Sản phẩm liên quan - cùng nhóm, không gồm chính nó")
    void tc07_related() {
        assertEquals(List.of(2, 3), ids(pc.getRelatedProducts(1)));
        assertTrue(pc.getRelatedProducts(1).size() <= 4);
    }

    @ParameterizedTest(name = "TC_08: id={0} không tồn tại -> rỗng")
    @ValueSource(ints = {0, -1, 999})
    @DisplayName("TC_08: Chi tiết sản phẩm với id không hợp lệ")
    void tc08_invalidId(int id) {
        assertEquals(Optional.empty(), pc.getProductDetail(id));
    }

    @Test @DisplayName("TC_08b: Chi tiết sản phẩm với id hợp lệ")
    void tc08_validId() {
        assertTrue(pc.getProductDetail(1).isPresent());
        assertEquals(1, pc.getProductDetail(1).get().getId());
    }
}
