package com.dung.seoanalyzer.seoanalyzer.criteria;

import com.dung.seoanalyzer.seoanalyzer.dto.CriterionResult;
import com.dung.seoanalyzer.seoanalyzer.dto.SeoPageData;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Tiêu chí 3 - Thẻ H1.
 * <p>
 * Căn cứ: Google SEO Starter Guide khuyến nghị dùng heading để thể hiện cấu trúc nội dung.
 * H1 là tiêu đề chính hiển thị trên trang, giúp người đọc và công cụ tìm kiếm hiểu chủ đề.
 * <p>
 * Lưu ý: Google không phạt trang có nhiều H1, nên nhiều H1 vẫn được tính đạt,
 * chỉ kèm lời khuyên. H1 rỗng (không có chữ, không có ảnh có alt) không được tính.
 * <p>
 * Thang điểm: 1 = có ít nhất 1 H1 có chữ;
 * 0,5 = H1 chỉ chứa ảnh có alt (thường là logo): thẻ có văn bản thay thế
 *       nhưng chỉ là tên thương hiệu, không mô tả chủ đề trang;
 * 0 = không có H1 hoặc H1 rỗng.
 */
@Component
@Order(3)
public class H1Criterion implements SeoCriterion {

    /** CrawlerService gắn tiền tố này cho H1 chỉ chứa ảnh, kèm theo alt của ảnh. */
    public static final String IMAGE_ONLY_PREFIX = "[ảnh] ";

    @Override
    public String code() {
        return "H1";
    }

    @Override
    public String name() {
        return "Thẻ H1";
    }

    @Override
    public int weight() {
        return 15;
    }

    @Override
    public String source() {
        return "Google SEO Starter Guide: heading thể hiện cấu trúc nội dung";
    }

    @Override
    public CriterionResult evaluate(SeoPageData data) {
        List<String> h1List = data.h1List() == null ? List.of() : data.h1List();
        List<String> nonBlank = h1List.stream()
                .filter(text -> text != null && !text.isBlank())
                .toList();
        long textCount = nonBlank.stream()
                .filter(text -> !text.startsWith(IMAGE_ONLY_PREFIX))
                .count();

        if (textCount == 0 && !nonBlank.isEmpty()) {
            String alt = nonBlank.get(0).substring(IMAGE_ONLY_PREFIX.length());
            return result(0.5, "Thẻ H1 chỉ chứa ảnh (alt: \"" + alt + "\"). Nên có H1 bằng chữ "
                    + "mô tả chủ đề chính của trang.");
        }
        if (textCount == 0) {
            return result(0, "Trang chưa có thẻ H1 (hoặc H1 không có nội dung).");
        }
        if (textCount > 1) {
            return result(1, "Trang có " + textCount + " thẻ H1. Vẫn hợp lệ, nhưng nên giữ 1 H1 "
                    + "để chủ đề chính của trang rõ ràng hơn.");
        }
        return result(1, "Trang có đúng 1 thẻ H1.");
    }
}
