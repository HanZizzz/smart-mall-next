package com.tongxin.smartmall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tongxin.smartmall.common.constants.AuthConstant;
import com.tongxin.smartmall.common.constants.BizConstant;
import com.tongxin.smartmall.common.constants.BizErrorCodes;
import com.tongxin.smartmall.common.constants.ServiceExMessages;
import com.tongxin.smartmall.domain.bo.merchant.MerchantProductCustomerListBo;
import com.tongxin.smartmall.domain.bo.merchant.MerchantProductDetailBo;
import com.tongxin.smartmall.domain.bo.merchant.MerchantProductListBo;
import com.tongxin.smartmall.domain.converter.merchant.OrderInfoMapMerchantProductCustomerVoConverter;
import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.domain.bo.product.ProductManagementBo;
import com.tongxin.smartmall.domain.entity.Product;
import com.tongxin.smartmall.domain.entity.ProductManagement;
import com.tongxin.smartmall.domain.entity.User;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.domain.vo.merchant.MerchantProductCustomerVo;
import com.tongxin.smartmall.domain.vo.product.ProductDetailViewVo;
import com.tongxin.smartmall.domain.vo.product.ProductAdminVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.mapper.authMapper.AuthRepository;
import com.tongxin.smartmall.mapper.orderMapper.OrderInfoMapper;
import com.tongxin.smartmall.mapper.productMapper.ProductMapper;
import com.tongxin.smartmall.mapper.productMapper.ProductManagementMapper;
import com.tongxin.smartmall.mapper.productMapper.ProductManagementRepository;
import com.tongxin.smartmall.mapper.productMapper.ProductRepository;
import com.tongxin.smartmall.service.ProductManagementService;
import com.tongxin.smartmall.service.UserService;
import com.tongxin.smartmall.service.impl.TokenWhitelistService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * @Title: ProductManagementServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/2/9 16:55
 * @Description: 商品管理服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductManagementServiceImpl implements ProductManagementService {

	private final ProductManagementRepository productManagementRepository;

	private final TokenWhitelistService tokenWhitelistService;

	@Autowired
	private ProductManagementMapper productManagementMapper;

	@Autowired
	private UserService userService;

	@Autowired
	private ProductMapper productMapper;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private OrderInfoMapper orderInfoMapper;

	@Autowired
	private AuthRepository authRepository;

	/**
	 * 分配商品管理权限（新增/更新，解决唯一约束问题）
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void assignProductPermission(ProductManagementBo bo) {
		// 校验入参
		if (bo.getUserId() == null || bo.getProductId() == null) {
			// 用户ID和商品ID不能为空
			throw new BusinessException(
					BizErrorCodes.PRODUCT_INVALID_PARAM,
					ServiceExMessages.PRODUCT_INVALID_PARAM
			);
		}
		// 校验权限类型/状态合法性
		Integer managementType = bo.getManagementType();
		if (BizConstant.ProductManagement.ManagementTypeEnum.getByCode(managementType) == null) {
			throw new BusinessException(
					// 无效的权限类型
					BizErrorCodes.INVALID_PERMISSION_CODE,
					ServiceExMessages.INVALID_PERMISSION_CODE
							+ bo.getManagementType());
		}
		Integer status = bo.getStatus();
		if (BizConstant.ProductManagement.StatusEnum.getByCode(status) == null) {
			throw new BusinessException(
					// 无效的权限状态
					BizErrorCodes.INVALID_PERMISSION_CODE,
					ServiceExMessages.INVALID_PERMISSION_CODE
							+ bo.getStatus());
		}

		// 检查是否已存在该用户-商品的权限记录（避免唯一约束冲突）
		Optional<ProductManagement> existPermission = productManagementRepository
				.findByUserIdAndProductId(bo.getUserId(), bo.getProductId());

		ProductManagement permission;
		boolean isNew = false; // 标记是否为新增
		Long currentLoginUserId = null; // 当前登录用户ID（从Token获取）
		if (bo.getRequest() != null) {
			String token = ExtractTokenUtil.extractToken(bo.getRequest());
			if (token != null) {
				TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
				if (session != null) {
					currentLoginUserId = session.getUserId();
				}
			}
		}

		// 构建/更新权限实体
		if (existPermission.isPresent()) {
			// 已存在：更新
			permission = existPermission.get();
			permission.setManagementType(managementType.byteValue());
			permission.setStatus(status.byteValue());
			permission.setRemark(bo.getRemark());
			permission.setUpdateTime(LocalDateTime.now());
			log.debug("检测到已有权限记录，执行更新：用户ID={}, 商品ID={}", bo.getUserId(), bo.getProductId());
		} else {
			// 不存在：新增（核心修正createBy赋值逻辑）
			permission = new ProductManagement();
			permission.setUserId(bo.getUserId());
			permission.setProductId(bo.getProductId());
			permission.setManagementType(managementType.byteValue());
			permission.setStatus(status.byteValue());

			// createBy赋值规则：
			// 1. 优先用bo传的createBy；2. 无则用当前登录用户；3. 最后兜底用被授权用户ID
			Long createBy = bo.getCreateBy() != null
					? bo.getCreateBy()
					: (currentLoginUserId != null ? currentLoginUserId : bo.getUserId());
			permission.setCreateBy(createBy);

			permission.setCreateTime(LocalDateTime.now());
			permission.setUpdateTime(LocalDateTime.now());
			permission.setRemark(bo.getRemark());
			isNew = true;
			log.debug("未检测到权限记录，执行新增：用户ID={}, 商品ID={}", bo.getUserId(), bo.getProductId());
		}

		// 保存/更新 结果校验
		ProductManagement savedPermission = productManagementRepository.save(permission);
		if (savedPermission.getId() == null) {
			// 新增商品权限失败 / 更新商品权限失败
//			throw new BusinessException(isNew ? "新增商品权限失败" : "更新商品权限失败");
			throw new RuntimeException(isNew ? "新增商品权限失败" : "更新商品权限失败");
		}

		// 新增/更新
		String operation = isNew ? "新增" : "更新";
		log.info("{}商品权限成功：用户ID={}, 商品ID={}, 权限类型={}, 状态={}, 操作人={}",
				operation, bo.getUserId(), bo.getProductId(),
				Objects.requireNonNull(BizConstant.ProductManagement.ManagementTypeEnum.getByCode(managementType)).getDesc(),
				Objects.requireNonNull(BizConstant.ProductManagement.StatusEnum.getByCode(status)).getDesc(),
				currentLoginUserId != null ? currentLoginUserId : "系统");
	}

	/**
	 * 校验用户是否有指定商品的指定权限
	 */
	@Override
	public boolean checkUserProductPermission(Long userId, Long productId, Integer requiredType) {
		// 校验入参合法性
		if (requiredType == null || BizConstant.ProductManagement.ManagementTypeEnum.getByCode(requiredType) == null) {
			throw new BusinessException(
				BizErrorCodes.INVALID_PERMISSION_CODE,
				ServiceExMessages.INVALID_PERMISSION_CODE + requiredType
		);
	}

	// 新增：优先检查用户是否为全局超级管理员或管理员，无需商品权限记录即可拥有所有商品权限
	if (isGlobalSuperAdminOrAdmin(userId)) {
    	return true;
	}

	// 查询用户对该商品的权限类型（启用状态）
	Optional<Byte> userType = productManagementRepository
			.findManagementTypeByUserIdAndProductIdAndStatus(
					userId,
					productId,
					BizConstant.ProductManagement.StatusEnum.ENABLE.getCode().byteValue()
			);
	log.info("user permission:{}, userId:{}, productId:{}", userType, userId, productId);
	
	// 权限判断：全权限自动拥有所有权限，否则匹配指定权限类型
	if (userType.isEmpty()) {
		return false; // 无权限记录
	}
	int actualType = userType.get().intValue();
	return actualType == BizConstant.ProductManagement.ManagementTypeEnum.FULL_AUTHORITY.getCode()
			|| actualType == requiredType;
}

	/**
	 * 检查用户是否为全局超级管理员或管理员
	 * @param userId 用户ID
	 * @return 是否为超级管理员/管理员
	 */
	private boolean isGlobalSuperAdminOrAdmin(Long userId) {
		// 通过用户服务获取用户角色，检查是否为超级管理员或管理员
		String userRole = getUserRole(userId);
		return AuthConstant.Role.SUPER_ADMIN.equals(userRole)
				|| AuthConstant.Role.ADMIN.equals(userRole);
	}

	/**
	 * 获取用户全局角色
	 * @param userId 用户ID
	 * @return 用户角色
	 */
	private String getUserRole(Long userId) {
		return userService.getMainRoleByUserId(userId);
	}

	@Override
	public boolean checkProductManagementPermission(Long userId, Long productId, Integer status) {
		LambdaQueryWrapper<ProductManagement> wrapper = new LambdaQueryWrapper<>();
		wrapper.eq(ProductManagement::getUserId, userId)
				.eq(ProductManagement::getProductId, productId)
				.eq(ProductManagement::getStatus, status.byteValue());
		return productManagementMapper.exists(wrapper);
	}


	/**
	 * 查询用户可管理的商品ID列表（仅启用状态）
	 */
	@Override
	public List<Long> getManageableProductIds(Long userId) {
		List<ProductManagement> permissions = productManagementRepository.findByUserIdAndStatus(
				userId, BizConstant.ProductManagement.StatusEnum.ENABLE.getCode().byteValue());
		return permissions.stream()
				.map(ProductManagement::getProductId)
				.collect(Collectors.toList());
	}

	/**
	 * 修改权限状态（启用/禁用）
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updatePermissionStatus(Long id, Integer status) {
		if (BizConstant.ProductManagement.StatusEnum.getByCode(status) == null) {
			throw new BusinessException("无效的权限状态：" + status);
		}
		ProductManagement permission = productManagementRepository.findById(id)
				.orElseThrow(() -> new BusinessException("权限记录不存在：" + id));
		permission.setStatus(status.byteValue());
		permission.setUpdateTime(LocalDateTime.now());
		productManagementRepository.save(permission);
	}

	/**
	 * 修改权限类型
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updatePermissionType(Long userId, Long productId, Integer newType) {
		if (BizConstant.ProductManagement.ManagementTypeEnum.getByCode(newType) == null) {
			throw new BusinessException("无效的权限类型：" + newType);
		}
		ProductManagement permission = productManagementRepository.findByUserIdAndProductId(userId, productId)
				.orElseThrow(() -> new BusinessException("用户" + userId + "对商品" + productId + "无权限记录"));
		permission.setManagementType(newType.byteValue());
		permission.setUpdateTime(LocalDateTime.now());
		productManagementRepository.save(permission);
	}

	@Override
	public IPage<ProductAdminVo> pageManageableProductList(MerchantProductListBo bo) {
		if (bo.getUserId() == null) {
			throw new BusinessException(
					BizErrorCodes.PARAM_ERROR,
					"用户ID不能为空"
			);
		}
		Page<Product> page = new Page<>(bo.getPageNum(), bo.getPageSize());
		IPage<Product> productPage = productMapper.selectManageableProductPage(page, bo.getUserId());

		List<ProductAdminVo> voList = new ArrayList<>();
		for (Product product : productPage.getRecords()) {
			ProductAdminVo vo = new ProductAdminVo();
			vo.setId(product.getId());
			vo.setName(product.getName());
			vo.setSpuCode(product.getSpuCode());
			vo.setDescription(product.getDescription());
			vo.setPrice(product.getPrice());
			vo.setOriginalPrice(product.getOriginalPrice());
			vo.setStock(product.getStock());
			vo.setCategoryName(product.getCategory() != null ? product.getCategory().getName() : BizConstant.Product.UNKNOWN);
			vo.setBrand(product.getBrand());
			vo.setMainImage(product.getMainImage());
			vo.setImages(product.getImages());
			vo.setStatus(product.getStatus() != null ? String.valueOf(product.getStatus()) : BizConstant.Product.STRING_DISABLE);
			vo.setCreateByName(BizConstant.Product.UNKNOWN);
			vo.setCreateTime(product.getCreateTime());
			vo.setUpdateTime(product.getUpdateTime());
			voList.add(vo);
		}

		IPage<ProductAdminVo> resultPage = new Page<>(
				productPage.getCurrent(),
				productPage.getSize(),
				productPage.getTotal()
		);
		resultPage.setRecords(voList);
		return resultPage;
	}

	@Override
	public IPage<MerchantProductCustomerVo> pageProductCustomers(MerchantProductCustomerListBo bo) {
		if (bo.getUserId() == null) {
			throw new BusinessException(
					BizErrorCodes.PARAM_ERROR,
					"用户ID不能为空"
			);
		}
		List<Long> manageableProductIds = getManageableProductIds(bo.getUserId());
		if (manageableProductIds.isEmpty()) {
			return new Page<>(bo.getPageNum(), bo.getPageSize(), 0);
		}

		List<Long> queryProductIds = manageableProductIds;
		if (bo.getProductId() != null) {
			boolean hasPermission = manageableProductIds.contains(bo.getProductId());
			if (!hasPermission) {
				throw new BusinessException(
						BizErrorCodes.PRODUCT_PERMISSION_DENIED,
						ServiceExMessages.PRODUCT_PERMISSION_DENIED
				);
			}
			queryProductIds = Collections.singletonList(bo.getProductId());
		}

		List<Map<String, Object>> orderItemMaps = orderInfoMapper.findOrderItemsByProductIdsWithOrderId(queryProductIds);
		if (orderItemMaps.isEmpty()) {
			return new Page<>(bo.getPageNum(), bo.getPageSize(), 0);
		}

		List<Long> orderIds = orderItemMaps.stream()
				.map(OrderInfoMapMerchantProductCustomerVoConverter.instance::toOrderId)
				.filter(Objects::nonNull)
				.distinct()
				.toList();
		if (orderIds.isEmpty()) {
			return new Page<>(bo.getPageNum(), bo.getPageSize(), 0);
		}

		Map<Long, OrderInfo> orderInfoMap = orderInfoMapper.findOrderInfosByIds(orderIds).stream()
				.collect(Collectors.toMap(OrderInfo::getId, o -> o, (a, b) -> a));
		if (orderInfoMap.isEmpty()) {
			return new Page<>(bo.getPageNum(), bo.getPageSize(), 0);
		}

		Map<Long, Set<Long>> userOrderIds = new HashMap<>();
		Map<Long, List<Map<String, Object>>> userOrderItemMaps = new HashMap<>();
		for (Map<String, Object> orderItemMap : orderItemMaps) {
			Long orderId = OrderInfoMapMerchantProductCustomerVoConverter.instance.toOrderId(orderItemMap);
			if (orderId == null) {
				continue;
			}
			OrderInfo orderInfo = orderInfoMap.get(orderId);
			if (orderInfo == null || orderInfo.getUserId() == null) {
				continue;
			}
			Long customerUserId = orderInfo.getUserId();
			userOrderIds.computeIfAbsent(customerUserId, key -> new HashSet<>()).add(orderId);
			userOrderItemMaps.computeIfAbsent(customerUserId, key -> new ArrayList<>()).add(orderItemMap);
		}
		if (userOrderIds.isEmpty()) {
			return new Page<>(bo.getPageNum(), bo.getPageSize(), 0);
		}

		List<User> users = authRepository.findAllById(userOrderIds.keySet());
		List<MerchantProductCustomerVo> filteredVoList = users.stream()
				.filter(user -> bo.getStatus() == null || Objects.equals(user.getStatus(), bo.getStatus()))
				.filter(user -> bo.getJoinStartTime() == null
						|| (user.getCreateTime() != null && !user.getCreateTime().isBefore(bo.getJoinStartTime())))
				.filter(user -> bo.getJoinEndTime() == null
						|| (user.getCreateTime() != null && !user.getCreateTime().isAfter(bo.getJoinEndTime())))
				.filter(user -> matchKeyword(user, bo.getKeyword()))
				.map(user -> {
					MerchantProductCustomerVo vo = OrderInfoMapMerchantProductCustomerVoConverter.instance.toVo(
							user,
							userOrderItemMaps.getOrDefault(user.getId(), Collections.emptyList())
					);
					vo.setTotalOrders(userOrderIds.getOrDefault(user.getId(), Collections.emptySet()).size());
					return vo;
				})
				.sorted(Comparator.comparing(MerchantProductCustomerVo::getJoinDate,
						Comparator.nullsLast(LocalDateTime::compareTo)).reversed())
				.toList();

		long total = filteredVoList.size();
		int fromIndex = Math.max((bo.getPageNum() - 1) * bo.getPageSize(), 0);
		int toIndex = Math.min(fromIndex + bo.getPageSize(), filteredVoList.size());
		List<MerchantProductCustomerVo> pageRecords = fromIndex >= filteredVoList.size()
				? Collections.emptyList()
				: filteredVoList.subList(fromIndex, toIndex);

		Page<MerchantProductCustomerVo> page = new Page<>(bo.getPageNum(), bo.getPageSize(), total);
		page.setRecords(pageRecords);
		return page;
	}

	@Override
	@Transactional(readOnly = true)
	public ProductDetailViewVo getMerchantProductDetail(MerchantProductDetailBo bo) {
		if (bo == null || bo.getUserId() == null || bo.getProductId() == null) {
			throw new BusinessException(
					BizErrorCodes.PRODUCT_INVALID_PARAM,
					ServiceExMessages.PRODUCT_INVALID_PARAM
			);
		}

		List<Long> manageableProductIds = getManageableProductIds(bo.getUserId());
		if (!manageableProductIds.contains(bo.getProductId())) {
			throw new BusinessException(
					BizErrorCodes.PRODUCT_PERMISSION_DENIED,
					ServiceExMessages.PRODUCT_PERMISSION_DENIED
			);
		}

		Product product = productRepository.findById(bo.getProductId())
				.orElseThrow(() -> new BusinessException(
						BizErrorCodes.PRODUCT_NOT_FOUND,
						ServiceExMessages.PRODUCT_NOT_FOUND
					));

		ProductDetailViewVo vo = new ProductDetailViewVo();
		vo.setId(product.getId());
		vo.setName(product.getName());
		vo.setSpuCode(product.getSpuCode());
		vo.setDescription(product.getDescription());
		vo.setPrice(product.getPrice());
		vo.setOriginalPrice(product.getOriginalPrice());
		vo.setCategoryName(product.getCategory() != null ? product.getCategory().getName() : BizConstant.Product.UNKNOWN);
		vo.setBrand(product.getBrand());
		vo.setMainImage(product.getMainImage());
		if (product.getImages() != null && !product.getImages().isEmpty()) {
			try {
				ObjectMapper objectMapper = new ObjectMapper();
				vo.setImages(objectMapper.readValue(product.getImages(), java.util.List.class));
			} catch (Exception e) {
				vo.setImages(java.util.List.of());
			}
		} else {
			vo.setImages(java.util.List.of());
		}
		vo.setStock(product.getStock() != null ? product.getStock().longValue() : 0L);
		vo.setSalesVolume(product.getSalesVolume() != null ? product.getSalesVolume() : 0L);
		vo.setStatus(product.getStatus() != null ? String.valueOf(product.getStatus()) : BizConstant.Product.STRING_DISABLE);
		vo.setCreateTime(product.getCreateTime());
		vo.setUpdateTime(product.getUpdateTime());
		return vo;
	}

	private boolean matchKeyword(User user, String keyword) {
		if (keyword == null || keyword.isBlank()) {
			return true;
		}
		String lowerKeyword = keyword.toLowerCase();
		return contains(user.getUsername(), lowerKeyword)
				|| contains(user.getNickname(), lowerKeyword)
				|| contains(user.getEmail(), lowerKeyword)
				|| contains(user.getPhone(), lowerKeyword);
	}

	private boolean contains(String source, String keyword) {
		return source != null && source.toLowerCase().contains(keyword);
	}
}
