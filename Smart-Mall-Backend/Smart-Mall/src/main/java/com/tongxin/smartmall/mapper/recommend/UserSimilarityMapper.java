package com.tongxin.smartmall.mapper.recommend;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tongxin.smartmall.domain.entity.UserSimilarity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Title: UserSimilarityMapper
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.recommend
 * @Date: 2026/3/6 13:48
 * @Description: 用户相似度Mapper
 */
@Mapper
public interface UserSimilarityMapper extends BaseMapper<UserSimilarity> {

	/**
	 * 根据用户ID查询相似用户
	 */
	@Select("SELECT * FROM user_similarity WHERE user_a_id = #{userId} ORDER BY similarity_score DESC")
	List<UserSimilarity> selectByUserAId(@Param("userId") Long userId);
}
