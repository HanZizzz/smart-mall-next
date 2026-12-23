package com.tongxin.smartmall.mapper.recommend;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tongxin.smartmall.domain.entity.ItemSimilarity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Title: ItemSimilarityMapper
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.recommend
 * @Date: 2026/3/6 13:48
 * @Description: 商品相似度Mapper
 */
@Mapper
public interface ItemSimilarityMapper extends BaseMapper<ItemSimilarity> {

	/**
	 * 根据商品ID查询相似商品
	 */
	@Select("SELECT * FROM item_similarity WHERE item_a_id = #{productId} ORDER BY similarity_score DESC")
	List<ItemSimilarity> selectByItemAId(@Param("productId") Long productId);
}
