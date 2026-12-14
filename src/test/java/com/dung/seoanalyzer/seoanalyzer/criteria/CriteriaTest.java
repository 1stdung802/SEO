package com.dung.seoanalyzer.seoanalyzer.criteria;

import com.dung.seoanalyzer.seoanalyzer.dto.CoreWebVitals;
import com.dung.seoanalyzer.seoanalyzer.dto.CriterionResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static com.dung.seoanalyzer.seoanalyzer.criteria.TestPages.page;
import static com.dung.seoanalyzer.seoanalyzer.criteria.TestPages.text;
import static com.dung.seoanalyzer.seoanalyzer.criteria.TestPages.vitals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Kiểm thử đơn vị cho 8 tiêu chí SEO.
 * Trọng tâm là các giá trị biên (29/30, 60/61...) vì lỗi thường nằm ở dấu < và <=.
 */
class CriteriaTest {

    private static final double EPS = 1e-9;

    private static double score(SeoCriterion c, TestPages.Builder b) {
        return c.evaluate(b.build()).score();
    }

    // ------------------------------------------------------------ TC1 Title
    @Test
    @DisplayName("TC1 Title: biên độ dài 29/30/60/61 và trường hợp thiếu")
    void title() {
        TitleCriterion c = new TitleCriterion();
        assertEquals(0.0, score(c, page().title(null)), EPS);
        assertEquals(0.0, score(c, page().title("   ")), EPS);
        assertEquals(0.5, score(c, page().title(text(29))), EPS);
        assertEquals(1.0, score(c, page().title(text(30))), EPS);
        assertEquals(1.0, score(c, page().title(text(60))), EPS);
        assertEquals(0.5, score(c, page().title(text(61))), EPS);
    }

    @Test
    @DisplayName("TC1 Title: đếm đúng tiếng Việt có dấu và biểu tượng cảm xúc")
    void titleCountsCodePoints() {
        TitleCriterion c = new TitleCriterion();
        // 30 ký tự tiếng Việt có dấu (dạng dựng sẵn NFC) phải được tính là 30, không phải hơn
        String vietnamese = "Tối ưu hóa công cụ tìm kiếm ạạ";
        assertEquals(30, vietnamese.codePointCount(0, vietnamese.length()));
        assertEquals(1.0, score(c, page().title(vietnamese)), EPS);
        // 29 chữ + 1 emoji = 30 ký tự, dù Java lưu emoji bằng 2 char
        String withEmoji = text(29) + "🚀";
        assertEquals(31, withEmoji.length());
        assertEquals(1.0, score(c, page().title(withEmoji)), EPS);
    }

    // ------------------------------------------------------------ TC2 Meta description
    @Test
    @DisplayName("TC2 Meta description: biên độ dài 69/70/160/161 và trường hợp thiếu")
    void metaDescription() {
        MetaDescriptionCriterion c = new MetaDescriptionCriterion();
        assertEquals(0.0, score(c, page().meta(null)), EPS);
        assertEquals(0.5, score(c, page().meta(text(69))), EPS);
        assertEquals(1.0, score(c, page().meta(text(70))), EPS);
        assertEquals(1.0, score(c, page().meta(text(160))), EPS);
        assertEquals(0.5, score(c, page().meta(text(161))), EPS);
    }

    // ------------------------------------------------------------ TC3 H1
    @Test
    @DisplayName("TC3 H1: không có, rỗng, chỉ chứa ảnh, một và nhiều thẻ")
    void h1() {
        H1Criterion c = new H1Criterion();
        assertEquals(0.0, score(c, page().h1(null)), EPS);
        assertEquals(0.0, score(c, page().h1(List.of())), EPS);
        assertEquals(0.0, score(c, page().h1(Arrays.asList("  ", null))), EPS);
        assertEquals(1.0, score(c, page().h1(List.of("Một"))), EPS);
        assertEquals(1.0, score(c, page().h1(List.of("Một", "Hai"))), EPS);
        // H1 chỉ chứa ảnh logo có alt (như vnexpress.net): đạt một phần
        assertEquals(0.5, score(c, page().h1(List.of(H1Criterion.IMAGE_ONLY_PREFIX + "VnExpress"))), EPS);
        // Có cả H1 ảnh và H1 chữ: đạt
        assertEquals(1.0, score(c, page().h1(List.of(H1Criterion.IMAGE_ONLY_PREFIX + "Logo", "Tiêu đề"))), EPS);
    }

    // ------------------------------------------------------------ TC4 Phân cấp heading
    @Test
    @DisplayName("TC4 Phân cấp heading: nhảy cấp, thiếu H2, hợp lệ")
    void headingHierarchy() {
        HeadingHierarchyCriterion c = new HeadingHierarchyCriterion();
        assertEquals(0.0, score(c, page().headings(0, 4)), EPS);
        assertEquals(0.5, score(c, page().headings(0, 0)), EPS);
        assertEquals(1.0, score(c, page().headings(1, 0)), EPS);
        assertEquals(1.0, score(c, page().headings(5, 8)), EPS);
    }

    // ------------------------------------------------------------ TC5 Alt của ảnh
    @Test
    @DisplayName("TC5 Alt: biên 90% và 50%, trang không có ảnh, số liệu bất thường")
    void imageAlt() {
        ImageAltCriterion c = new ImageAltCriterion();
        assertEquals(1.0, score(c, page().images(0, 0)), EPS);
        assertEquals(1.0, score(c, page().images(10, 1)), EPS);   // 90%
        assertEquals(0.5, score(c, page().images(100, 11)), EPS); // 89%
        assertEquals(0.5, score(c, page().images(10, 5)), EPS);   // 50%
        assertEquals(0.0, score(c, page().images(100, 51)), EPS); // 49%
        assertEquals(0.0, score(c, page().images(10, 99)), EPS);  // thiếu alt > tổng số ảnh: kẹp về 0%
    }

    // ------------------------------------------------------------ TC6 Canonical
    @Test
    @DisplayName("TC6 Canonical: thiếu, đường dẫn tương đối, URL tuyệt đối")
    void canonical() {
        CanonicalCriterion c = new CanonicalCriterion();
        assertEquals(0.0, score(c, page().canonical(null)), EPS);
        assertEquals(0.0, score(c, page().canonical(" ")), EPS);
        assertEquals(0.5, score(c, page().canonical("/gioi-thieu")), EPS);
        assertEquals(1.0, score(c, page().canonical("http://example.com/a")), EPS);
        assertEquals(1.0, score(c, page().canonical("https://example.com/a")), EPS);
    }

    // ------------------------------------------------------------ TC7 Liên kết nội bộ
    @Test
    @DisplayName("TC7 Liên kết nội bộ: biên 0/1")
    void internalLinks() {
        InternalLinkCriterion c = new InternalLinkCriterion();
        assertEquals(0.0, score(c, page().internalLinks(0)), EPS);
        assertEquals(1.0, score(c, page().internalLinks(1)), EPS);
    }

    // ------------------------------------------------------------ TC8 Core Web Vitals
    @Test
    @DisplayName("TC8 CWV: ngưỡng tốt/kém của LCP, INP, CLS")
    void coreWebVitalsThresholds() {
        assertEquals(1.0, CoreWebVitalsCriterion.rate(2500, 2500, 4000), EPS);
        assertEquals(0.5, CoreWebVitalsCriterion.rate(2501, 2500, 4000), EPS);
        assertEquals(0.5, CoreWebVitalsCriterion.rate(4000, 2500, 4000), EPS);
        assertEquals(0.0, CoreWebVitalsCriterion.rate(4001, 2500, 4000), EPS);
        assertEquals(1.0, CoreWebVitalsCriterion.rate(0.1, 0.1, 0.25), EPS);
        assertEquals(0.0, CoreWebVitalsCriterion.rate(0.26, 0.1, 0.25), EPS);
    }

    @Test
    @DisplayName("TC8 CWV: cả 3 tốt, 2 tốt 1 kém, thiếu INP, không đo được")
    void coreWebVitals() {
        CoreWebVitalsCriterion c = new CoreWebVitalsCriterion();
        assertEquals(1.0, score(c, page().vitals(vitals(900L, 150L, 0.05))), EPS);
        // Giống VnExpress: LCP, INP tốt; CLS 0,35 kém -> (1 + 1 + 0) / 3
        CriterionResult r = c.evaluate(page().vitals(vitals(900L, 163L, 0.35)).build());
        assertEquals(2.0 / 3, r.score(), EPS);
        assertEquals(10.0, r.earnedPoints(), EPS);
        // Dữ liệu Lighthouse không có INP: chỉ tính trung bình 2 chỉ số còn lại
        assertEquals(0.75, score(c, page().vitals(vitals(3000L, null, 0.05))), EPS);
        // Không đo được: trọng số 0, không ảnh hưởng điểm tổng
        CriterionResult na = c.evaluate(page().vitals(CoreWebVitals.unavailable("Hết hạn mức.")).build());
        assertEquals(0, na.weight());
        assertEquals(0.0, na.earnedPoints(), EPS);
    }
}
