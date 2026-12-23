package com.tongxin.smartmall.mapper.productMapper;

import com.tongxin.smartmall.domain.entity.Product;
import com.tongxin.smartmall.domain.entity.ProductCategories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * @Title: ProductRepository
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.projectMapper
 * @Date: 2026/2/9 15:59
 * @Description: 商品类Repository
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
	/**
	 * 校验SPU编码是否存在（用于创建商品时的重复校验）
	 * 匹配你的 createProduct 方法中：productRepository.existsBySpuCode(bo.getSpuCode())
	 */
	boolean existsBySpuCode(String spuCode);

	/**
	 * 根据SPU编码查询商品（用于编辑/详情查询）
	 */
	Optional<Product> findBySpuCode(String spuCode);

	/**
	 * 根据分类+状态查询商品（用于分类页展示）
	 * 适配你的 Product 实体：category 是 ProductCategories 类型，status 是 Byte 类型
	 */
	List<Product> findByCategoryAndStatusOrderByCreateTimeDesc(ProductCategories category, Byte status);

	/**
	 * 按分类ID+状态查询商品（简化分类查询，无需先查分类实体）
	 */
	@Query("SELECT p FROM Product p WHERE p.category.id = :categoryId AND p.status = :status ORDER BY p.createTime DESC")
	List<Product> findByCategoryIdAndStatus(@Param("categoryId") Long categoryId, @Param("status") Byte status);

	/**
	 * 按品牌+状态查询商品（商家店铺页/品牌筛选）
	 */
	List<Product> findByBrandAndStatusOrderByCreateTimeDesc(String brand, Byte status);


	/**
	 * 按价格区间+状态查询商品（价格筛选）
	 */
	@Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice AND p.status = :status ORDER BY p.price ASC")
	List<Product> findByPriceBetweenAndStatus(
			@Param("minPrice") BigDecimal minPrice,
			@Param("maxPrice") BigDecimal maxPrice,
			@Param("status") Byte status
	);

	/**
	 * 按状态+创建时间范围查询商品（统计/报表）
	 */
	List<Product> findByStatusAndCreateTimeBetweenOrderByCreateTimeDesc(
			Byte status,
			LocalDateTime startTime,
			LocalDateTime endTime
	);

	/**
	 * 按创建时间+状态+分类ID统计商品数量（数据看板）
	 */
	@Query("SELECT COUNT(p) FROM Product p WHERE p.category.id = :categoryId AND p.status = :status AND p.createTime >= :startTime")
	Long countByCategoryIdAndStatusAndCreateTimeAfter(
			@Param("categoryId") Long categoryId,
			@Param("status") Byte status,
			@Param("startTime") LocalDateTime startTime
	);

	/**
	 * 批量更新商品状态（上下架/审核）
	 * 注：JPA 支持批量更新，需配合 @Modifying + @Transactional
	 */
	@Query("UPDATE Product p SET p.status = :newStatus, p.updateTime = :updateTime WHERE p.id IN :ids")
	@Modifying
	int batchUpdateStatus(
			@Param("ids") List<Long> ids,
			@Param("newStatus") Byte newStatus,
			@Param("updateTime") LocalDateTime updateTime
	);

}
