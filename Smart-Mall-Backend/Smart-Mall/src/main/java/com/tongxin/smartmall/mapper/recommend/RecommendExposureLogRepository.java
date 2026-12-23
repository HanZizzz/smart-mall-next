package com.tongxin.smartmall.mapper.recommend;

import com.tongxin.smartmall.domain.entity.RecommendExposureLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface RecommendExposureLogRepository extends JpaRepository<RecommendExposureLog, Long> {

	@Query("SELECT e.variant, COUNT(e) FROM RecommendExposureLog e " +
			"WHERE e.createdTime >= :since GROUP BY e.variant")
	List<Object[]> countByVariantSince(@Param("since") LocalDateTime since);
}
