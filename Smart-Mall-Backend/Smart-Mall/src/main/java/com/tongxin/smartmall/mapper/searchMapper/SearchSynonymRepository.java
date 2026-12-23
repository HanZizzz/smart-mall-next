package com.tongxin.smartmall.mapper.searchMapper;

import com.tongxin.smartmall.domain.entity.SearchSynonym;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SearchSynonymRepository extends JpaRepository<SearchSynonym, Long> {
	List<SearchSynonym> findByTermAndStatus(String term, Byte status);
}
