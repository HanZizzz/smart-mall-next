package com.tongxin.smartmall.mapper.productMapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tongxin.smartmall.domain.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Title: ProductMapper
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.projectMapper
 * @Date: 2026/2/10 10:08
 * @Description: 商品mapper（MyBatis-Plus）
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
	/**
	 * 分页查询指定分类+状态的商品
	 * @param page 分页对象
	 * @param categoryId 分类ID
	 * @param status 商品状态（0-下架/1-上架）
	 * @return 分页结果
	 */
	IPage<Product> selectPageByCategoryIdAndStatus(
			Page<Product> page,
			@Param("categoryId") Long categoryId,
			@Param("status") Byte status
	);

	/**
	 * 分页查询指定分类的所有商品（忽略状态）
	 */
	IPage<Product> selectPageByCategoryId(
			Page<Product> page,
			@Param("categoryId") Long categoryId
	);

	/**
	 * 通用商品分页查询（多条件：名称/描述/价格/品牌/分类）【基于Wrapper】
	 * @param page 分页对象
	 * @param wrapper 动态条件构造器
	 * @return 分页结果（关联分类表查询分类名称）
	 */
	IPage<Product> selectProductPage(
			Page<Product> page,
			@Param("ew") Wrapper<Product> wrapper
	);

	/**
	 * 指定分类商品分页查询（精准匹配分类名称）【基于Wrapper】
	 */
	IPage<Product> selectProductPageByCategoryNameWithWrapper(
			Page<Product> page,
			@Param("categoryName") String categoryName,
			@Param("ew") Wrapper<Product> wrapper
	);

	/**
	 * 通用商品分页查询（多条件：名称/描述/价格/品牌/分类）【无Wrapper】
	 */
	IPage<Product> selectProductPageWithCondition(
			Page<Product> page,
			@Param("name") String name,
			@Param("description") String description,
			@Param("price") BigDecimal price,          // ±20%查询
			@Param("minPrice") BigDecimal minPrice,    // 最低价
			@Param("maxPrice") BigDecimal maxPrice,    // 最高价
			@Param("brand") String brand,
			@Param("categoryName") String categoryName
	);

	/**
	 * 指定分类商品分页查询（精准匹配分类名称）【无Wrapper】
	 */
	IPage<Product> selectProductPageByCategoryName(
			Page<Product> page,
			@Param("categoryName") String categoryName,
			@Param("name") String name,
			@Param("description") String description,
			@Param("price") BigDecimal price,          // ±20%查询
			@Param("minPrice") BigDecimal minPrice,    // 最低价
			@Param("maxPrice") BigDecimal maxPrice,    // 最高价
			@Param("brand") String brand
	);

	/**
	 * 获取所有商品ID
	 */
	@Select("SELECT id FROM product WHERE status = 1")
	List<Long> selectAllProductIds();

	/**
 	* 获取销量前N的商品ID
 	*/
	@Select("SELECT product_id FROM product_sales GROUP BY product_id ORDER BY SUM(quantity) DESC LIMIT #{topN}")
	List<Long> selectTopNSalesProducts(@Param("topN") int topN);

	/**
	 * 指定分类下按销量/上新排序的商品 ID（冷启动 REC-03）
	 */
	@Select("SELECT id FROM product WHERE status = 1 AND category_id = #{categoryId} " +
			"ORDER BY sales_volume DESC, create_time DESC LIMIT #{topN}")
	List<Long> selectTopNProductIdsByCategoryId(@Param("categoryId") Long categoryId, @Param("topN") int topN);

	@Select("SELECT category_id FROM product WHERE id = #{productId} AND status = 1")
	Long selectCategoryIdByProductId(@Param("productId") Long productId);

	IPage<Product> selectSearchProductPage(
			Page<Product> page,
			@Param("keyword") String keyword,
			@Param("useFulltext") boolean useFulltext,
			@Param("categoryId") Long categoryId,
			@Param("brand") String brand,
			@Param("minPrice") BigDecimal minPrice,
			@Param("maxPrice") BigDecimal maxPrice,
			@Param("sortBy") String sortBy
	);

	List<String> selectProductNameSuggest(@Param("prefix") String prefix, @Param("limit") int limit);

	/**
	 * @param productId 商品ID
	 * @return 商品详情实体
	 */
	@Select("SELECT p.id, p.name, p.spu_code, p.description, p.price, p.original_price, " +
			"p.brand, p.main_image, p.images, p.video_url, p.stock, p.sales_volume, p.status, " +
			"p.create_time, p.update_time, " +
			"c.id as category_id, c.name AS category_name " +
			"FROM product p " +
			"LEFT JOIN product_categories c ON p.category_id = c.id " +
			"WHERE p.id = #{productId} AND p.status = 1")
	Product selectProductById(@Param("productId") Long productId);

	/**
	 * 分页查询用户有权限管理的商品（product_management.status=1）
	 */
	IPage<Product> selectManageableProductPage(
			Page<Product> page,
			@Param("userId") Long userId
	);

}

