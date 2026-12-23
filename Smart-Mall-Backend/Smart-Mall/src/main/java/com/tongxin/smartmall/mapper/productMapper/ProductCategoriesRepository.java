package com.tongxin.smartmall.mapper.productMapper;

import com.tongxin.smartmall.domain.entity.ProductCategories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Title: ProductCategoriesRepository
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.projectMapper
 * @Date: 2026/2/9 17:57
 * @Description: 商品分类Repository
 */
@Repository
public interface ProductCategoriesRepository extends JpaRepository<ProductCategories, Long> {

	/**
	 * 校验分类是否存在且启用
	 */
	boolean existsByIdAndStatus(Long id, Byte status);

	/**
	 * 查询顶级分类（parent_id IS NULL）
	 */
	List<ProductCategories> findByParentIdIsNullAndStatusOrderBySortAsc(Byte status);

	/**
	 * 根据父分类ID查询子分类
	 */
	@Query("SELECT c FROM ProductCategories c WHERE c.parentId = :parentId AND c.status = 1 ORDER BY c.sort ASC")
	List<ProductCategories> findChildrenByParentId(@Param("parentId") Long parentId);

	/**
	 * 校验分类名称是否重复（同层级）
	 */
	boolean existsByNameAndParentIdAndStatus(String name, Long parentId, Byte status);
}
