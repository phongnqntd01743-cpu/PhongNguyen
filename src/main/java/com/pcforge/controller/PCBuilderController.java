package com.pcforge.controller;

import com.pcforge.data.ProductRepository;
import com.pcforge.model.CompatibilityResult;
import com.pcforge.model.Product;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Xây dựng cấu hình PC: chọn linh kiện, kiểm tra tương thích, tính công suất/giá, lưu/tải, đẩy sang giỏ (js/builder.js). */
public class PCBuilderController {
    private static final List<String> BUILDER_CATEGORIES =
            List.of("CPU", "Cooler", "Mainboard", "RAM", "GPU", "SSD", "HDD", "PSU", "Case");

    private final List<Product> catalog;
    private final Map<String, Product> build = new LinkedHashMap<>();
    private Map<String, Product> saved = new LinkedHashMap<>();

    public PCBuilderController() { this(ProductRepository.findAll()); }
    public PCBuilderController(List<Product> catalog) { this.catalog = catalog; }

    public Map<String, Product> getBuild() { return build; }
    public boolean isEmpty() { return build.isEmpty(); }

    /** Chọn linh kiện theo id: chọn lại đúng linh kiện đang chọn thì bỏ chọn (toggle). Trả false nếu id không tồn tại hoặc không thuộc nhóm của builder. */
    public boolean selectComponent(int productId) {
        Optional<Product> p = catalog.stream().filter(x -> x.getId() == productId).findFirst();
        return p.isPresent() && selectComponent(p.get());
    }

    /** Chọn một linh kiện (dùng cả cho linh kiện giả lập khi kiểm thử biên). */
    public boolean selectComponent(Product p) {
        if (p == null || !BUILDER_CATEGORIES.contains(p.getCategory())) return false;
        Product cur = build.get(p.getCategory());
        if (cur != null && cur.getId() == p.getId()) build.remove(p.getCategory());
        else build.put(p.getCategory(), p);
        return true;
    }

    public void removeComponent(String category) { build.remove(category); }

    public int calculateEstimatedPower() {
        return build.values().stream().mapToInt(Product::getPowerConsumption).sum();
    }

    public long calculateBuildTotal() { return build.values().stream().mapToLong(Product::getPrice).sum(); }

    public CompatibilityResult checkCompatibility() {
        CompatibilityResult r = new CompatibilityResult();
        Product cpu = build.get("CPU"), mb = build.get("Mainboard"), ram = build.get("RAM"), gpu = build.get("GPU"),
                psu = build.get("PSU"), cooler = build.get("Cooler"), casing = build.get("Case");

        if (cpu != null && mb != null) {
            if (!cpu.getSocket().equals(mb.getSocket()))
                r.addIssue("CPU (" + cpu.getSocket() + ") không tương thích Mainboard (" + mb.getSocket() + ").", "CPU", "Mainboard");
            else r.addInfo("✓ CPU và Mainboard cùng socket " + cpu.getSocket() + ".");
        }
        if (ram != null && mb != null) {
            if (!ram.getRamType().equals(mb.getRamType()))
                r.addIssue("RAM (" + ram.getRamType() + ") không phù hợp với Mainboard (" + mb.getRamType() + ").", "RAM", "Mainboard");
            else r.addInfo("✓ RAM và Mainboard cùng chuẩn " + ram.getRamType() + ".");
        }
        if (mb != null && casing != null && "ATX".equals(mb.getFormFactor()) && "mATX".equals(casing.getFormFactor())) {
            r.addIssue("Mainboard ATX không lắp vừa Case mATX.", "Mainboard", "Case");
        }
        if (gpu != null && casing != null && gpu.getGpuLength() > 0 && casing.getGpuSupport() > 0
                && gpu.getGpuLength() > casing.getGpuSupport()) {
            r.addIssue("⚠ GPU dài (" + gpu.getGpuLength() + "mm) vượt quá giới hạn Case (" + casing.getGpuSupport() + "mm).", "GPU", "Case");
        } else if (gpu != null && casing != null) {
            r.addInfo("✓ Kích thước GPU (" + gpu.getGpuLength() + "mm) vừa vặn với Case (hỗ trợ ≤" + casing.getGpuSupport() + "mm).");
        }
        if (psu != null) {
            int need = calculateEstimatedPower() + 80;
            if (psu.getWattage() < need)
                r.addIssue("⚠ Nguồn " + psu.getWattage() + "W thấp hơn mức khuyến nghị (" + need + "W).", "PSU");
            else r.addInfo("✓ Nguồn " + psu.getWattage() + "W đáp ứng tốt công suất hệ thống (" + calculateEstimatedPower() + "W).");
        }
        if (cooler != null) r.addInfo("✓ Tản nhiệt CPU (" + cooler.getName() + ") đã được chọn.");
        if (r.getMessages().isEmpty()) r.addInfo("Hãy chọn thêm linh kiện để kiểm tra tương thích.");
        return r;
    }

    /** Lưu cấu hình hiện tại. Trả false nếu chưa chọn linh kiện nào (DEF_03 đã sửa). */
    public boolean saveBuild() {
        if (build.isEmpty()) return false;
        saved = new LinkedHashMap<>(build);
        return true;
    }

    /** Tải lại cấu hình đã lưu. Trả false nếu chưa lưu cấu hình nào. */
    public boolean loadBuild() {
        if (saved.isEmpty()) return false;
        build.clear();
        build.putAll(saved);
        return true;
    }

    /** Thêm từng linh kiện của cấu hình vào giỏ, trả về số linh kiện thêm được. */
    public int addBuildToCart(CartController cart) {
        int added = 0;
        for (Product p : build.values()) {
            if (cart.addToCart(p.getId(), 1)) added++;
        }
        return added;
    }
}
