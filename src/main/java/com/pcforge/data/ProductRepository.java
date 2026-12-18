package com.pcforge.data;

import com.pcforge.model.Product;

import java.util.List;

/** Kho dữ liệu 24 linh kiện, sao chép nguyên vẹn từ js/data.js của web PCForge. */
public final class ProductRepository {
    private ProductRepository() { }

    public static List<Product> findAll() {
        return List.of(
            Product.builder().id(1).name("AMD Ryzen 7 7800X3D").category("CPU").brand("AMD").price(8990000L).oldPrice(10990000L).stock(18).rating(4.9).flags(true, false, false).socket("AM5").ramType("DDR5").powerConsumption(120).recommendedPSU(650).build(),
            Product.builder().id(2).name("AMD Ryzen 5 7600").category("CPU").brand("AMD").price(5290000L).oldPrice(5790000L).stock(25).rating(4.8).flags(false, false, false).socket("AM5").ramType("DDR5").powerConsumption(65).recommendedPSU(550).build(),
            Product.builder().id(3).name("Intel Core i5-13400F").category("CPU").brand("Intel").price(4190000L).oldPrice(4590000L).stock(20).rating(4.7).flags(false, true, true).socket("LGA1700").ramType("DDR4").powerConsumption(148).recommendedPSU(650).build(),
            Product.builder().id(4).name("NVIDIA RTX 4070 SUPER").category("GPU").brand("ASUS").price(16990000L).oldPrice(19990000L).stock(8).rating(4.8).flags(true, false, false).powerConsumption(220).recommendedPSU(650).gpuLength(310).build(),
            Product.builder().id(5).name("NVIDIA RTX 5070").category("GPU").brand("MSI").price(18990000L).oldPrice(19990000L).stock(7).rating(4.9).flags(false, false, false).powerConsumption(250).recommendedPSU(650).gpuLength(320).build(),
            Product.builder().id(6).name("NVIDIA RTX 4060 Ti Ventus").category("GPU").brand("MSI").price(10990000L).oldPrice(11990000L).stock(12).rating(4.7).flags(false, true, true).powerConsumption(160).recommendedPSU(550).gpuLength(305).build(),
            Product.builder().id(7).name("Corsair Vengeance DDR5 32GB").category("RAM").brand("Corsair").price(2890000L).oldPrice(3490000L).stock(40).rating(4.7).flags(true, false, false).ramType("DDR5").powerConsumption(10).build(),
            Product.builder().id(8).name("Kingston Fury Beast DDR4 16GB").category("RAM").brand("Kingston").price(990000L).oldPrice(1190000L).stock(35).rating(4.6).flags(false, false, true).ramType("DDR4").powerConsumption(8).build(),
            Product.builder().id(9).name("MSI B650M Gaming Plus").category("Mainboard").brand("MSI").price(4290000L).oldPrice(4990000L).stock(15).rating(4.6).flags(true, false, true).socket("AM5").ramType("DDR5").formFactor("mATX").powerConsumption(50).build(),
            Product.builder().id(10).name("ASUS PRIME B760M-A").category("Mainboard").brand("ASUS").price(3390000L).oldPrice(3690000L).stock(19).rating(4.6).flags(false, false, false).socket("LGA1700").ramType("DDR4").formFactor("mATX").powerConsumption(50).build(),
            Product.builder().id(11).name("Samsung 990 EVO 1TB").category("SSD").brand("Samsung").price(2190000L).oldPrice(2590000L).stock(31).rating(4.8).flags(false, false, true).storageType("NVMe").powerConsumption(8).build(),
            Product.builder().id(12).name("WD Blue SN580 2TB").category("SSD").brand("WD").price(3290000L).oldPrice(3790000L).stock(24).rating(4.7).flags(false, false, false).storageType("NVMe").powerConsumption(8).build(),
            Product.builder().id(13).name("DeepCool PK750D 750W").category("PSU").brand("DeepCool").price(1690000L).oldPrice(1890000L).stock(21).rating(4.5).flags(false, false, true).wattage(750).build(),
            Product.builder().id(14).name("Corsair RM850e 850W").category("PSU").brand("Corsair").price(2890000L).oldPrice(3190000L).stock(11).rating(4.8).flags(false, false, false).wattage(850).build(),
            Product.builder().id(15).name("DeepCool CH370").category("Case").brand("DeepCool").price(1490000L).oldPrice(1690000L).stock(17).rating(4.5).flags(false, false, true).formFactor("mATX").gpuSupport(320).build(),
            Product.builder().id(16).name("NZXT H5 Flow").category("Case").brand("NZXT").price(2190000L).oldPrice(2490000L).stock(10).rating(4.7).flags(false, false, false).formFactor("ATX").gpuSupport(365).build(),
            Product.builder().id(17).name("DeepCool AK620").category("Cooler").brand("DeepCool").price(1490000L).oldPrice(1690000L).stock(16).rating(4.6).flags(false, true, true).powerConsumption(10).build(),
            Product.builder().id(18).name("DeepCool LS520 SE 240").category("Cooler").brand("DeepCool").price(1890000L).oldPrice(2190000L).stock(13).rating(4.6).flags(false, false, false).powerConsumption(15).build(),
            Product.builder().id(19).name("Kingston NV2 1TB").category("SSD").brand("Kingston").price(1590000L).oldPrice(1790000L).stock(30).rating(4.5).flags(false, true, true).storageType("NVMe").powerConsumption(7).build(),
            Product.builder().id(20).name("AOC 25G3ZM 24.5 240Hz").category("Monitor").brand("AOC").price(3990000L).oldPrice(4590000L).stock(14).rating(4.7).flags(false, false, false).powerConsumption(35).build(),
            Product.builder().id(21).name("Keychron C3 Pro").category("Keyboard").brand("Keychron").price(1390000L).oldPrice(1590000L).stock(22).rating(4.7).flags(false, false, true).powerConsumption(5).build(),
            Product.builder().id(22).name("Logitech G304").category("Mouse").brand("Logitech").price(790000L).oldPrice(990000L).stock(32).rating(4.8).flags(false, false, true).powerConsumption(3).build(),
            Product.builder().id(23).name("HyperX Cloud III").category("Headset").brand("HyperX").price(1990000L).oldPrice(2290000L).stock(18).rating(4.7).flags(false, false, false).powerConsumption(3).build(),
            Product.builder().id(24).name("Seagate Barracuda 2TB").category("HDD").brand("Seagate").price(1590000L).oldPrice(1790000L).stock(20).rating(4.5).flags(false, false, true).storageType("HDD").powerConsumption(8).build());
    }
}
