package com.tongxin.smartmall.service.favoriteService.impl;

import com.tongxin.smartmall.common.constants.FavoriteStatusConstant;
import com.tongxin.smartmall.domain.bo.favorite.FavoriteOperateBo;
import com.tongxin.smartmall.domain.bo.favorite.FavoritePageBo;
import com.tongxin.smartmall.domain.entity.Favorite;
import com.tongxin.smartmall.domain.entity.Product;
import com.tongxin.smartmall.domain.entity.User;
import com.tongxin.smartmall.domain.vo.favorite.FavoriteItemVo;
import com.tongxin.smartmall.domain.vo.favorite.FavoritePageVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.mapper.authMapper.AuthRepository;
import com.tongxin.smartmall.mapper.favoriteMapper.FavoriteRepository;
import com.tongxin.smartmall.mapper.productMapper.ProductRepository;
import com.tongxin.smartmall.service.UserBehaviorService;
import com.tongxin.smartmall.service.favoriteService.FavoriteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * @Title: FavoriteServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.favoriteService.impl
 * @Date: 2026/4/20 20:30
 * @Description: 收藏服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

	private final FavoriteRepository favoriteRepository;
	private final ProductRepository productRepository;
	private final AuthRepository authRepository;
	private final UserBehaviorService userBehaviorService;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void addFavorite(FavoriteOperateBo bo) {
		log.info("收藏商品，userId：{}，productId：{}", bo.getUserId(), bo.getProductId());

		User user = authRepository.findById(bo.getUserId())
				.orElseThrow(() -> new BusinessException("用户不存在"));

		Product product = productRepository.findById(bo.getProductId())
				.orElseThrow(() -> new BusinessException("商品不存在"));

		Byte favoriteStatus = FavoriteStatusConstant.StatusEnum.FAVORITED.getCode().byteValue();
		Optional<Favorite> optional = favoriteRepository.findByUserIdAndProductId(bo.getUserId(), bo.getProductId());

		if (optional.isPresent()) {
			Favorite favorite = optional.get();
			if (favoriteStatus.equals(favorite.getStatus())) {
				log.info("收藏记录已存在，跳过重复收藏，userId：{}，productId：{}", bo.getUserId(), bo.getProductId());
				return;
			}
			favorite.setStatus(favoriteStatus);
			favorite.setUpdateTime(LocalDateTime.now());
			favoriteRepository.save(favorite);
		} else {
			Favorite favorite = new Favorite();
			favorite.setUser(user);
			favorite.setProduct(product);
			favorite.setStatus(favoriteStatus);
			favorite.setCreateTime(LocalDateTime.now());
			favorite.setUpdateTime(LocalDateTime.now());
			favoriteRepository.save(favorite);
		}

		try {
			userBehaviorService.recordBehavior(bo.getUserId(), bo.getProductId(), "favorite", 0);
			log.info("记录用户收藏行为成功，userId：{}，productId：{}", bo.getUserId(), bo.getProductId());
		} catch (Exception e) {
			log.error("记录用户收藏行为失败，userId：{}，productId：{}", bo.getUserId(), bo.getProductId(), e);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void cancelFavorite(FavoriteOperateBo bo) {
		log.info("取消收藏，userId：{}，productId：{}", bo.getUserId(), bo.getProductId());

		Favorite favorite = favoriteRepository.findByUserIdAndProductId(bo.getUserId(), bo.getProductId())
				.orElseThrow(() -> new BusinessException("收藏记录不存在"));

		Byte canceledStatus = FavoriteStatusConstant.StatusEnum.CANCELED.getCode().byteValue();
		if (canceledStatus.equals(favorite.getStatus())) {
			log.info("收藏记录已是取消状态，跳过重复取消，userId：{}，productId：{}", bo.getUserId(), bo.getProductId());
			return;
		}

		favorite.setStatus(canceledStatus);
		favorite.setUpdateTime(LocalDateTime.now());
		favoriteRepository.save(favorite);
	}

	@Override
	public FavoritePageVo getMyFavoritePage(FavoritePageBo bo) {
		log.info("查询我的收藏分页，userId：{}，pageNum：{}，pageSize：{}", bo.getUserId(), bo.getPageNum(), bo.getPageSize());

		Byte favoriteStatus = FavoriteStatusConstant.StatusEnum.FAVORITED.getCode().byteValue();
		Pageable pageable = PageRequest.of(bo.getPageNum() - 1, bo.getPageSize());
		Page<Favorite> page = favoriteRepository.findByUserIdAndStatusOrderByUpdateTimeDesc(bo.getUserId(), favoriteStatus, pageable);

		List<FavoriteItemVo> records = page.getContent().stream().map(favorite -> {
			FavoriteItemVo itemVo = new FavoriteItemVo();
			BeanUtils.copyProperties(favorite, itemVo);
			if (favorite.getProduct() != null) {
				itemVo.setProductId(favorite.getProduct().getId());
				itemVo.setProductName(favorite.getProduct().getName());
				itemVo.setProductImage(favorite.getProduct().getMainImage());
				itemVo.setPrice(favorite.getProduct().getPrice());
				itemVo.setOriginalPrice(favorite.getProduct().getOriginalPrice());
				itemVo.setSalesVolume(favorite.getProduct().getSalesVolume());
			}
			return itemVo;
		}).toList();

		FavoritePageVo pageVo = new FavoritePageVo();
		pageVo.setTotal(page.getTotalElements());
		pageVo.setPageNum(bo.getPageNum());
		pageVo.setPageSize(bo.getPageSize());
		pageVo.setRecords(records);
		return pageVo;
	}

	@Override
	public Boolean isFavorited(Long userId, Long productId) {
		Byte favoriteStatus = FavoriteStatusConstant.StatusEnum.FAVORITED.getCode().byteValue();
		return favoriteRepository.findByUserIdAndProductId(userId, productId)
				.map(favorite -> favoriteStatus.equals(favorite.getStatus()))
				.orElse(false);
	}

	@Override
	public Long countByProductId(Long productId) {
		Byte favoriteStatus = FavoriteStatusConstant.StatusEnum.FAVORITED.getCode().byteValue();
		return favoriteRepository.countByProductIdAndStatus(productId, favoriteStatus);
	}
}
