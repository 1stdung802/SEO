package com.dung.seoanalyzer.seoanalyzer.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Kiểm thử chuẩn hoá URL (yêu cầu FR1). */
class UrlNormalizationTest {

    @Test
    @DisplayName("Tự thêm https:// và bỏ dấu / cuối ở trang chủ")
    void normalizes() {
        assertEquals("https://vnexpress.net", AnalysisService.normalizeUrl("vnexpress.net"));
        assertEquals("https://vnexpress.net", AnalysisService.normalizeUrl("  https://vnexpress.net/ "));
        assertEquals("http://example.com/a/", AnalysisService.normalizeUrl("http://example.com/a/"));
        assertEquals("https://example.com/?q=1", AnalysisService.normalizeUrl("https://example.com/?q=1"));
    }

    @Test
    @DisplayName("Từ chối URL rỗng, sai giao thức, thiếu tên miền, quá dài")
    void rejectsInvalid() {
        assertThrows(IllegalArgumentException.class, () -> AnalysisService.normalizeUrl(null));
        assertThrows(IllegalArgumentException.class, () -> AnalysisService.normalizeUrl("  "));
        assertThrows(IllegalArgumentException.class, () -> AnalysisService.normalizeUrl("ftp://example.com"));
        assertThrows(IllegalArgumentException.class, () -> AnalysisService.normalizeUrl("https://"));
        assertThrows(IllegalArgumentException.class, () -> AnalysisService.normalizeUrl("https://exa mple.com"));
        assertThrows(IllegalArgumentException.class,
                () -> AnalysisService.normalizeUrl("https://example.com/" + "a".repeat(800)));
    }
}
