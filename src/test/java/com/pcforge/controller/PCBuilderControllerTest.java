package com.pcforge.controller;

import com.pcforge.model.CompatibilityResult;
import com.pcforge.model.Product;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PCBuilderController - Xây dựng cấu hình PC (TC_17 - TC_23)")
class PCBuilderControllerTest {
    private PCBuilderController b;

    @BeforeEach
    void setUp() { b = new PCBuilderController(); }

    private void select(int... ids) { for (int id : ids) assertTrue(b.selectComponent(id), "id " + id); }

    @Test @DisplayName("TC_17: Cấu hình đầy đủ hợp lệ -> tương thích, 431W, 42.010.000 đ")
    void tc17_fullBuild() {
        select(1, 18, 9, 7, 4, 11, 24, 13, 15);
        CompatibilityResult r = b.checkCompatibility();
        assertTrue(r.isCompatible(), r.getMessages().toString());
        assertEquals(431, b.calculateEstimatedPower());
        assertEquals(42_010_000, b.calculateBuildTotal());
    }

    @Test @DisplayName("TC_18: CPU và Mainboard khác socket -> xung đột")
    void tc18_socket() {
        select(1, 10);
        CompatibilityResult r = b.checkCompatibility();
        assertFalse(r.isCompatible());
        assertTrue(r.getIssueCategories().contains("CPU"));
        assertTrue(r.getIssueCategories().contains("Mainboard"));
    }

    @Test @DisplayName("TC_19: Mainboard DDR5 + RAM DDR4 -> xung đột")
    void tc19_ram() {
        select(9, 8);
        CompatibilityResult r = b.checkCompatibility();
        assertFalse(r.isCompatible());
        assertTrue(r.getIssueCategories().contains("RAM"));
    }

    @Test @DisplayName("TC_20: GPU 320mm vừa Case 320mm, GPU 321mm thì không (biên)")
    void tc20_gpuLength() {
        select(15, 5);
        assertTrue(b.checkCompatibility().isCompatible());

        b = new PCBuilderController();
        select(15);
        Product longGpu = new com.pcforge.model.Product.Builder().id(901).name("GPU 321mm").category("GPU")
                .brand("Test").price(1).stock(1).gpuLength(321).powerConsumption(100).build();
        assertTrue(b.selectComponent(longGpu));
        CompatibilityResult r = b.checkCompatibility();
        assertFalse(r.isCompatible());
        assertTrue(r.getIssueCategories().contains("GPU"));
    }

    @Test @DisplayName("TC_21: PSU 500W không đủ cho cấu hình cần 528W")
    void tc21_psu() {
        select(3, 10, 5);
        Product psu500 = new com.pcforge.model.Product.Builder().id(902).name("PSU 500W").category("PSU")
                .brand("Test").price(1).stock(1).wattage(500).build();
        assertTrue(b.selectComponent(psu500));
        assertEquals(528, b.calculateEstimatedPower() + 80);
        CompatibilityResult r = b.checkCompatibility();
        assertFalse(r.isCompatible());
        assertTrue(r.getIssueCategories().contains("PSU"));
    }

    @Test @DisplayName("TC_22: Lưu / tải cấu hình và chọn lại để bỏ chọn")
    void tc22_saveLoad() {
        assertFalse(b.saveBuild(), "Cấu hình rỗng không được lưu");
        assertFalse(b.loadBuild(), "Chưa lưu thì không tải được");
        select(1, 9);
        assertTrue(b.saveBuild());
        b.selectComponent(1);                       // chọn lại -> bỏ chọn
        assertEquals(1, b.getBuild().size());
        assertTrue(b.loadBuild());
        assertEquals(2, b.getBuild().size());
    }

    @Test @DisplayName("TC_23: Đưa cấu hình vào giỏ hàng")
    void tc23_toCart() {
        CartController cart = new CartController();
        assertEquals(0, b.addBuildToCart(cart));
        select(1, 9, 7);
        assertEquals(3, b.addBuildToCart(cart));
        assertEquals(3, cart.getItems().size());
        assertEquals(16_170_000, cart.calculateSubtotal());
    }
}
