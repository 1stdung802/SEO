package com.dung.seoanalyzer.seoanalyzer.repository;

import com.dung.seoanalyzer.seoanalyzer.entity.Analysis;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Truy vấn bảng analyses.
 * <p>
 * Mọi hàm đọc dữ liệu đều lọc theo người sở hữu (owner.username). Không còn hàm nào
 * trả về bản ghi của tất cả người dùng, nên tầng trên không thể vô tình để lộ dữ liệu
 * của người khác (lỗi IDOR: đổi id trên URL để xem bản ghi không phải của mình).
 */
public interface AnalysisRepository extends JpaRepository<Analysis, Long> {

    /** 20 lần phân tích gần nhất của một người dùng. */
    List<Analysis> findTop20ByOwnerUsernameOrderByAnalyzedAtDesc(String username);

    /** 20 lần phân tích gần nhất của một người dùng cho một URL. */
    List<Analysis> findTop20ByOwnerUsernameAndUrlOrderByAnalyzedAtDesc(String username, String url);

    /** Một lần phân tích kèm kết quả từng tiêu chí, chỉ khi bản ghi thuộc về người dùng này. */
    @EntityGraph(attributePaths = "criteria")
    Optional<Analysis> findWithCriteriaByIdAndOwnerUsername(Long id, String username);
}
