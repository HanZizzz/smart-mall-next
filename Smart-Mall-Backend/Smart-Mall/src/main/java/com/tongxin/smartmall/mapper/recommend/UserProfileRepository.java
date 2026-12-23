package com.tongxin.smartmall.mapper.recommend;

import com.tongxin.smartmall.domain.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * @Title: UserProfileRepository
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.recommend
 * @Date: 2026/3/5 21:17
 * @Description: 用户画像
 */
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

//	// 根据用户+标签查询画像记录
//	Optional<UserProfile> findByUserIdAndTagId(Long userId, Long tagId);
//
//	// 计算用户对某标签下商品的行为得分总和
//	@Query("SELECT SUM(uii.interactionScore) FROM UserItemInteraction uii " +
//			"JOIN ProductTag pt ON uii.product.id = pt.product.id " +
//			"WHERE uii.user.id = :userId AND pt.tag.id = :tagId")
//	BigDecimal sumInteractionScoreByUserAndTag(@Param("userId") Long userId, @Param("tagId") Long tagId);
//
//	// 计算用户某标签下交互的商品数
//	@Query("SELECT COUNT(DISTINCT uii.product.id) FROM UserItemInteraction uii " +
//			"JOIN ProductTag pt ON uii.product.id = pt.product.id " +
//			"WHERE uii.user.id = :userId AND pt.tag.id = :tagId")
//	Integer countProductByUserAndTag(@Param("userId") Long userId, @Param("tagId") Long tagId);
//
//	// 计算用户近N天订单总金额
//	@Query("SELECT SUM(p.price) FROM Order o " +
//			"JOIN Product p ON o.product.id = p.id " +
//			"WHERE o.user.id = :userId AND o.createTime >= :startTime")
//	BigDecimal sumOrderAmountByUser(@Param("userId") Long userId, @Param("startTime") LocalDateTime startTime);
//
//	// 计算用户近N天下单次数
//	@Query("SELECT COUNT(DISTINCT o.id) FROM Order o " +
//			"WHERE o.user.id = :userId AND o.createTime >= :startTime")
//	Integer countOrderByUser(@Param("userId") Long userId, @Param("startTime") LocalDateTime startTime);
}
