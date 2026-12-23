package com.tongxin.smartmall.service.favoriteService;

import com.tongxin.smartmall.domain.bo.favorite.FavoriteOperateBo;
import com.tongxin.smartmall.domain.bo.favorite.FavoritePageBo;
import com.tongxin.smartmall.domain.vo.favorite.FavoritePageVo;

/**
 * @Title: FavoriteService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.favoriteService
 * @Date: 2026/4/20 20:30
 * @Description: 收藏服务接口
 */
public interface FavoriteService {

	/**
	 * 收藏商品
	 */
	void addFavorite(FavoriteOperateBo bo);

	/**
	 * 取消收藏
	 */
	void cancelFavorite(FavoriteOperateBo bo);

	/**
	 * 我的收藏分页
	 */
	FavoritePageVo getMyFavoritePage(FavoritePageBo bo);

	/**
	 * 是否已收藏
	 */
	Boolean isFavorited(Long userId, Long productId);

	/**
	 * 商品收藏数
	 */
	Long countByProductId(Long productId);
}
