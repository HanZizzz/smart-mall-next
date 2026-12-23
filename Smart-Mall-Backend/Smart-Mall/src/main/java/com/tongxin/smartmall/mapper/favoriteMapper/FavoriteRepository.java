package com.tongxin.smartmall.mapper.favoriteMapper;

import com.tongxin.smartmall.domain.entity.Favorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @Title: FavoriteRepository
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.favoriteMapper
 * @Date: 2026/4/20 20:30
 * @Description: 收藏Repository
 */
@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

	/**
	 * 按用户ID和商品ID查询收藏记录
	 */
	Optional<Favorite> findByUserIdAndProductId(Long userId, Long productId);

	/**
	 * 查询用户收藏分页列表
	 */
	Page<Favorite> findByUserIdAndStatusOrderByUpdateTimeDesc(Long userId, Byte status, Pageable pageable);

	/**
	 * 查询商品收藏总数（已收藏）
	 */
	long countByProductIdAndStatus(Long productId, Byte status);
}
