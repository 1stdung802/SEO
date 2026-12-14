package com.dung.seoanalyzer.seoanalyzer.criteria;

import com.dung.seoanalyzer.seoanalyzer.dto.CoreWebVitals;
import com.dung.seoanalyzer.seoanalyzer.dto.SeoPageData;

import java.util.List;

/**
 * Dữ liệu trang giả dùng chung cho các bài kiểm thử.
 * Mặc định trang đạt cả 8 tiêu chí; mỗi bài test chỉ thay đúng trường cần kiểm tra.
 */
public final class TestPages {

    private TestPages() {
    }

    /** Chuỗi gồm đúng n ký tự (dùng để test biên độ dài). */
    public static String text(int n) {
        return "a".repeat(n);
    }

    public static CoreWebVitals vitals(Long lcpMs, Long inpMs, Double cls) {
        return new CoreWebVitals(true, CoreWebVitals.Source.FIELD_URL, lcpMs, inpMs, cls, null, null);
    }

    public static Builder page() {
        return new Builder();
    }

    public static final class Builder {
        private String title = text(45);
        private String meta = text(120);
        private String canonical = "https://example.com/";
        private List<String> h1List = List.of("Tiêu đề chính");
        private int h2 = 3, h3 = 2;
        private int totalImages = 10, missingAlt = 0;
        private int internalLinks = 20, externalLinks = 5;
        private CoreWebVitals vitals = TestPages.vitals(1200L, 100L, 0.05);

        public Builder title(String v) { title = v; return this; }
        public Builder meta(String v) { meta = v; return this; }
        public Builder canonical(String v) { canonical = v; return this; }
        public Builder h1(List<String> v) { h1List = v; return this; }
        public Builder headings(int h2Count, int h3Count) { h2 = h2Count; h3 = h3Count; return this; }
        public Builder images(int total, int missing) { totalImages = total; missingAlt = missing; return this; }
        public Builder internalLinks(int v) { internalLinks = v; return this; }
        public Builder vitals(CoreWebVitals v) { vitals = v; return this; }

        public SeoPageData build() {
            return new SeoPageData("https://example.com", title, meta, canonical, "vi",
                    h1List, h2, h3, 500, totalImages, missingAlt, internalLinks, externalLinks, vitals);
        }
    }
}
