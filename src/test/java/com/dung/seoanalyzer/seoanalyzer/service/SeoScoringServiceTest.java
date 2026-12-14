package com.dung.seoanalyzer.seoanalyzer.service;

import com.dung.seoanalyzer.seoanalyzer.criteria.*;
import com.dung.seoanalyzer.seoanalyzer.dto.CoreWebVitals;
import com.dung.seoanalyzer.seoanalyzer.dto.SeoReport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.dung.seoanalyzer.seoanalyzer.criteria.TestPages.page;
import static com.dung.seoanalyzer.seoanalyzer.criteria.TestPages.text;
import static com.dung.seoanalyzer.seoanalyzer.criteria.TestPages.vitals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Kiểm thử công thức điểm tổng (mục 2.3 của báo cáo). */
class SeoScoringServiceTest {

    private final SeoScoringService service = new SeoScoringService(List.of(
            new TitleCriterion(), new MetaDescriptionCriterion(), new H1Criterion(),
            new HeadingHierarchyCriterion(), new ImageAltCriterion(), new CanonicalCriterion(),
            new InternalLinkCriterion(), new CoreWebVitalsCriterion()));

    @Test
    @DisplayName("Tổng trọng số của 8 tiêu chí là 115")
    void totalWeight() {
        SeoReport report = service.score(page().build());
        assertEquals(8, report.results().size());
        assertEquals(115, report.results().stream().mapToInt(r -> r.weight()).sum());
    }

    @Test
    @DisplayName("Trang đạt mọi tiêu chí được 100 điểm")
    void perfectPage() {
        assertEquals(100, service.score(page().build()).totalScore());
    }

    @Test
    @DisplayName("Ví dụ VnExpress (Bảng 2.8): 95 / 115 -> 83 điểm")
    void vnexpressExample() {
        SeoReport report = service.score(page()
                .meta(text(192))                    // quá dài -> 0,5
                .h1(List.of(H1Criterion.IMAGE_ONLY_PREFIX + "VnExpress")) // H1 chỉ có logo -> 0,5
                .vitals(vitals(877L, 163L, 0.26))   // CLS kém -> 2/3
                .build());
        assertEquals(83, report.totalScore());
    }

    @Test
    @DisplayName("Không đo được CWV: tính trên 7 tiêu chí, 85 / 100 -> 85 điểm")
    void vnexpressWithoutVitals() {
        SeoReport report = service.score(page()
                .meta(text(192))
                .h1(List.of(H1Criterion.IMAGE_ONLY_PREFIX + "VnExpress"))
                .vitals(CoreWebVitals.unavailable("Không đo được."))
                .build());
        assertEquals(85, report.totalScore());
    }

    @Test
    @DisplayName("Trang trống (không title, meta, H1, canonical, liên kết)")
    void emptyPage() {
        SeoReport report = service.score(page()
                .title(null).meta(null).h1(List.of()).headings(0, 0)
                .canonical(null).internalLinks(0).images(0, 0)
                .vitals(CoreWebVitals.unavailable("Không đo được."))
                .build());
        // Chỉ được: heading 0,5 x 10 = 5 và alt (không có ảnh) 15 -> 20 / 100
        assertEquals(20, report.totalScore());
    }
}
