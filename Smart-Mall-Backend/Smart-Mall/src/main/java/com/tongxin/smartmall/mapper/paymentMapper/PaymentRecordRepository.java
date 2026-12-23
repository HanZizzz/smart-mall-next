package com.tongxin.smartmall.mapper.paymentMapper;

import com.tongxin.smartmall.domain.entity.PaymentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {

	List<PaymentRecord> findByOrderNoOrderByCreateTimeDesc(String orderNo);

	Optional<PaymentRecord> findFirstByOrderNoAndStatusOrderByCreateTimeDesc(String orderNo, Byte status);
}
