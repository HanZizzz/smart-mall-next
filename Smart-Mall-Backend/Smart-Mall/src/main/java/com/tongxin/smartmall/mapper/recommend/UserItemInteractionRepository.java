package com.tongxin.smartmall.mapper.recommend;

import com.tongxin.smartmall.domain.entity.UserItemInteraction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

/**
 * @Title: UserItemInteractionRepository
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.recommend
 * @Date: 2026/2/12 21:29
 * @Description: 用户商品行为交互
 */
public interface UserItemInteractionRepository extends JpaRepository<UserItemInteraction, Long> {
	/**
	 * 查询所有有效用户行为（过滤无效状态、异常数据）
	 */
	@Query("SELECT u FROM UserItemInteraction u WHERE u.interactionType BETWEEN 1 AND 5 AND u.interactionScore > 0")
	List<UserItemInteraction> findAllValidInteractions();

	/**
	 * 根据用户ID查询已交互的商品ID集合
	 */
	@Query("SELECT u.product.id FROM UserItemInteraction u WHERE u.user.id = :userId")
	Set<Long> findInteractedProductIdsByUserId(@Param("userId") Long userId);

	/**
	 * 分页查询用户浏览历史
	 */
	@Query(
			value = "SELECT u.product_id AS productId, p.name AS productName, p.main_image AS productImage, u.interaction_time AS lastBrowseTime " +
					"FROM user_item_interaction u LEFT JOIN product p ON p.id = u.product_id " +
					"WHERE u.user_id = :userId AND u.interaction_type = :interactionType " +
					"ORDER BY u.interaction_time DESC",
			countQuery = "SELECT COUNT(1) FROM user_item_interaction u WHERE u.user_id = :userId AND u.interaction_type = :interactionType",
			nativeQuery = true
	)
	Page<Object[]> findBrowsingHistoryPage(@Param("userId") Long userId,
									 @Param("interactionType") Byte interactionType,
									 Pageable pageable);

	/**
	 * 删除用户单条浏览历史
	 */
	@Modifying
	@Query(value = "DELETE FROM user_item_interaction WHERE user_id = :userId AND product_id = :productId AND interaction_type = :interactionType", nativeQuery = true)
	int deleteBrowsingHistory(@Param("userId") Long userId,
							 @Param("productId") Long productId,
							 @Param("interactionType") Byte interactionType);

	/**
	 * 清空用户浏览历史
	 */
	@Modifying
	@Query(value = "DELETE FROM user_item_interaction WHERE user_id = :userId AND interaction_type = :interactionType", nativeQuery = true)
	int clearBrowsingHistory(@Param("userId") Long userId,
							@Param("interactionType") Byte interactionType);

	/**
	 * 根据用户ID、商品ID查询行为记录（用于去重）
	 */
	UserItemInteraction findByUserIdAndProductId(Long userId, Long productId);
}
