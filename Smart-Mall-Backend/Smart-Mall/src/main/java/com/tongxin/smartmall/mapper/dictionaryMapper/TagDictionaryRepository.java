package com.tongxin.smartmall.mapper.dictionaryMapper;

import com.tongxin.smartmall.domain.entity.TagDictionary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * @Title: TagDictionaryRepository
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.dictionaryMapper
 * @Date: 2026/3/5 21:15
 * @Description: 标签字典
 */
public interface TagDictionaryRepository extends JpaRepository<TagDictionary, Long> {

//	// 根据标签类型+编码查询标签
//	Optional<TagDictionary> findByTagTypeAndTagCodeAndStatus(String tagType, String tagCode, Byte status);
//
//	// 根据商品ID查询关联的标签（需新增product_tag中间表，这里先模拟）
//	@Query("SELECT td FROM TagDictionary td WHERE td.tagType = 'item' AND td.status = 1")
//	List<TagDictionary> findProductTags(@Param("productId") Long productId);
}
