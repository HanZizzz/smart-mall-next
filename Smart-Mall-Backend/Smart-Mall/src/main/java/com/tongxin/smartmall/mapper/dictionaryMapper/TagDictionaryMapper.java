package com.tongxin.smartmall.mapper.dictionaryMapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tongxin.smartmall.domain.entity.TagDictionary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Optional;

/**
 * @Title: TagDictionaryMapper
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.dictionaryMapper
 * @Date: 2026/3/6 11:36
 * @Description: 标签字典mapper
 */
@Mapper
public interface TagDictionaryMapper extends BaseMapper<TagDictionary> {

	/**
	 * 按类型+编码查启用的标签（唯一索引）
	 */
	@Select("SELECT * FROM tag_dictionary WHERE tag_type = #{tagType} AND tag_code = #{tagCode} AND status = 1")
	Optional<TagDictionary> selectByTypeAndCode(@Param("tagType") String tagType, @Param("tagCode") String tagCode);

	/**
	 * 按商品ID查关联的启用标签（关联product_tag）
	 */
	@Select("SELECT td.* FROM tag_dictionary td " +
			"JOIN product_tag pt ON td.id = pt.tag_id " +
			"WHERE pt.product_id = #{productId} AND td.status = 1")
	List<TagDictionary> selectByProductId(@Param("productId") Long productId);
}
