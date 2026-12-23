package com.tongxin.smartmall.mapper.logisticsMapper;

import com.tongxin.smartmall.domain.entity.LogisticsTrace;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LogisticsTraceRepository extends JpaRepository<LogisticsTrace, Long> {
	List<LogisticsTrace> findByLogisticsIdOrderByTraceTimeDesc(Long logisticsId);
}
