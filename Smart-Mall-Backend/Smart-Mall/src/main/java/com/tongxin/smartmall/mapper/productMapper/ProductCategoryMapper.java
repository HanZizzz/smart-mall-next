package com.tongxin.smartmall.mapper.productMapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.entity.ProductCategories;
import com.tongxin.smartmall.domain.vo.product.PdHotCategoryProductVo;
import com.tongxin.smartmall.domain.vo.product.PdHotCategoryVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Title: ProductCategoryMapper
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.projectMapper
 * @Date: 2026/2/6 16:42
 * @Description: 商品分类mapper
 */
@Mapper
public interface ProductCategoryMapper extends BaseMapper<ProductCategories> {

	// 同一父分类下名称唯一
	boolean existsByNameAndParentId(
			@Param(Field.ProductCategories.NAME) String name,
			@Param(Field.ProductCategories.PARENT_ID) Long parentId);


	// 同一父分类下（排除自身）是否存在同名分类
	boolean existsByNameAndParentIdExcludingId(String trim, Long effectiveParentId, Long id);

	/**
	 * 热门商品分类分页查询
	 */
	IPage<PdHotCategoryVo> selectHotCategoryPage(
			Page<PdHotCategoryVo> page,
			@Param("sortBy") String sortBy,
			@Param("categoryStatus") Byte categoryStatus,
			@Param("productStatus") Byte productStatus
	);

	/**
	 * 查询分类下热门商品
	 */
	List<PdHotCategoryProductVo> selectTopProductsByCategoryIds(
			@Param("categoryIds") List<Long> categoryIds,
			@Param("sortBy") String sortBy,
			@Param("topProductLimit") Integer topProductLimit,
			@Param("productStatus") Byte productStatus
	);
}
