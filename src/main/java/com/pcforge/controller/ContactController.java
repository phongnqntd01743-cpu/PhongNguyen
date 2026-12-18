package com.pcforge.controller;

import com.pcforge.model.ContactMessage;
import com.pcforge.model.ValidationResult;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Form liên hệ: validate và lưu tin nhắn (js/contact.js). */
public class ContactController {
    private static final Pattern EMAIL_RE = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final List<ContactMessage> messages = new ArrayList<>();

    public List<ContactMessage> getMessages() { return messages; }

    public ValidationResult validateContactForm(String name, String email, String message) {
        ValidationResult r = new ValidationResult();
        check(r, "name", "Họ tên", name, v -> v.trim().length() >= 2);
        check(r, "email", "Email", email, v -> EMAIL_RE.matcher(v.trim()).matches());
        check(r, "message", "Nội dung", message, v -> v.trim().length() >= 10);
        return r;
    }

    private static void check(ValidationResult r, String field, String label, String value,
                              java.util.function.Predicate<String> rule) {
        if (value == null || value.trim().isEmpty()) r.add(field, label + " không được để trống.");
        else if (!rule.test(value)) r.add(field, label + " không hợp lệ.");
    }

    /** Hợp lệ -> lưu tin nhắn (mới nhất lên đầu) và trả true; không hợp lệ -> trả false, không lưu. */
    public boolean submitContact(String name, String email, String message) {
        if (!validateContactForm(name, email, message).isValid()) return false;
        messages.add(0, new ContactMessage(name.trim(), email.trim(), message.trim()));
        return true;
    }
}
