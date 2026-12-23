package com.tongxin.smartmall.mapper.recommend;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tongxin.smartmall.domain.entity.UserProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Insert;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Title: UserProfileMapper
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.recommend
 * @Date: 2026/3/6 11:47
 * @Description: 用户画像mapper
 */
@Mapper
public interface UserProfileMapper extends BaseMapper<UserProfile> {

	/**
	 * 按用户+标签查记录（唯一索引）
	 */
	@Select("SELECT * FROM user_profile WHERE user_id = #{userId} AND tag_id = #{tagId}")
	UserProfile selectByUserAndTag(@Param("userId") Long userId, @Param("tagId") Long tagId);

	/**
	 * 计算用户对某标签下商品的行为总分
	 */
	@Select("SELECT SUM(uii.interaction_score) FROM user_item_interaction uii " +
			"JOIN product_tag pt ON uii.product_id = pt.product_id " +
			"WHERE uii.user_id = #{userId} AND pt.tag_id = #{tagId}")
	BigDecimal sumScoreByUserAndTag(@Param("userId") Long userId, @Param("tagId") Long tagId);

	/**
	 * 更新标签权重
	 */
	@Update("UPDATE user_profile SET tag_weight = #{weight}, update_time = #{updateTime}, expire_time = #{expireTime} " +
			"WHERE user_id = #{userId} AND tag_id = #{tagId}")
	int updateTagWeight(@Param("userId") Long userId, @Param("tagId") Long tagId,
						@Param("weight") BigDecimal weight, @Param("updateTime") LocalDateTime updateTime,
						@Param("expireTime") LocalDateTime expireTime);

	/**
     * 查询用户高权重标签（TOP N）
     */
    @Select("SELECT up.*, td.* FROM user_profile up " +
            "JOIN tag_dictionary td ON up.tag_id = td.id " +
            "WHERE up.user_id = #{userId} AND up.tag_weight > 0 " +
            "ORDER BY up.tag_weight DESC LIMIT #{topN}")
    List<UserProfile> selectTopNByUser(@Param("userId") Long userId, @Param("topN") int topN);

    /**
     * 查询用户高权重标签的tag_id（TOP N）
     */
    @Select("SELECT up.tag_id FROM user_profile up " +
            "WHERE up.user_id = #{userId} AND up.tag_weight > 0 " +
            "ORDER BY up.tag_weight DESC LIMIT #{topN}")
    List<Long> selectTopNTagIdsByUser(@Param("userId") Long userId, @Param("topN") int topN);

	/**
	 * 新增用户画像记录
	 */
	@Insert("INSERT INTO user_profile (user_id, tag_id, tag_weight, update_time, expire_time) " +
			"VALUES (#{userId}, #{tagId}, #{weight}, #{updateTime}, #{expireTime})")
	int insertUserProfile(@Param("userId") Long userId, @Param("tagId") Long tagId,
							@Param("weight") BigDecimal weight,
							@Param("updateTime") LocalDateTime updateTime,
							@Param("expireTime") LocalDateTime expireTime);
}