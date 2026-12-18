package com.pcforge.controller;

import com.pcforge.model.ValidationResult;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ContactController - Liên hệ (TC_32 - TC_35)")
class ContactControllerTest {
    private ContactController cc;

    @BeforeEach
    void setUp() { cc = new ContactController(); }

    @Test @DisplayName("TC_32: Gửi liên hệ hợp lệ -> lưu 1 tin nhắn")
    void tc32_valid() {
        assertTrue(cc.submitContact("Nguyễn Quốc Nhật Phong", "phong@fpt.edu.vn", "Tôi cần tư vấn cấu hình PC chơi game."));
        assertEquals(1, cc.getMessages().size());
        assertEquals("phong@fpt.edu.vn", cc.getMessages().get(0).email());
    }

    @Test @DisplayName("TC_33: Để trống cả 3 trường -> 3 lỗi 'không được để trống'")
    void tc33_empty() {
        ValidationResult r = cc.validateContactForm("   ", "", "");
        assertEquals(3, r.getErrors().size());
        assertEquals("Họ tên không được để trống.", r.get("name"));
        assertEquals("Email không được để trống.", r.get("email"));
        assertEquals("Nội dung không được để trống.", r.get("message"));
        assertFalse(cc.submitContact("   ", "", ""));
        assertTrue(cc.getMessages().isEmpty());
    }

    @ParameterizedTest(name = "TC_34: nội dung {0} ký tự -> hợp lệ = {1}")
    @CsvSource({"9,false", "10,true"})
    @DisplayName("TC_34: Nội dung - biên 10 ký tự")
    void tc34_message(int len, boolean ok) {
        ValidationResult r = cc.validateContactForm("Phong", "phong@fpt.edu.vn", "x".repeat(len));
        assertEquals(ok, r.isValid());
        if (!ok) assertEquals("Nội dung không hợp lệ.", r.get("message"));
    }

    @Test @DisplayName("TC_35: Email 'phong@@fpt' không hợp lệ")
    void tc35_email() {
        assertFalse(cc.submitContact("Phong", "phong@@fpt", "Nội dung đủ mười ký tự."));
        assertEquals("Email không hợp lệ.", cc.validateContactForm("Phong", "phong@@fpt", "Nội dung đủ dài.").get("email"));
    }
}
