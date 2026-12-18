package com.pcforge.model;

/** Linh kiện / sản phẩm của PCForge (tương ứng phần tử trong js/data.js). Giá trị 0 hoặc null = không có thông số đó. */
public class Product {
    private int id;
    private String name, category, brand, socket, ramType, formFactor, storageType;
    private long price, oldPrice;
    private int stock, wattage, powerConsumption, recommendedPSU, gpuLength, gpuSupport;
    private double rating;
    private boolean isNew, isHot, isSale;

    private Product() { }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getBrand() { return brand; }
    public String getSocket() { return socket; }
    public String getRamType() { return ramType; }
    public String getFormFactor() { return formFactor; }
    public String getStorageType() { return storageType; }
    public long getPrice() { return price; }
    public long getOldPrice() { return oldPrice; }
    public int getStock() { return stock; }
    public int getWattage() { return wattage; }
    public int getPowerConsumption() { return powerConsumption; }
    public int getRecommendedPSU() { return recommendedPSU; }
    public int getGpuLength() { return gpuLength; }
    public int getGpuSupport() { return gpuSupport; }
    public double getRating() { return rating; }
    public boolean isNew() { return isNew; }
    public boolean isHot() { return isHot; }
    public boolean isSale() { return isSale; }

    public static Builder builder() { return new Builder(); }

    /** Builder để tạo linh kiện (cả linh kiện giả lập dùng riêng cho test biên). */
    public static class Builder {
        private final Product p = new Product();
        public Builder id(int v) { p.id = v; return this; }
        public Builder name(String v) { p.name = v; return this; }
        public Builder category(String v) { p.category = v; return this; }
        public Builder brand(String v) { p.brand = v; return this; }
        public Builder price(long v) { p.price = v; return this; }
        public Builder oldPrice(long v) { p.oldPrice = v; return this; }
        public Builder stock(int v) { p.stock = v; return this; }
        public Builder rating(double v) { p.rating = v; return this; }
        public Builder flags(boolean isNew, boolean isHot, boolean isSale) { p.isNew = isNew; p.isHot = isHot; p.isSale = isSale; return this; }
        public Builder socket(String v) { p.socket = v; return this; }
        public Builder ramType(String v) { p.ramType = v; return this; }
        public Builder formFactor(String v) { p.formFactor = v; return this; }
        public Builder storageType(String v) { p.storageType = v; return this; }
        public Builder wattage(int v) { p.wattage = v; return this; }
        public Builder powerConsumption(int v) { p.powerConsumption = v; return this; }
        public Builder recommendedPSU(int v) { p.recommendedPSU = v; return this; }
        public Builder gpuLength(int v) { p.gpuLength = v; return this; }
        public Builder gpuSupport(int v) { p.gpuSupport = v; return this; }
        public Product build() { return p; }
    }
}
