package com.pcforge.model;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Kết quả kiểm tra tương thích cấu hình PC: có tương thích không, thông báo, và nhóm linh kiện bị lỗi. */
public class CompatibilityResult {
    private boolean compatible = true;
    private final List<String> messages = new ArrayList<>();
    private final Set<String> issueCategories = new LinkedHashSet<>();

    public boolean isCompatible() { return compatible; }
    public List<String> getMessages() { return messages; }
    public Set<String> getIssueCategories() { return issueCategories; }

    public void addIssue(String message, String... categories) {
        compatible = false;
        messages.add(message);
        for (String c : categories) issueCategories.add(c);
    }
    public void addInfo(String message) { messages.add(message); }
}
