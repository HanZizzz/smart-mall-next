package com.tongxin.smartmall.mapper.rmaMapper;

import com.tongxin.smartmall.domain.entity.RefundRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RefundRecordRepository extends JpaRepository<RefundRecord, Long> {
	Optional<RefundRecord> findTopByOrderNoOrderByCreateTimeDesc(String orderNo);
	List<RefundRecord> findByOrderNoOrderByCreateTimeAsc(String orderNo);
}
