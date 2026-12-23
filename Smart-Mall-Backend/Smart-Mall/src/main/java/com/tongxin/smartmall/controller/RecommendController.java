package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.domain.converter.recommend.RecommendConverter;
import com.tongxin.smartmall.domain.bo.recommend.*;
import com.tongxin.smartmall.domain.dto.recommend.*;
import com.tongxin.smartmall.domain.entity.UserSimilarity;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.vo.recommend.*;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.ProductService;
import com.tongxin.smartmall.service.RecommendService;
import com.tongxin.smartmall.service.UserBehaviorService;
import com.tongxin.smartmall.service.TokenWhitelistService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.utils.IpUtil;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;

import java.util.*;

/**
 * @Title: RecommendController
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.controller
 * @Date: 2026/3/7 8:33
 * @Description: 推荐控制器
 */
@Slf4j
@RestController
@RequestMapping("/recommend")
public class RecommendController {

	@Resource
	private RecommendService recommendService;
	@Resource
	private UserBehaviorService userBehaviorService;
	@Resource
	private ProductService productService;
	@Resource
	private TokenWhitelistService tokenWhitelistService;
	@Resource
	private RecommendConverter converter;

	@Resource
	private com.tongxin.smartmall.service.recommend.eval.RecommendEvaluationService recommendEvaluationService;

	// ====================== 管理员功能 ======================

	/**
	 * 更新商品相似度（管理员权限）
	 * 计算所有商品两两之间的相似度并写入item_similarity表
	 */
	@PreAuthorize("@securityExpressionUtil.isSuperAdmin()")
	@PostMapping("/update-item-similarity")
	public HttpResponseEntity<?> updateItemSimilarity(HttpServletRequest request,
													  HttpServletResponse response) {

		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);

		try {
			log.info("开始手动更新商品相似度...");
			recommendService.calculateItemSimilarity();
			log.info("商品相似度更新成功，IP：{}", clientIp);
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body("商品相似度更新成功");
		} catch (Exception e) {
			log.error("商品相似度更新失败，IP：{}，错误信息：", clientIp, e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("商品相似度更新失败：" + e.getMessage());
		}
	}

	/**
	 * 更新指定用户画像（超级管理员权限）
	 * 基于用户行为数据重新计算用户画像标签权重
	 * @param request HTTP请求
	 * @param response HTTP响应
	 * @param dto 更新用户画像DTO
	 * @return 操作结果
	 */
	@Operation(
	            summary = "更新指定用户画像",
	            description = "超级管理员可以重新计算指定用户的画像标签权重，基于用户历史行为数据",
	            parameters = {
	                    @Parameter(
	                            name = "Authorization",
	                            in = ParameterIn.HEADER,
	                            required = false,
	                            description = "登录时获取的JWT Token（格式：Bearer {token}）",
	                            example = "Bearer eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwiaWF0IjoxNzcwMjA5MDQwLCJleHAiOjE3NzA4MTM4NDB9"
	                    )
	            },
	            responses = {
	                    @ApiResponse(
	                            responseCode = "200",
	                            description = "用户画像更新成功",
	                            content = @Content(
	                                    mediaType = "application/json",
	                                    schema = @Schema(implementation = String.class)
	                            )
	                    ),
	                    @ApiResponse(
	                            responseCode = "400",
	                            description = "用户无交互行为，无法更新画像"
	                    )
	            }
	    )
	    @PreAuthorize("@securityExpressionUtil.isSuperAdmin()")
	    @PostMapping("/update-user-profile")
	    public HttpResponseEntity<?> updateUserProfile(
	            HttpServletRequest request,
	            HttpServletResponse response,
	            @Valid @ModelAttribute UpdateUserProfileDTO dto) {
	        response.setCharacterEncoding(CharEncoding.UTF_8);
	        String clientIp = IpUtil.getRealIp(request);
	        
	        try {
	            log.info("开始更新用户{}的画像...", dto.getUserId());
	            
	            // 使用转换器将DTO转换为BO
	            UpdateUserProfileBo bo = converter.dtoToBo(dto);
	            bo.setIp(clientIp);
	            
	            // 重新计算用户画像（通过记录用户所有已交互商品来更新）
	            Set<Long> productIds = userBehaviorService.listInteractedProductIds(bo.getUserId());
	            if (productIds.isEmpty()) {
	                log.warn("用户{}无交互行为，无法更新画像", bo.getUserId());
	                return HttpResponseEntity.badRequest().body("用户无交互行为，无法更新画像");
	            }
	            
	            // 遍历用户交互过的商品，重新计算画像
	            for (Long productId : productIds) {
	                userBehaviorService.recordBehavior(bo.getUserId(), productId, "browse", 0);
	            }
	            
	            log.info("用户{}画像更新成功", bo.getUserId());
	            response.setStatus(HttpResponseStatus.OK.value());
	            return HttpResponseEntity.ok().body("用户画像更新成功");
	        } catch (BusinessException e) {
	            log.error("用户画像更新失败，用户ID：{}，IP：{}，错误信息：{}", dto.getUserId(), clientIp, e.getMessage());
	            throw e; // 再次抛出，由全局异常处理器处理
	        } catch (Exception e) {
	            log.error("用户画像更新失败，用户ID：{}，IP：{}，错误信息：{}",
	                    dto.getUserId(),
	                    clientIp,
	                    e.getMessage(),
	                    e);
	            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
	            return HttpResponseEntity.badRequest().body("用户画像更新失败：" + e.getMessage());
	        }
	    }

	// ====================== 用户功能 ======================

	/**
	 * 获取指定用户的相似用户列表（管理员或超级管理员权限）
	 * 用于查看其他用户的相似用户，辅助运营分析
	 */
	@PreAuthorize("@securityExpressionUtil.isSuperAdmin()")
	@GetMapping("/similar-users/{targetUserId}")
	public HttpResponseEntity<?> getSimilarUsersForAdmin(
			@PathVariable Long targetUserId,
			@Validated @RequestParam(defaultValue = "10") Integer limit) {
		try {
			log.info("查询用户{}的相似用户，limit={}", targetUserId, limit);
			
			// 获取相似用户映射（userId -> similarity）
			Map<Long, Double> similarUsers = recommendService.getTopNSimilarUsers(targetUserId, limit);
			
			// 转换为VO列表
			List<SimilarUserVo> voList = similarUsers.entrySet().stream()
					.map(entry -> {
						SimilarUserVo vo = new SimilarUserVo();
						vo.setUserId(entry.getKey());
						vo.setSimilarity(entry.getValue());
						return vo;
					})
					.collect(Collectors.toList());
			
			SimilarUserVo result = new SimilarUserVo();
			result.setSimilarUsers(voList);
			
			log.info("查询相似用户成功，数量={}", voList.size());
			return HttpResponseEntity.ok().body(result);
		} catch (Exception e) {
			log.error("查询相似用户失败", e);
			return HttpResponseEntity.badRequest().body("查询失败：" + e.getMessage());
		}
	}

	/**
	 * 获取相似用户列表（当前用户权限）
	 * 返回与当前用户兴趣相似的其他用户列表
	 * @param request HTTP请求
	 * @param response HTTP响应
	 * @return 相似用户列表
	 */
	@Operation(
	            summary = "获取相似用户列表",
	            description = "当前登录用户可以查看与自己兴趣相似的其他用户列表",
	            parameters = {
	                    @Parameter(
	                            name = "Authorization",
	                            in = ParameterIn.HEADER,
	                            required = true,
	                            description = "登录时获取的JWT Token（格式：Bearer {token}）",
	                            example = "Bearer eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwiaWF0IjoxNzcwMjA5MDQwLCJleHAiOjE3NzA4MTM4NDB9"
	                    )
	            },
	            responses = {
	                    @ApiResponse(
	                            responseCode = "200",
	                            description = "获取相似用户列表成功",
	                            content = @Content(
	                                    mediaType = "application/json",
	                                    schema = @Schema(implementation = UserSimilarity.class)
	                            )
	                    ),
	                    @ApiResponse(
	                            responseCode = "401",
	                            description = "未提供token或token无效"
	                    )
	            }
	    )
	    @GetMapping("/my-similar-users")
	    public HttpResponseEntity<?> getMySimilarUsers(
	            HttpServletRequest request,
	            HttpServletResponse response) {
	        response.setCharacterEncoding(CharEncoding.UTF_8);
	        String clientIp = IpUtil.getRealIp(request);
	        
	        try {
	            // 从HTTP请求中获取token
	            String token = ExtractTokenUtil.extractToken(request);
	            if (token == null || token.isEmpty()) {
	                log.warn("获取相似用户列表失败：未提供token，IP：{}", clientIp);
	                return HttpResponseEntity.status(HttpResponseStatus.UNAUTHORIZED).body("未提供token");
	            }
	            
	            // 通过token从whitelist获取会话信息
	            TokenSessionModel sessionModel = tokenWhitelistService.getSessionByToken(token);
	            if (sessionModel == null) {
	                log.warn("获取相似用户列表失败：token无效或已过期，IP：{}", clientIp);
	                return HttpResponseEntity.status(HttpResponseStatus.UNAUTHORIZED).body("token无效或已过期");
	            }
	            
	            // 从会话中获取用户ID
	            Long userId = sessionModel.getUserId();
	            
	            // 获取相似用户
            Map<Long, Double> similarUsers = recommendService.getTopNSimilarUsers(userId, 10); // 默认获取前10个相似用户
            log.info("用户{}获取相似用户列表成功，数量: {}，IP：{}", userId, similarUsers.size(), clientIp);
            
            // 转换为VO列表
            List<SimilarUserVo> voList = similarUsers.entrySet().stream()
                    .map(entry -> {
                        SimilarUserVo vo = new SimilarUserVo();
                        vo.setUserId(entry.getKey());
                        // 可以根据需要添加更多用户信息
                        vo.setSimilarity(entry.getValue());
                        return vo;
                    })
                    .collect(Collectors.toList());
	            
	            SimilarUserVo result = new SimilarUserVo();
	            result.setSimilarUsers(voList);
	            
	            response.setStatus(HttpResponseStatus.OK.value());
	            return HttpResponseEntity.ok().body(result);
	        } catch (BusinessException e) {
	            log.error("获取相似用户列表失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
	            throw e; // 再次抛出，由全局异常处理器处理
	        } catch (Exception e) {
	            log.error("获取相似用户列表失败，IP：{}，错误信息：{}",
	                    clientIp,
	                    e.getMessage(),
	                    e);
	            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
	            return HttpResponseEntity.badRequest().body("获取相似用户列表失败：" + e.getMessage());
	        }
	    }

	/**
	 * 获取指定商品的相似商品列表
	 * 用于商品详情页的"相似商品"推荐
	 */
	@GetMapping("/similar-products/{productId}")
	public HttpResponseEntity<?> getSimilarProducts(
			@PathVariable Long productId,
			@Validated @RequestParam(defaultValue = "10") Integer limit) {
		try {
			log.info("查询商品{}的相似商品，limit={}", productId, limit);
			
			// 获取相似商品映射（productId -> similarity）
			Map<Long, Double> similarProducts = recommendService.getTopNSimilarProducts(productId, limit);
			
			// 转换为VO列表
			List<SimilarProductVo> voList = similarProducts.entrySet().stream()
					.map(entry -> {
							SimilarProductVo vo = new SimilarProductVo();
							vo.setProductId(entry.getKey());
							vo.setSimilarity(entry.getValue());
							
							// 查询商品详情
							com.tongxin.smartmall.domain.entity.Product product = productService.getById(entry.getKey());
							if (product != null) {
								vo.setProductName(product.getName());
								vo.setDescription(product.getDescription());
								vo.setPrice(product.getPrice().doubleValue());
								vo.setMainImage(product.getMainImage());
							}
							
							return vo;
						})
						.collect(Collectors.toList());
			
			// 查询当前商品详情
			com.tongxin.smartmall.domain.entity.Product currentProduct = productService.getById(productId);
			SimilarProductVo result = new SimilarProductVo();
			if (currentProduct != null) {
				result.setProductId(currentProduct.getId());
				result.setProductName(currentProduct.getName());
				result.setDescription(currentProduct.getDescription());
				result.setPrice(currentProduct.getPrice().doubleValue());
				result.setMainImage(currentProduct.getMainImage());
			}
			result.setSimilarProducts(voList);
			
			log.info("查询相似商品成功，数量={}", voList.size());
			return HttpResponseEntity.ok().body(result);
		} catch (Exception e) {
			log.error("查询相似商品失败", e);
			return HttpResponseEntity.badRequest().body("查询失败：" + e.getMessage());
		}
	}

	/**
	 * 获取热门商品列表
	 * 用于首页热门推荐或无推荐场景的兜底
	 */
	@GetMapping("/hot-products")
	public HttpResponseEntity<?> getHotProducts(
			@Validated @RequestParam(defaultValue = "10") Integer limit) {
		try {
			log.info("查询热门商品，limit={}", limit);
			
			// 调用服务获取热门商品ID列表
			List<Long> hotProductIds = recommendService.getHotProducts(limit);
			
			if (hotProductIds == null || hotProductIds.isEmpty()) {
				log.warn("热门商品查询为空");
				HotProductVo result = new HotProductVo();
//				result.setHotProducts(new ArrayList<>());
				return HttpResponseEntity.ok().body(result);
			}
			
			// 查询商品详情并转换为VO列表
		List<HotProductItemVo> voList = hotProductIds.stream()
				.map(productId -> {
					//
					// 查询商品详情
					com.tongxin.smartmall.domain.entity.Product product = productService.getById(productId);
					if (product == null) {
						return null;
					}
					
					HotProductItemVo vo = new HotProductItemVo();
					vo.setProductId(product.getId());
					vo.setProductName(product.getName());
					vo.setDescription(product.getDescription());
					vo.setPrice(product.getPrice().doubleValue());
					vo.setMainImage(product.getMainImage());
					// 查询销量数据（从product_sales表）
					Integer salesCount = productService.getSalesCount(product.getId());
					vo.setSalesCount(salesCount != null ? salesCount : 0);
					return vo;
				})
				.filter(Objects::nonNull)
				.collect(Collectors.toList());
			
			HotProductVo result = new HotProductVo();
			result.setHotProducts(voList);
			
			log.info("查询热门商品成功，数量={}", voList.size());
			return HttpResponseEntity.ok().body(result);
		} catch (Exception e) {
			log.error("查询热门商品失败", e);
			return HttpResponseEntity.badRequest().body("查询失败：" + e.getMessage());
		}
	}

	/**
	 * 获取当前用户个性化推荐商品列表
	 * 综合使用UserCF、ItemCF和用户画像推荐
	 */
	@Operation(
            summary = "获取个性化推荐商品列表",
            description = "当前登录用户可以查看基于自己兴趣的个性化商品推荐",
            parameters = {
                    @Parameter(
                            name = "Authorization",
                            in = ParameterIn.HEADER,
                            required = true,
                            description = "登录时获取的JWT Token（格式：Bearer {token}）",
                            example = "Bearer eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwiaWF0IjoxNzcwMjA5MDQwLCJleHAiOjE3NzA4MTM4NDB9"
                    ),
                    @Parameter(
                            name = "limit",
                            in = ParameterIn.QUERY,
                            required = false,
                            description = "推荐商品数量限制（默认10）",
                            example = "10"
                    )
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "获取个性化推荐成功",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = PersonalizedRecommendVo.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "未提供token或token无效"
                    )
            }
    )
    @GetMapping("/personalized")
    public HttpResponseEntity<?> getPersonalizedRecommendations(
            HttpServletRequest request,
            HttpServletResponse response,
            @Validated @RequestParam(defaultValue = "10") Integer limit) {
        response.setCharacterEncoding(CharEncoding.UTF_8);
        String clientIp = IpUtil.getRealIp(request);
        
        try {
            // 从HTTP请求中获取token
            String token = ExtractTokenUtil.extractToken(request);
            if (token == null || token.isEmpty()) {
                log.warn("获取个性化推荐失败：未提供token，IP：{}", clientIp);
                return HttpResponseEntity.status(HttpResponseStatus.UNAUTHORIZED).body("未提供token");
            }
            
            // 通过token从whitelist获取会话信息
            TokenSessionModel sessionModel = tokenWhitelistService.getSessionByToken(token);
            if (sessionModel == null) {
                log.warn("获取个性化推荐失败：token无效或已过期，IP：{}", clientIp);
                return HttpResponseEntity.status(HttpResponseStatus.UNAUTHORIZED).body("token无效或已过期");
            }
            
            // 从会话中获取用户ID
            Long userId = sessionModel.getUserId();
            
            log.info("查询用户{}的个性化推荐，limit={}，IP：{}", userId, limit, clientIp);
            
            PersonalizedRecommendResultVo recommendResult = recommendService.recommendPersonalized(userId, limit);
            List<Long> recommendedProductIds = recommendResult.getProductIds();
            String algorithmType = recommendResult.getAlgorithm();
            String abVariant = recommendResult.getVariant();
            boolean cacheHit = recommendResult.isCacheHit();
            
            // 查询商品详情并转换为VO列表
            List<PersonalizedRecommendVo> voList = recommendedProductIds.stream()
                    .map(productId -> {
                        com.tongxin.smartmall.domain.entity.Product product = productService.getById(productId);
                        if (product == null) {
                            return null;
                        }
                        
                        PersonalizedRecommendVo vo = new PersonalizedRecommendVo();
                        vo.setProductId(product.getId());
                        vo.setProductName(product.getName());
                        vo.setDescription(product.getDescription());
                        vo.setPrice(product.getPrice().doubleValue());
                        vo.setMainImage(product.getMainImage());
                        vo.setReason(cacheHit ? "缓存推荐" : "综合推荐");
                        vo.setAlgorithmType(algorithmType);
                        return vo;
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            
            PersonalizedRecommendVo result = new PersonalizedRecommendVo();
            result.setRecommendations(voList);
            result.setAlgorithmType(algorithmType);
            result.setAbVariant(abVariant);
            result.setCacheHit(cacheHit);
            
            log.info("查询个性化推荐成功，数量={}，算法={}，分组={}，缓存={}，IP：{}",
                    voList.size(), algorithmType, abVariant, cacheHit, clientIp);
            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(result);
        } catch (BusinessException e) {
            log.error("获取个性化推荐失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
            throw e; // 再次抛出，由全局异常处理器处理
        } catch (Exception e) {
            log.error("获取个性化推荐失败，IP：{}，错误信息：{}",
                    clientIp,
                    e.getMessage(),
                    e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("获取个性化推荐失败：" + e.getMessage());
        }
    }

	/**
	 * 训练矩阵分解模型（管理员）
	 */
	@PreAuthorize("@securityExpressionUtil.isSuperAdmin()")
	@PostMapping("/train-mf-model")
	public HttpResponseEntity<?> trainMfModel(HttpServletResponse response) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		try {
			recommendService.trainMatrixFactorizationModel();
			return HttpResponseEntity.ok().body("矩阵分解模型训练完成");
		} catch (Exception e) {
			log.error("矩阵分解训练失败", e);
			return HttpResponseEntity.badRequest().body("训练失败：" + e.getMessage());
		}
	}

	/**
	 * 离线评估 REC-04（管理员）
	 */
	@PreAuthorize("@securityExpressionUtil.isSuperAdmin()")
	@GetMapping("/evaluation/offline")
	public HttpResponseEntity<?> offlineEvaluation(
			@RequestParam(defaultValue = "50") Integer maxUsers,
			@RequestParam(defaultValue = "10") Integer topK) {
		try {
			return HttpResponseEntity.ok().body(recommendEvaluationService.evaluateOffline(maxUsers, topK));
		} catch (Exception e) {
			log.error("离线评估失败", e);
			return HttpResponseEntity.badRequest().body("评估失败：" + e.getMessage());
		}
	}

	/**
	 * A/B 曝光统计 REC-04（管理员）
	 */
	@PreAuthorize("@securityExpressionUtil.isSuperAdmin()")
	@GetMapping("/ab/stats")
	public HttpResponseEntity<?> abStats(@RequestParam(defaultValue = "7") Integer windowDays) {
		try {
			return HttpResponseEntity.ok().body(recommendEvaluationService.getAbStats(windowDays));
		} catch (Exception e) {
			log.error("A/B 统计失败", e);
			return HttpResponseEntity.badRequest().body("统计失败：" + e.getMessage());
		}
	}
}