package com.pcforge.model;

import java.util.LinkedHashMap;
import java.util.Map;

/** Kết quả validate form: key = tên trường lỗi, value = thông báo lỗi. Rỗng nghĩa là hợp lệ. */
public class ValidationResult {
    private final Map<String, String> errors = new LinkedHashMap<>();

    public void add(String field, String message) { errors.put(field, message); }
    public boolean isValid() { return errors.isEmpty(); }
    public Map<String, String> getErrors() { return errors; }
    public String get(String field) { return errors.get(field); }
}
