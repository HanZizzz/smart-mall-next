package com.tongxin.smartmall.mapper.logisticsMapper;

import com.tongxin.smartmall.domain.entity.Logistics;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LogisticsRepository extends JpaRepository<Logistics, Long> {
	Optional<Logistics> findByOrderNo(String orderNo);
}
