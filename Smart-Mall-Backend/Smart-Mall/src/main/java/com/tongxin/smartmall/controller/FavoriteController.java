package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import com.tongxin.smartmall.domain.bo.favorite.FavoriteOperateBo;
import com.tongxin.smartmall.domain.bo.favorite.FavoritePageBo;
import com.tongxin.smartmall.domain.converter.favorite.DTOFavoriteOperateBoConverter;
import com.tongxin.smartmall.domain.converter.favorite.DTOFavoritePageBoConverter;
import com.tongxin.smartmall.domain.dto.favorite.FavoriteOperateDTO;
import com.tongxin.smartmall.domain.dto.favorite.FavoritePageDTO;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.domain.vo.favorite.FavoriteCountVo;
import com.tongxin.smartmall.domain.vo.favorite.FavoritePageVo;
import com.tongxin.smartmall.domain.vo.favorite.FavoriteStatusVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.favoriteService.FavoriteService;
import com.tongxin.smartmall.service.impl.TokenWhitelistService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import com.tongxin.smartmall.utils.IpUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @Title: FavoriteController
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.controller
 * @Date: 2026/4/20 20:30
 * @Description: 收藏控制器
 */
@Slf4j
@RestController
@Validated
@RequestMapping("/favorite")
@RequiredArgsConstructor
public class FavoriteController {

	private final FavoriteService favoriteService;
	private final TokenWhitelistService tokenWhitelistService;
	private final DTOFavoriteOperateBoConverter dtoFavoriteOperateBoConverter;
	private final DTOFavoritePageBoConverter dtoFavoritePageBoConverter;

	/**
	 * 收藏商品
	 */
	@PostMapping("/add")
	public HttpResponseEntity<?> addFavorite(HttpServletRequest request,
										HttpServletResponse response,
										@Valid @RequestBody FavoriteOperateDTO dto) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);

		try {
			TokenSessionModel session = getSessionFromToken(request);
			FavoriteOperateBo bo = dtoFavoriteOperateBoConverter.dtoToBo(dto, clientIp);
			bo.setUserId(session.getUserId());

			favoriteService.addFavorite(bo);
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok("操作成功");
		} catch (BusinessException e) {
			log.error("收藏商品失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("收藏商品失败，IP：{}，错误信息：{}", clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("收藏商品失败：" + e.getMessage());
		}
	}

	/**
	 * 取消收藏
	 */
	@DeleteMapping("/cancel")
	public HttpResponseEntity<?> cancelFavorite(HttpServletRequest request,
									   HttpServletResponse response,
									   @Valid @RequestBody FavoriteOperateDTO dto) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);

		try {
			TokenSessionModel session = getSessionFromToken(request);
			FavoriteOperateBo bo = dtoFavoriteOperateBoConverter.dtoToBo(dto, clientIp);
			bo.setUserId(session.getUserId());

			favoriteService.cancelFavorite(bo);
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok("操作成功");
		} catch (BusinessException e) {
			log.error("取消收藏失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("取消收藏失败，IP：{}，错误信息：{}", clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("取消收藏失败：" + e.getMessage());
		}
	}

	/**
	 * 我的收藏分页
	 */
	@GetMapping("/my-list")
	public HttpResponseEntity<?> getMyFavoritePage(HttpServletRequest request,
										 HttpServletResponse response,
										 @NotNull(message = ValidationMessages.PAGE_NUM_IS_NULL)
										 @Min(value = 1, message = ValidationMessages.PAGE_NUM_INVALID)
										 @RequestParam(defaultValue = "1") Integer pageNum,
										 @NotNull(message = ValidationMessages.PAGE_SIZE_IS_NULL)
										 @Min(value = 1, message = ValidationMessages.PAGE_SIZE_INVALID)
										 @RequestParam(defaultValue = "10") Integer pageSize) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);

		try {
			TokenSessionModel session = getSessionFromToken(request);

			FavoritePageDTO dto = new FavoritePageDTO(pageNum, pageSize);
			FavoritePageBo bo = dtoFavoritePageBoConverter.dtoToBo(dto, clientIp);
			bo.setUserId(session.getUserId());

			FavoritePageVo pageVo = favoriteService.getMyFavoritePage(bo);
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok(pageVo);
		} catch (BusinessException e) {
			log.error("查询我的收藏分页失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("查询我的收藏分页失败，IP：{}，错误信息：{}", clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("查询我的收藏分页失败：" + e.getMessage());
		}
	}

	/**
	 * 是否已收藏
	 */
	@GetMapping("/is-favorited")
	public HttpResponseEntity<?> isFavorited(HttpServletRequest request,
									 HttpServletResponse response,
									 @NotNull(message = ValidationMessages.FAVORITE_PRODUCT_ID_IS_NULL)
									 @RequestParam Long productId) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);

		try {
			TokenSessionModel session = getSessionFromToken(request);
			Boolean favorited = favoriteService.isFavorited(session.getUserId(), productId);

			FavoriteStatusVo statusVo = new FavoriteStatusVo();
			statusVo.setProductId(productId);
			statusVo.setFavorited(favorited);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok(statusVo);
		} catch (BusinessException e) {
			log.error("查询是否已收藏失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("查询是否已收藏失败，IP：{}，错误信息：{}", clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("查询是否已收藏失败：" + e.getMessage());
		}
	}

	/**
	 * 商品被收藏总数
	 */
	@GetMapping("/count")
	public HttpResponseEntity<?> countByProductId(HttpServletResponse response,
									  @NotNull(message = ValidationMessages.FAVORITE_PRODUCT_ID_IS_NULL)
									  @RequestParam Long productId) {
		response.setCharacterEncoding(CharEncoding.UTF_8);

		Long count = favoriteService.countByProductId(productId);
		FavoriteCountVo countVo = new FavoriteCountVo();
		countVo.setProductId(productId);
		countVo.setCount(count);

		response.setStatus(HttpResponseStatus.OK.value());
		return HttpResponseEntity.ok(countVo);
	}

	/**
	 * 从请求中提取会话信息
	 */
	private TokenSessionModel getSessionFromToken(HttpServletRequest request) {
		String token = ExtractTokenUtil.extractToken(request);
		if (token == null) {
			throw new BusinessException("未获取到登录凭证");
		}

		TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
		if (session == null || session.getUserId() == null) {
			throw new BusinessException("登录凭证无效或已过期");
		}
		return session;
	}
}
