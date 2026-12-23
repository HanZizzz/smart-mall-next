package com.tongxin.smartmall.mapper.ugcMapper;

import com.tongxin.smartmall.domain.entity.ProductQa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductQaRepository extends JpaRepository<ProductQa, Long> {
	Page<ProductQa> findByProductIdAndStatusInOrderByCreateTimeDesc(Long productId, java.util.List<Byte> statuses, Pageable pageable);
}
