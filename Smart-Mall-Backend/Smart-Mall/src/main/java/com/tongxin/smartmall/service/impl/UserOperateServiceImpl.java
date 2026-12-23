package com.tongxin.smartmall.service.impl;

import com.tongxin.smartmall.common.constants.BizConstant;
import com.tongxin.smartmall.domain.bo.user.UserCommentBO;
import com.tongxin.smartmall.domain.bo.user.UserModifyBo;
import com.tongxin.smartmall.domain.bo.user.UserAddressBo;
import com.tongxin.smartmall.domain.entity.*;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.vo.user.UserInfoVo;
import com.tongxin.smartmall.mapper.orderMapper.OrderItemRepository;
import com.tongxin.smartmall.mapper.productMapper.ProductCommentRepository;
import com.tongxin.smartmall.mapper.productMapper.ProductRepository;
import com.tongxin.smartmall.mapper.userMapper.UserAddressRepository;
import java.util.List;
import java.util.stream.Collectors;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.mapper.authMapper.AuthRepository;
import com.tongxin.smartmall.service.UserOperateService;
import com.tongxin.smartmall.service.ugc.UgcService;
import com.tongxin.smartmall.utils.FileUploadUtil;
import com.tongxin.smartmall.utils.config.FileUploadConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * @Title: UserOperateServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/3/7 9:03
 * @Description: 用户操作服务接口实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserOperateServiceImpl implements UserOperateService {

	private final AuthRepository authRepository;

	private final UserAddressRepository userAddressRepository;


	private final ProductCommentRepository productCommentRepository;

	private final ProductRepository productRepository;

	private final OrderItemRepository orderItemRepository;

	private final UgcService ugcService;

	/**
	 * 获取当前用户信息
	 * @param userId 用户ID
	 * @return 用户信息Vo
	 */
	@Override
	public UserInfoVo getCurrUserInfo(Long userId) {
		// 1. 根据用户ID查询用户
		User user = authRepository.findById(userId)
				.orElseThrow(() -> new BusinessException("用户不存在"));

		// 2. 构建用户信息Vo
		UserInfoVo userInfoVo = new UserInfoVo();
		userInfoVo.setId(user.getId());
		userInfoVo.setUsername(user.getUsername());
		userInfoVo.setEmail(user.getEmail());
		userInfoVo.setPhone(user.getPhone());
		userInfoVo.setNickname(user.getNickname());
		userInfoVo.setAvatar(user.getAvatar());
		userInfoVo.setGender(user.getGender());
		userInfoVo.setBirthday(user.getBirthday());
		userInfoVo.setStatus(user.getStatus());
		userInfoVo.setCreateTime(user.getCreateTime());
		userInfoVo.setLastLoginTime(user.getLastLoginTime());

		log.info("获取用户信息成功，用户ID：{}，用户名：{}", userId, user.getUsername());

		return userInfoVo;
	}

	/**
	 * 用户修改个人信息
	 * @param bo 用户修改信息业务对象
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void modifyUserInfo(UserModifyBo bo) {
		// 根据用户ID查询用户
		User user = authRepository.findById(bo.getUserId())
				.orElseThrow(() -> new BusinessException("用户不存在"));

		// 检查邮箱是否被其他用户使用
		if (bo.getEmail() != null && !bo.getEmail().equals(user.getEmail())) {
			if (authRepository.existsByEmail(bo.getEmail())) {
				throw new BusinessException("该邮箱已被其他用户使用");
			}
		}

		// 检查手机号是否被其他用户使用
		if (bo.getPhone() != null && !bo.getPhone().equals(user.getPhone())) {
			if (authRepository.existsByPhone(bo.getPhone())) {
				throw new BusinessException("该手机号已被其他用户使用");
			}
		}

		// 处理头像文件上传
		if (bo.getAvatarFile() != null && !bo.getAvatarFile().isEmpty()) {
			try {
				// 上传头像到指定目录，返回Web访问路径
				String avatarPath = FileUploadUtil.uploadFileReturnWebPath(
						bo.getAvatarFile(),
						BizConstant.PathParam.AVATAR_COMPLETE_PATH,
						FileUploadConfig.DEFAULT_ALLOWED_IMAGE_TYPES,
						FileUploadUtil.TIMESTAMP_NAME_GENERATOR
				);
				bo.setAvatar(avatarPath);
				log.info("用户头像上传成功，路径：{}，用户ID：{}", avatarPath, bo.getUserId());
			} catch (IOException e) {
				log.error("头像上传失败，用户ID：{}，错误：{}", bo.getUserId(), e.getMessage());
				throw new BusinessException("头像上传失败：" + e.getMessage());
			}
		}

		// 更新用户信息（只更新非null字段）
		if (bo.getNickname() != null) {
			user.setNickname(bo.getNickname());
		}
		if (bo.getAvatar() != null) {
			user.setAvatar(bo.getAvatar());
		}
		if (bo.getGender() != null) {
			user.setGender(bo.getGender());
		}
		if (bo.getBirthday() != null) {
			user.setBirthday(bo.getBirthday());
		}
		if (bo.getEmail() != null) {
			user.setEmail(bo.getEmail());
		}
		if (bo.getPhone() != null) {
			user.setPhone(bo.getPhone());
		}

		// 设置更新时间
		user.setUpdateTime(LocalDateTime.now());

		// 保存用户信息
		authRepository.save(user);

		log.info("用户修改个人信息成功，用户ID：{}，IP：{}", bo.getUserId(), bo.getIp());
	}

	/**
	 * 用户添加地址
	 * @param bo 用户地址业务对象
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void addAddress(UserAddressBo bo) {
		// 检查用户是否存在
		User user = authRepository.findById(bo.getUserId())
				.orElseThrow(() -> new BusinessException("用户不存在"));

		// 检查用户 onAddress数量（限制最多10个）
		long addressCount = userAddressRepository.countByUserId(bo.getUserId());
		if (addressCount >= 10) {
			throw new BusinessException("地址数量已达上限（最多10个）");
		}

		// 如果设置为默认地址，先将其他地址设为非默认
		if (bo.getAsDefault() != null && bo.getAsDefault() == 1) {
			UserAddress defaultAddress = userAddressRepository.findByUserIdAndAsDefault(bo.getUserId(), (byte) 1);
			if (defaultAddress != null) {
				defaultAddress.setAsDefault((byte) 0);
				userAddressRepository.save(defaultAddress);
			}
		}

		// 创建地址实体
		UserAddress userAddress = new UserAddress();
		userAddress.setUser(user);
		userAddress.setRecipient(bo.getRecipient());
		userAddress.setPhone(bo.getPhone());
		userAddress.setProvince(bo.getProvince());
		userAddress.setCity(bo.getCity());
		userAddress.setDistrict(bo.getDistrict());
		userAddress.setDetailAddress(bo.getDetailAddress());
		userAddress.setAsDefault(bo.getAsDefault() != null ? bo.getAsDefault() : 0);
		userAddress.setCreateTime(LocalDateTime.now());
		userAddress.setUpdateTime(LocalDateTime.now());

		// 保存地址
		userAddressRepository.save(userAddress);

		log.info("用户添加地址成功，用户ID：{}，地址ID：{}", bo.getUserId(), userAddress.getId());
	}

	/**
	 * 用户修改地址
	 * @param bo 用户地址业务对象
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateAddress(UserAddressBo bo) {
		// 检查地址是否存在且属于当前用户
		UserAddress userAddress = userAddressRepository.findById(bo.getId())
				.orElseThrow(() -> new BusinessException("地址不存在"));

		if (!userAddress.getUser().getId().equals(bo.getUserId())) {
			throw new BusinessException("无权操作此地址");
		}

		// 如果设置为默认地址，先将其他地址设为非默认
		if (bo.getAsDefault() != null && bo.getAsDefault() == 1) {
			UserAddress defaultAddress = userAddressRepository.findByUserIdAndAsDefault(bo.getUserId(), (byte) 1);
			if (defaultAddress != null && !defaultAddress.getId().equals(bo.getId())) {
				defaultAddress.setAsDefault((byte) 0);
				userAddressRepository.save(defaultAddress);
			}
		}

		// 更新地址信息
		if (bo.getRecipient() != null) {
			userAddress.setRecipient(bo.getRecipient());
		}
		if (bo.getPhone() != null) {
			userAddress.setPhone(bo.getPhone());
		}
		if (bo.getProvince() != null) {
			userAddress.setProvince(bo.getProvince());
		}
		if (bo.getCity() != null) {
			userAddress.setCity(bo.getCity());
		}
		if (bo.getDistrict() != null) {
			userAddress.setDistrict(bo.getDistrict());
		}
		if (bo.getDetailAddress() != null) {
			userAddress.setDetailAddress(bo.getDetailAddress());
		}
		if (bo.getAsDefault() != null) {
			userAddress.setAsDefault(bo.getAsDefault());
		}
		userAddress.setUpdateTime(LocalDateTime.now());

		// 保存地址
		userAddressRepository.save(userAddress);

		log.info("用户修改地址成功，用户ID：{}，地址ID：{}", bo.getUserId(), bo.getId());
	}

	/**
	 * 用户删除地址
	 * @param addressId 地址ID
	 * @param userId 用户ID
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteAddress(Long addressId, Long userId) {
		// 检查地址是否存在且属于当前用户
		UserAddress userAddress = userAddressRepository.findById(addressId)
				.orElseThrow(() -> new BusinessException("地址不存在"));

		if (!userAddress.getUser().getId().equals(userId)) {
			throw new BusinessException("无权操作此地址");
		}

		// 删除地址
		userAddressRepository.delete(userAddress);

		log.info("用户删除地址成功，用户ID：{}，地址ID：{}", userId, addressId);
	}

	/**
	 * 获取用户地址列表
	 * @param userId 用户ID
	 * @return 地址列表
	 */
	@Override
	public List<UserAddressBo> getAddressList(Long userId) {
		// 检查用户是否存在
		authRepository.findById(userId)
				.orElseThrow(() -> new BusinessException("用户不存在"));

		// 查询地址列表
		List<UserAddress> addressList = userAddressRepository.findByUserId(userId);

		// 转换为BO列表
		return addressList.stream().map(address -> {
			UserAddressBo bo = new UserAddressBo();
			bo.setId(address.getId());
			bo.setUserId(userId);
			bo.setRecipient(address.getRecipient());
			bo.setPhone(address.getPhone());
			bo.setProvince(address.getProvince());
			bo.setCity(address.getCity());
			bo.setDistrict(address.getDistrict());
			bo.setDetailAddress(address.getDetailAddress());
			bo.setAsDefault(address.getAsDefault());
			bo.setCreateTime(address.getCreateTime());
			bo.setUpdateTime(address.getUpdateTime());
			return bo;
		}).collect(Collectors.toList());
	}

	/**
	 * 用户评论
	 * @param bo 用户评论业务对象
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void comment(UserCommentBO bo) {
		// 1. 验证用户是否存在
		User user = authRepository.findById(bo.getUserId())
				.orElseThrow(() -> new BusinessException("用户不存在"));

		// 2. 验证商品是否存在
		Product product = productRepository.findById(bo.getProductId())
				.orElseThrow(() -> new BusinessException("商品不存在"));

		// 3. UGC-01：仅已完成订单可评价
		if (!ugcService.hasCompletedOrder(bo.getUserId(), bo.getProductId())) {
			throw new BusinessException("仅已完成订单的商品可评价");
		}
		List<OrderItem> orderItems = orderItemRepository.findByOrder_UserIdAndProductId(bo.getUserId(), bo.getProductId());
		if (orderItems == null || orderItems.isEmpty()) {
			throw new BusinessException("您还没有购买过该商品，无法评论");
		}

		// 4. 验证用户是否已经评论过该商品
		ProductComment existingComment = productCommentRepository.findByUserIdAndProductId(bo.getUserId(), bo.getProductId());
		if (existingComment != null) {
			throw new BusinessException("您已经评论过该商品，不能重复评论");
		}

		// 5. 创建评论实体
		ProductComment comment = new ProductComment();
		comment.setProduct(product);
		comment.setUser(user);
		comment.setOrder(orderItems.get(0).getOrder());
		comment.setContent(bo.getContent());
		comment.setStatus((byte) 1);
		if (bo.getImages() != null && !bo.getImages().isBlank()) {
			comment.setImages(bo.getImages());
			comment.setStatus((byte) 0); // UGC-03 晒图待审
		}
		comment.setCreateTime(bo.getCreateTime());
		comment.setUpdateTime(LocalDateTime.now());

		// 6. 保存评论
		productCommentRepository.save(comment);
		ugcService.recordCommentBehavior(bo.getUserId(), bo.getProductId());

		log.info("用户评论成功，用户ID：{}，商品ID：{}，评论内容：{}", bo.getUserId(), bo.getProductId(), bo.getContent());
	}

	/**
	 * 获取商品评论列表
	 * @param productId 商品ID
	 * @param currentPage 当前页
	 * @param pageSize 每页显示数量
	 * @return 评论列表
	 */
	@Override
	public List<UserCommentBO> getProductCommentList(Long productId, Integer currentPage, Integer pageSize) {
		// 1. 验证商品是否存在
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new BusinessException("商品不存在"));

		// 2. 构建分页参数
		Pageable pageable = PageRequest.of(currentPage - 1, pageSize);

		// 3. 查询评论列表
		Page<ProductComment> commentPage = productCommentRepository.findByProductId(productId, pageable);

		// 4. 转换为BO列表
		return commentPage.getContent().stream().map(comment -> {
			UserCommentBO bo = new UserCommentBO();
			bo.setId(comment.getId());
			bo.setUserId(comment.getUser().getId());
			bo.setProductId(comment.getProduct().getId());
			bo.setContent(comment.getContent());
			bo.setStatus(comment.getStatus());
			bo.setCreateTime(comment.getCreateTime());
			bo.setUpdateTime(comment.getUpdateTime());
			// 设置用户名和头像
			bo.setUsername(comment.getUser().getUsername());
			bo.setAvatar(comment.getUser().getAvatar());
			return bo;
		}).collect(Collectors.toList());
	}
}
