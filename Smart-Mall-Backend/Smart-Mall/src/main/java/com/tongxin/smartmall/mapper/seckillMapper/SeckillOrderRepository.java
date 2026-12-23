package com.tongxin.smartmall.mapper.seckillMapper;

import com.tongxin.smartmall.domain.entity.SeckillOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SeckillOrderRepository extends JpaRepository<SeckillOrder, Long> {
	Optional<SeckillOrder> findByOrderNo(String orderNo);
	List<SeckillOrder> findByStatusAndExpireTimeBefore(Byte status, LocalDateTime expireTime);
}
