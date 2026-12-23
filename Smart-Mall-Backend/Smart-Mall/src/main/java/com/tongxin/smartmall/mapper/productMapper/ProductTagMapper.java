package com.tongxin.smartmall.mapper.productMapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tongxin.smartmall.domain.entity.ProductTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Set;

/**
 * @Title: ProductTagMapper
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.productMapper
 * @Date: 2026/3/6 11:39
 * @Description: 商品标签关联mapper
 */
@Mapper
public interface ProductTagMapper extends BaseMapper<ProductTag> {

	/**
	 * 根据商品ID查关联的标签ID集合
	 */
	@Select("SELECT tag_id FROM product_tag WHERE product_id = #{productId}")
	Set<Long> selectTagIdsByProductId(@Param("productId") Long productId);

	/**
	 * 根据标签ID查关联的商品ID集合
	 */
	@Select("SELECT product_id FROM product_tag WHERE tag_id = #{tagId}")
	Set<Long> selectProductIdsByTagId(@Param("tagId") Long tagId);
}
