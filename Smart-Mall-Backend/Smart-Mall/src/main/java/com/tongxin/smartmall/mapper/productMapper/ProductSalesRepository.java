package com.tongxin.smartmall.mapper.productMapper;

import com.tongxin.smartmall.domain.entity.ProductSales;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * @Title: ProductSalesRepository
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.productMapper
 * @Date: 2026/3/10 10:00
 * @Description: 商品销量数据仓库
 */
public interface ProductSalesRepository extends JpaRepository<ProductSales, Long> {
    List<ProductSales> findByProductId(Long productId);
}
