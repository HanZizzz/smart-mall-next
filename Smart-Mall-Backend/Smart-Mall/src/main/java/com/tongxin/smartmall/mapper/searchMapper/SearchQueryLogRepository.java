package com.tongxin.smartmall.mapper.searchMapper;

import com.tongxin.smartmall.domain.entity.SearchQueryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SearchQueryLogRepository extends JpaRepository<SearchQueryLog, Long> {

	@Query(value = """
			SELECT keyword FROM search_query_log
			WHERE keyword LIKE CONCAT(:prefix, '%')
			GROUP BY keyword
			ORDER BY COUNT(*) DESC
			LIMIT :limit
			""", nativeQuery = true)
	List<String> findHotPrefixKeywords(@Param("prefix") String prefix, @Param("limit") int limit);
}
