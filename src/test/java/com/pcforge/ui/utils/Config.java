package com.pcforge.ui.utils;

import java.nio.file.Paths;

/**
 * Đọc cấu hình chạy test:
 *  -Dheadless=true|false  : mặc định MỞ Chrome thật trên máy bạn (thấy test tự gõ, tự bấm); trên CI (biến môi trường CI) tự chạy ẩn
 *  -Dslow=<ms>            : thời gian dừng sau mỗi thao tác để mắt người theo kịp (mặc định 700 ms khi mở Chrome, 0 khi chạy ẩn)
 *  -DbaseUrl=http://...   : trỏ sang web khác
 */
public final class Config {
    private Config() {}

    public static boolean headless() {
        String v = System.getProperty("headless");
        if (v != null && !v.isBlank()) {
            return Boolean.parseBoolean(v);
        }
        return System.getenv("CI") != null; // GitHub Actions đặt CI=true -> chạy ẩn; máy cá nhân -> mở trình duyệt
    }

    /** Số mili-giây dừng sau mỗi thao tác (chỉ để xem bằng mắt khi demo/bảo vệ; chạy ẩn thì bằng 0). */
    public static long slowMillis() {
        String v = System.getProperty("slow");
        if (v != null && !v.isBlank()) {
            return Long.parseLong(v.trim());
        }
        return headless() ? 0 : 700;
    }

    /** Dừng một nhịp ngắn để người xem kịp nhìn thấy thao tác vừa xảy ra. */
    public static void pause() {
        long ms = slowMillis();
        if (ms > 0) {
            try {
                Thread.sleep(ms);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Thời gian chờ tối đa (giây) cho mỗi thao tác chờ tường minh; đổi bằng -Dwait.timeout=10 khi chạy trên máy chậm. */
    public static int waitSeconds() {
        return Integer.parseInt(System.getProperty("wait.timeout", "5"));
    }

    /**
     * Địa chỉ gốc của web (luôn kết thúc bằng "/"). Nếu không truyền -DbaseUrl thì tự bật web server nhẹ phục vụ
     * thư mục webapp/ tại http://localhost:<cổng tự chọn>/.
     */
    public static String baseUrl() {
        String custom = System.getProperty("baseUrl");
        if (custom != null && !custom.isBlank()) {
            return custom.endsWith("/") ? custom : custom + "/";
        }
        return StaticServer.start(Paths.get("webapp"));
    }
}
