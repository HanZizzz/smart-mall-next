package com.tongxin.smartmall.mapper.recommend;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tongxin.smartmall.domain.entity.UserItemInteraction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;
import java.time.LocalDateTime;

/**
 * @Title: UserItemInteractionMapper
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.recommend
 * @Date: 2026/3/6 13:48
 * @Description: 用户-商品交互Mapper
 */
@Mapper
public interface UserItemInteractionMapper extends BaseMapper<UserItemInteraction> {

	/**
	 * 查用户对商品的指定行为是否存在
	 */
	@Select("SELECT * FROM user_item_interaction " +
			"WHERE user_id = #{userId} AND product_id = #{productId} AND interaction_type = #{type}")
	UserItemInteraction selectExist(@Param("userId") Long userId,
										@Param("productId") Long productId,
										@Param("type") Byte type);

	/**
	 * 原生SQL插入用户行为记录
	 */
	@Insert("INSERT INTO user_item_interaction (user_id, product_id, interaction_type, interaction_score, interaction_time) " +
			"VALUES (#{userId}, #{productId}, #{interactionType}, #{interactionScore}, #{interactionTime})")
	int insertNative(@Param("userId") Long userId,
					@Param("productId") Long productId,
					@Param("interactionType") Byte interactionType,
					@Param("interactionScore") Byte interactionScore,
					@Param("interactionTime") LocalDateTime interactionTime);
}
