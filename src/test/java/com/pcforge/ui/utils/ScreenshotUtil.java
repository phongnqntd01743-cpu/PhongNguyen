package com.pcforge.ui.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public final class ScreenshotUtil {
    private ScreenshotUtil() {}

    /** Chụp ảnh màn hình và lưu vào target/screenshots/<tên>.png, trả về đường dẫn file. */
    public static Path capture(WebDriver driver, String name) {
        try {
            Path src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath();
            Path dir = Paths.get("target", "screenshots");
            Files.createDirectories(dir);
            Path dest = dir.resolve(name.replaceAll("[^A-Za-z0-9_.-]", "_") + ".png");
            Files.copy(src, dest, StandardCopyOption.REPLACE_EXISTING);
            return dest;
        } catch (IOException | RuntimeException e) {
            System.err.println("Không chụp được ảnh màn hình: " + e.getMessage());
            return null;
        }
    }
}
