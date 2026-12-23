package com.tongxin.smartmall.service.impl;

import com.tongxin.smartmall.common.constants.BehaviourConst;
import com.tongxin.smartmall.domain.bo.history.BrowsingHistoryQueryBo;
import com.tongxin.smartmall.domain.entity.*;
import com.tongxin.smartmall.domain.model.UserBehavior;
import com.tongxin.smartmall.domain.entity.User;
import com.tongxin.smartmall.domain.entity.Product;
import com.tongxin.smartmall.domain.vo.history.BrowsingHistoryItemVo;
import com.tongxin.smartmall.domain.vo.history.BrowsingHistoryPageVo;
import com.tongxin.smartmall.mapper.dictionaryMapper.TagDictionaryMapper;
import com.tongxin.smartmall.mapper.orderMapper.OrderInfoMapper;
import com.tongxin.smartmall.mapper.productMapper.ProductTagMapper;
import com.tongxin.smartmall.mapper.recommend.UserItemInteractionMapper;
import com.tongxin.smartmall.mapper.recommend.UserItemInteractionRepository;
import com.tongxin.smartmall.mapper.recommend.UserProfileMapper;
import com.tongxin.smartmall.service.UserBehaviorService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.jpa.JpaSystemException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Title: UserBehaviorServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/2/12 15:58
 * @Description: 用户行为服务实现类
 */
@Slf4j
@Service
public class UserBehaviorServiceImpl implements UserBehaviorService {

	@Resource
	private UserItemInteractionRepository userItemInteractionRepository;

	@Resource
	private UserItemInteractionMapper interactionMapper;
	@Resource
	private TagDictionaryMapper tagDictMapper;
	@Resource
	private ProductTagMapper productTagMapper;
	@Resource
	private UserProfileMapper userProfileMapper;
	@Resource
	private OrderInfoMapper orderInfoMapper;

	@Resource
	private com.tongxin.smartmall.service.recommend.cache.RecommendCacheService recommendCacheService;


	// 行为类型映射（匹配数据库interaction_type）
	private static final Byte TYPE_BROWSE = 1;   // 浏览
	private static final Byte TYPE_CART = 2;     // 加购
	private static final Byte TYPE_ORDER = 3;    // 下单
	private static final Byte TYPE_RATING = 4;   // 评分
	private static final Byte TYPE_COMMENT = 5;  // 评论

	// 行为得分映射（匹配数据库interaction_score）
	private static final Byte SCORE_BROWSE = 1;
	private static final Byte SCORE_CART = 3;
	private static final Byte SCORE_ORDER = 5;
	private static final Byte SCORE_COMMENT = 4;


	@Override
	public List<UserBehavior> listValidBehaviors() {
		// 查询数据库中所有有效行为
		List<UserItemInteraction> interactions = userItemInteractionRepository.findAllValidInteractions();
		if (CollectionUtils.isEmpty(interactions)) {
			return List.of();
		}
		// 转换为业务模型UserBehavior
		return interactions.stream().map(interaction -> {
			UserBehavior behavior = new UserBehavior();
			behavior.setId(interaction.getId());
			behavior.setUserId(interaction.getUser().getId());
			behavior.setProductId(interaction.getProduct().getId());
			behavior.setBehaviorType(Integer.valueOf(interaction.getInteractionType()));
			behavior.setBehaviorScore(Integer.valueOf(interaction.getInteractionScore()));
			behavior.setBehaviorTime(interaction.getInteractionTime());
			return behavior;
		}).collect(Collectors.toList());
	}

	@Override
	public Set<Long> listInteractedProductIds(Long userId) {
		// 直接查询用户已交互的商品ID集合
		return userItemInteractionRepository.findInteractedProductIdsByUserId(userId);
	}

	@Override
	public BrowsingHistoryPageVo getBrowsingHistory(BrowsingHistoryQueryBo bo) {
		if (bo == null || bo.getUserId() == null) {
			throw new IllegalArgumentException("用户ID不能为空");
		}

		int pageNum = bo.getPageNum() == null || bo.getPageNum() < 1 ? 1 : bo.getPageNum();
		int pageSize = bo.getPageSize() == null || bo.getPageSize() < 1 ? 10 : bo.getPageSize();

		Pageable pageable = PageRequest.of(pageNum - 1, pageSize);
		Page<Object[]> page = userItemInteractionRepository.findBrowsingHistoryPage(bo.getUserId(), TYPE_BROWSE, pageable);

		List<BrowsingHistoryItemVo> list = page.getContent().stream().map(this::toBrowsingHistoryItemVo).collect(Collectors.toList());
		return new BrowsingHistoryPageVo(list, page.getTotalElements());
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteBrowsingHistory(Long userId, Long productId) {
		if (userId == null || productId == null) {
			throw new IllegalArgumentException("用户ID和商品ID不能为空");
		}

		userItemInteractionRepository.deleteBrowsingHistory(userId, productId, TYPE_BROWSE);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void clearBrowsingHistory(Long userId) {
		if (userId == null) {
			throw new IllegalArgumentException("用户ID不能为空");
		}

		userItemInteractionRepository.clearBrowsingHistory(userId, TYPE_BROWSE);
	}

	// 记录用户行为
//	@Override
//	public void recordBehavior(Long userId, Long productId, String behaviorType, int score) {
//		// 转换行为类型（String -> Byte，匹配UserItemInteraction的interactionType）
//		Byte interactionType = BehaviourConst.behaviourMapping(behaviorType.toLowerCase());
//
//		// 检查是否已存在该行为（避免重复记录）
//		UserItemInteraction existInteraction = userItemInteractionRepository.findByUserIdAndProductId(userId, productId);
//		if (existInteraction != null) {
//			// 已存在则更新分数和时间
//			existInteraction.setInteractionScore((byte) score);
//			existInteraction.setInteractionTime(LocalDateTime.now());
//			userItemInteractionRepository.save(existInteraction);
//			return;
//		}
//
//		// 新建行为记录
//		UserItemInteraction interaction = new UserItemInteraction();
//		User user = new User(); // 实际项目中建议通过UserRepository查询完整User对象
//		user.setId(userId);
//		interaction.setUser(user);
//
//		Product product = new Product(); // 实际项目中建议通过ProductRepository查询完整Product对象
//		product.setId(productId);
//		interaction.setProduct(product);
//
//		interaction.setInteractionType(interactionType);
//		interaction.setInteractionScore((byte) score);
//		interaction.setInteractionTime(LocalDateTime.now());
//
//		// 保存到数据库
//		userItemInteractionRepository.save(interaction);
//	}


	/**
	 * 记录用户行为（核心入口）
	 * @param userId 用户ID
	 * @param productId 商品ID
	 * @param behaviorType 行为类型（browse/cart/favorite/order/rating/comment）
	 * @param score 评分（仅rating类型有效，其他传0）
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void recordBehavior(Long userId, Long productId, String behaviorType, int score) {
		// 1. 参数校验
		if (userId == null || productId == null || behaviorType == null) {
			throw new IllegalArgumentException("用户ID、商品ID、行为类型不能为空");
		}

		// 2. 转换行为类型和得分
		Byte interactionType = convertBehaviorType(behaviorType);
		Byte interactionScore = convertBehaviorScore(behaviorType, score);
		if (interactionType == null || interactionScore == null) {
			throw new IllegalArgumentException("无效的行为类型：" + behaviorType);
		}

		// 3. 检查是否已存在该行为（用户+商品+行为类型 唯一索引）
		UserItemInteraction exist = interactionMapper.selectExist(userId, productId, interactionType);
		LocalDateTime now = LocalDateTime.now();

		// 4. 新增/更新行为记录
		UserItemInteraction interaction = new UserItemInteraction();
		if (exist != null) {
			interaction.setId(exist.getId());
			interaction.setInteractionScore(interactionScore);
			interaction.setInteractionTime(now);
			interactionMapper.updateById(interaction);
			log.info("更新用户[{}]商品[{}]行为[{}]，得分：{}", userId, productId, behaviorType, interactionScore);
		} else {
			// 注意：UserItemInteraction实体使用的是User和Product对象，不是直接的ID
			User user = new User();
			user.setId(userId);
			interaction.setUser(user);
			Product product = new Product();
			product.setId(productId);
			interaction.setProduct(product);
			interaction.setInteractionType(interactionType);
			interaction.setInteractionScore(interactionScore);
			interaction.setInteractionTime(now);
			int result = interactionMapper.insertNative(userId, productId, interactionType, interactionScore, now);
			if (result > 0) {
				log.info("新增用户[{}]商品[{}]行为[{}]，得分：{}", userId, productId, behaviorType, interactionScore);
			} else {
				log.error("新增用户[{}]商品[{}]行为[{}]失败，得分：{}", userId, productId, behaviorType, interactionScore);
			}
		}

		// 5. 自动更新用户画像（关联标签字典）
		updateUserProfile(userId, productId);
		recommendCacheService.invalidateUser(userId);
	}

	/**
	 * 更新用户画像（基于商品关联的标签）
	 */
	private void updateUserProfile(Long userId, Long productId) {
		// 5.1 查询商品关联的标签（从product_tag+tag_dictionary查）
		List<TagDictionary> productTags = tagDictMapper.selectByProductId(productId);
		if (CollectionUtils.isEmpty(productTags)) {
			log.warn("商品[{}]未关联任何启用标签，跳过画像更新", productId);
			return;
		}

		// 5.2 遍历标签计算权重
		for (TagDictionary tag : productTags) {
			calculateTagWeight(userId, tag);
		}

		// 5.3 更新用户消费能力/购买频次标签（基于订单表）
		updateConsumptionTag(userId);
		updatePurchaseFrequencyTag(userId);
	}

	/**
	 * 计算用户对单个标签的偏好权重（0-1归一化）
	 * 公式：用户对该标签下所有商品的行为总分 / (5 * 交互商品数)
	 */
	private void calculateTagWeight(Long userId, TagDictionary tag) {
		// 计算该标签下用户的行为总分
		BigDecimal totalScore = userProfileMapper.sumScoreByUserAndTag(userId, tag.getId());
		totalScore = totalScore == null ? BigDecimal.ZERO : totalScore;

		// 计算该标签下用户交互的商品数
		Set<Long> productIds = productTagMapper.selectProductIdsByTagId(tag.getId());
		int productCount = productIds == null ? 0 : productIds.size();

		// 权重计算（避免除0）
		BigDecimal weight = BigDecimal.ZERO;
		if (productCount > 0) {
			BigDecimal maxScore = new BigDecimal(5 * productCount); // 5是下单的最高分
			weight = totalScore.divide(maxScore, 4, RoundingMode.HALF_UP);
		}

		// 新增/更新用户画像记录
		upsertUserProfile(userId, tag.getId(), weight);
		log.info("用户[{}]标签[{}({})]权重更新为：{}", userId, tag.getTagName(), tag.getTagCode(), weight);
	}

	/**
	 * 新增/更新用户画像记录（适配唯一索引）
	 */
	private void upsertUserProfile(Long userId, Long tagId, BigDecimal weight) {
		LocalDateTime now = LocalDateTime.now();
		LocalDateTime expireTime = now.plusMonths(3); // 3个月过期

		UserProfile exist = userProfileMapper.selectByUserAndTag(userId, tagId);
		if (exist != null) {
			// 更新权重
			userProfileMapper.updateTagWeight(userId, tagId, weight, now, expireTime);
		} else {
			// 使用原生SQL插入，避免处理@ManyToOne关联
			int result = userProfileMapper.insertUserProfile(userId, tagId, weight, now, expireTime);
			if (result > 0) {
				log.info("新增用户[{}]画像记录，标签[{}]，权重：{}", userId, tagId, weight);
			} else {
				log.error("新增用户[{}]画像记录失败，标签[{}]，权重：{}", userId, tagId, weight);
			}
		}
	}

	/**
	 * 更新消费能力标签（基于真实订单表）
	 */
	private void updateConsumptionTag(Long userId) {
		// 计算用户近3个月消费总额
		// 注意：使用我们定义的方法
		BigDecimal amount = orderInfoMapper.selectTotalConsumptionByUserId(userId);
		amount = amount == null ? BigDecimal.ZERO : amount;

		// 匹配消费能力标签（从标签字典查真实标签）
		String tagCode = getConsumptionTagCode(amount);
		Optional<TagDictionary> tagOpt = tagDictMapper.selectByTypeAndCode("user", tagCode);

		tagOpt.ifPresent(tag -> upsertUserProfile(userId, tag.getId(), BigDecimal.ONE));
	}

	/**
	 * 更新购买频次标签（基于订单表）
	 */
	private void updatePurchaseFrequencyTag(Long userId) {
		// 计算用户近3个月订单数
		// 注意：使用我们定义的方法
		Integer count = orderInfoMapper.selectOrderCountByUserId(userId);

		// 匹配购买频次标签（从标签字典查真实标签）
		String tagCode = getPurchaseFrequencyTagCode(count != null ? count : 0);
		Optional<TagDictionary> tagOpt = tagDictMapper.selectByTypeAndCode("user", tagCode);

		tagOpt.ifPresent(tag -> upsertUserProfile(userId, tag.getId(), BigDecimal.ONE));
	}

	// ===================== 工具方法 =====================
	/**
	 * 转换行为类型为数据库枚举值
	 */
	private Byte convertBehaviorType(String behaviorType) {
		return switch (behaviorType.toLowerCase()) {
			case "browse" -> TYPE_BROWSE;
			case "cart" -> TYPE_CART;
			case "favorite" -> TYPE_CART;
			case "order" -> TYPE_ORDER;
			case "rating" -> TYPE_RATING;
			case "comment" -> TYPE_COMMENT;
			default -> null;
		};
	}

	/**
	 * 转换行为得分为数据库枚举值
	 */
	private Byte convertBehaviorScore(String behaviorType, int score) {
		return switch (behaviorType.toLowerCase()) {
			case "browse" -> SCORE_BROWSE;
			case "cart" -> SCORE_CART;
			case "favorite" -> SCORE_CART;
			case "order" -> SCORE_ORDER;
			case "comment" -> SCORE_COMMENT;
			case "rating" -> (byte) Math.min(Math.max(score, 1), 5); // 评分限制1-5
			default -> null;
		};
	}

	/**
	 * 根据消费金额匹配标签编码
	 */
	private String getConsumptionTagCode(BigDecimal amount) {
		if (amount.compareTo(new BigDecimal("5000")) >= 0) {
			return "user_consumption_high"; // 高消费
		} else if (amount.compareTo(new BigDecimal("1000")) >= 0) {
			return "user_consumption_mid";  // 中消费
		} else {
			return "user_consumption_low";  // 低消费
		}
	}

	/**
	 * 根据下单次数匹配标签编码
	 */
	private String getPurchaseFrequencyTagCode(int count) {
		if (count >= 10) {
			return "user_purchase_high"; // 高频
		} else if (count >= 5) {
			return "user_purchase_mid";  // 中频
		} else {
			return "user_purchase_low";  // 低频
		}
	}

	/**
	 * 原生SQL查询结果转浏览历史条目
	 */
	private BrowsingHistoryItemVo toBrowsingHistoryItemVo(Object[] row) {
		Long productId = row[0] == null ? null : ((Number) row[0]).longValue();
		String productName = row[1] == null ? null : row[1].toString();
		String productImage = row[2] == null ? null : row[2].toString();
		LocalDateTime lastBrowseTime = parseToLocalDateTime(row[3]);

		return new BrowsingHistoryItemVo(productId, productName, productImage, lastBrowseTime);
	}

	private LocalDateTime parseToLocalDateTime(Object value) {
		if (value == null) {
			return null;
		}
		if (value instanceof LocalDateTime localDateTime) {
			return localDateTime;
		}
		if (value instanceof Timestamp timestamp) {
			return timestamp.toLocalDateTime();
		}
		if (value instanceof java.util.Date date) {
			return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
		}
		return null;
	}

}



