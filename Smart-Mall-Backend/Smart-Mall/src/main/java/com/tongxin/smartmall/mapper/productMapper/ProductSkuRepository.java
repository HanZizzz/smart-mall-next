package com.tongxin.smartmall.mapper.productMapper;

import com.tongxin.smartmall.domain.entity.ProductSku;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductSkuRepository extends JpaRepository<ProductSku, Long> {

	Optional<ProductSku> findByProductIdAndSkuCode(Long productId, String skuCode);

	Optional<ProductSku> findBySkuCode(String skuCode);

	List<ProductSku> findByProductIdAndStatusOrderByIdAsc(Long productId, Byte status);

	long countByProductIdAndStatus(Long productId, Byte status);
}
