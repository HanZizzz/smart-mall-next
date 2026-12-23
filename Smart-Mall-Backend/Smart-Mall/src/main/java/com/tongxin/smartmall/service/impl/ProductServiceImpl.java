package com.tongxin.smartmall.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tongxin.smartmall.common.constants.*;
import com.tongxin.smartmall.common.constants.Field.Bo;
import com.tongxin.smartmall.domain.bo.product.*;
import com.tongxin.smartmall.domain.converter.product.DTOProductModifyBoConverter;
import com.tongxin.smartmall.domain.dto.product.ProductModifyDTO;
import com.tongxin.smartmall.domain.entity.Product;
import com.tongxin.smartmall.domain.entity.ProductCategories;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.domain.vo.product.PdCategoryListAdminVo;
import com.tongxin.smartmall.domain.vo.product.PdHotCategoryProductVo;
import com.tongxin.smartmall.domain.vo.product.PdHotCategoryVo;
import com.tongxin.smartmall.domain.vo.product.PdCategoryTreeAdminVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.mapper.productMapper.ProductCategoriesRepository;
import com.tongxin.smartmall.mapper.productMapper.ProductCategoryMapper;
import com.tongxin.smartmall.mapper.productMapper.ProductRepository;
import com.tongxin.smartmall.mapper.productMapper.ProductSalesRepository;
import com.tongxin.smartmall.mapper.orderMapper.OrderInfoRepository;
import com.tongxin.smartmall.domain.entity.ProductSales;
import com.tongxin.smartmall.domain.entity.OrderInfo;
import java.time.LocalDateTime;
import com.tongxin.smartmall.service.ProductService;
import com.tongxin.smartmall.service.ProductManagementService;
import com.tongxin.smartmall.service.brand.BrandService;
import com.tongxin.smartmall.service.impl.TokenWhitelistService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import com.tongxin.smartmall.utils.FileUploadUtil;
import com.tongxin.smartmall.utils.TxCallbackUtils;
import com.tongxin.smartmall.utils.config.FileUploadConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * @Title: ProductServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/2/6 17:12
 * @Description: 商品分类服务实现类
 */
@Slf4j
@Service
public class ProductServiceImpl implements ProductService {
	@Autowired
	private ProductCategoryMapper productCategoryMapper;

	@Autowired
	private ProductManagementService productManagementService;

	@Autowired
	private TokenWhitelistService tokenWhitelistService;

	@Autowired
	private ProductCategoriesRepository productCategoriesRepository;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private ProductSalesRepository productSalesRepository;

	@Autowired
	private OrderInfoRepository orderInfoRepository;

	@Autowired
	private BrandService brandService;

	/**
	 * 管理员获取商品分类列表，默认
	 * 
	 * @param bo 商品分类业务类
	 * @return 商品分类分页查询结果
	 */
	@Override
	public IPage<PdCategoryListAdminVo> getProductCategoryList(PdCategoryListBo bo) {
		Page<ProductCategories> page = new Page<>(bo.getPageNum(),
				bo.getPageSize());
		IPage<ProductCategories> productCategoriesPage = productCategoryMapper.selectPage(page,
				new LambdaQueryWrapper<ProductCategories>()
						.eq(ProductCategories::getStatus, ProductConstant.Category.Status.ENABLE)
						// 按照sort降序，id升序
						.orderByDesc(ProductCategories::getSort)
						.orderByAsc(ProductCategories::getId));

		// 将 Entity 列表转换为 VO 列表
		List<PdCategoryListAdminVo> voList = productCategoriesPage.getRecords().stream().map(entity -> {
			PdCategoryListAdminVo vo = new PdCategoryListAdminVo();
			// 复制同名属性
			BeanUtils.copyProperties(entity, vo);
			vo.setId(entity.getId().toString());

			Long parentId = entity.getParentId();
			if (parentId == null || Objects.equals(parentId, ProductConstant.Category.ROOT_PARENT_ID)) {
				vo.setParentName(ProductConstant.Category.TOP_CATEGORY);
			}

			return vo;
		}).collect(Collectors.toList());

		// 创建一个新的 IPage 对象用于返回，并保留原分页信息
		IPage<PdCategoryListAdminVo> resultPage = new Page<>(
				productCategoriesPage.getCurrent(), // 当前页
				productCategoriesPage.getSize(), // 每页大小
				productCategoriesPage.getTotal() // 总记录数
		);
		resultPage.setRecords(voList); // 设置转换后的数据

		return resultPage;
	}

	/**
	 * 管理员获取商品分类列表，按父id聚合
	 * 
	 * @param bo 商品分类业务类
	 * @return 商品分类分页查询结果
	 */
	@Override
	public IPage<PdCategoryTreeAdminVo> getProductCategoryTree(PdCategoryListBo bo) {
		String token = ExtractTokenUtil.extractToken(bo.getRequest());
		TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
		List<String> userRoles = session.getRoles();
		Boolean isAdmin = userRoles.contains(AuthConstant.Role.ADMIN) ||
				userRoles.contains(AuthConstant.Role.SUPER_ADMIN);

		// 全量查询所有启用分类（按sort降序、id升序，确保顺序）
		// List<ProductCategories> allCategories = productCategoryMapper.selectList(
		// new LambdaQueryWrapper<ProductCategories>()
		// .eq(ProductCategories::getStatus, ProductConstant.Category.Status.ENABLE)
		// .orderByDesc(ProductCategories::getSort)
		// .orderByAsc(ProductCategories::getId)
		// );
		LambdaQueryWrapper<ProductCategories> wrapper = new LambdaQueryWrapper<ProductCategories>()
				.orderByDesc(ProductCategories::getSort)
				.orderByAsc(ProductCategories::getId);

		if (!isAdmin) {
			wrapper.eq(ProductCategories::getStatus, ProductConstant.Category.Status.ENABLE);
		}

		List<ProductCategories> allCategories = productCategoryMapper.selectList(wrapper);

		// 转换为Map，构建基础VO
		Map<Long, PdCategoryTreeAdminVo> voMap = new HashMap<>();
		for (ProductCategories entity : allCategories) {
			PdCategoryTreeAdminVo vo = new PdCategoryTreeAdminVo();
			BeanUtils.copyProperties(entity, vo);
			vo.setId(entity.getId().toString());

			// 设置parentName
			if (entity.getParentId() != null && entity.getParentId() > 0) {
				ProductCategories parent = allCategories.stream()
						.filter(p -> p.getId().equals(entity.getParentId()))
						.findFirst().orElse(null);
				vo.setParentName(parent != null ? parent.getName() : BizConstant.ProductCategory.UNKNOWN_PARENT);
			} else {
				vo.setParentName(ProductConstant.Category.TOP_CATEGORY);
			}
			voMap.put(entity.getId(), vo);
		}

		// 构建树形结构（parentId=0 视为顶级）
		List<PdCategoryTreeAdminVo> roots = new ArrayList<>();
		for (ProductCategories entity : allCategories) {
			PdCategoryTreeAdminVo vo = voMap.get(entity.getId());
			Long parentId = entity.getParentId();

			// 判断顶级分类：parentId为null或0
			if (parentId == null || parentId == 0) {
				roots.add(vo);
			} else {
				PdCategoryTreeAdminVo parent = voMap.get(parentId);
				if (parent != null) {
					parent.getChildren().add(vo);
					parent.setLeaf(false); // 标记非叶子
				} else {
					// 父节点不存在（数据异常），降级为顶级节点，记录警告
					log.warn("分类[{}]的父分类[{}]不存在，已降级为顶级节点", entity.getId(), parentId);
					roots.add(vo);
				}
			}
		}

		// 对顶级节点分页
		int total = roots.size();
		int from = (bo.getPageNum() - 1) * bo.getPageSize();
		int to = Math.min(from + bo.getPageSize(), total);
		List<PdCategoryTreeAdminVo> pageRoots = (from < total)
				? roots.subList(from, to)
				: Collections.emptyList();

		// 构建分页结果
		IPage<PdCategoryTreeAdminVo> pageResult = new Page<>(bo.getPageNum(), bo.getPageSize(), total);
		pageResult.setRecords(pageRoots);
		return pageResult;
	}

	/**
	 * 获取热门商品分类（按销量或访问量排序）
	 */
	@Override
	public IPage<PdHotCategoryVo> getHotProductCategory(PdHotCategoryBo bo) {
		String sortBy = StrUtil.equalsIgnoreCase(bo.getSortBy(), "views") ? "views" : "sales";
		Page<PdHotCategoryVo> page = new Page<>(bo.getPageNum(), bo.getPageSize());

		IPage<PdHotCategoryVo> hotCategoryPage = productCategoryMapper.selectHotCategoryPage(
				page,
				sortBy,
				ProductConstant.Category.Status.ENABLE,
				ProductConstant.Category.Status.ENABLE
		);

		List<PdHotCategoryVo> categoryRecords = hotCategoryPage.getRecords();
		if (categoryRecords == null || categoryRecords.isEmpty()) {
			return hotCategoryPage;
		}

		List<Long> categoryIds = categoryRecords.stream()
				.map(PdCategoryListAdminVo::getId)
				.filter(StrUtil::isNotBlank)
				.map(Long::valueOf)
				.toList();

		if (categoryIds.isEmpty()) {
			return hotCategoryPage;
		}

		List<PdHotCategoryProductVo> hotProducts = productCategoryMapper.selectTopProductsByCategoryIds(
				categoryIds,
				sortBy,
				bo.getTopProductLimit(),
				ProductConstant.Category.Status.ENABLE
		);

		Map<Long, List<PdHotCategoryProductVo>> categoryProductMap = hotProducts.stream()
				.collect(Collectors.groupingBy(PdHotCategoryProductVo::getCategoryId));

		for (PdHotCategoryVo categoryVo : categoryRecords) {
			Long categoryId = Long.valueOf(categoryVo.getId());
			categoryVo.setHotProducts(categoryProductMap.getOrDefault(categoryId, Collections.emptyList()));
		}

		return hotCategoryPage;
	}

	/**
	 * 管理员添加商品分类
	 * 
	 * @param bo 商品分类业务类
	 */
	@Override
	public void addProductCategory(PdCategoryBo bo) {
		Long effectiveParentId = normalizeCategoryParentId(bo.getParentId());
		// 校验数据，同一父分类下名称唯一
		boolean exists = productCategoryMapper.existsByNameAndParentId(bo.getName(), effectiveParentId);
		if (exists) {
			throw new BusinessException(BizErrorCodes.CATEGORY_NAME_DUPLICATE,
					ServiceExMessages.CATEGORY_NAME_ALREADY_EXISTS_UNDER_SAME_PARENT);
		}

		// 保存上传的图标文件，获取返回相对路径
		try {
			String webPath = FileUploadUtil.uploadFileReturnWebPath(
					bo.getIconFile(),
					BizConstant.PathParam.ICON_COMPLETE_PATH,
					FileUploadConfig.DEFAULT_ALLOWED_IMAGE_TYPES,
					FileUploadUtil.TIMESTAMP_NAME_GENERATOR);
			// log.info("webPath：{}", webPath);
			bo.setIconPath(webPath);
		} catch (IOException e) {
			log.error("上传商品分类图标失败", e);
			throw new BusinessException(BizErrorCodes.CATEGORY_ICON_UPLOAD_FAILED,
					ServiceExMessages.CATEGORY_ICON_UPLOAD_FAILED);
		}
		ProductCategories entity = new ProductCategories();
		entity.setName(bo.getName());
		entity.setParentId(effectiveParentId);
		entity.setLevel(bo.getLevel());
		entity.setSort(bo.getSort());
		entity.setIcon(bo.getIconPath());
		entity.setStatus(bo.getStatus());

		// 添加到数据库
		int res = productCategoryMapper.insert(entity);
		if (res == 0) {
			log.warn("商品分类添加失败，分类信息: {}", bo);
			throw new BusinessException(BizErrorCodes.CATEGORY_ADD_FAILED,
					ServiceExMessages.CATEGORY_ADD_FAILED);
		}
	}

	/**
	 * 管理员修改指定分类信息
	 * 
	 * @param bo 商品分类修改业务类
	 */
	@Override
	public void modifyProductCategory(PdCategoryModifyBo bo) {
		// 根据id修改商品分类
		// 查询原分类
		ProductCategories original = productCategoryMapper.selectById(bo.getId());
		if (original == null) {
			// 分类未找到
			throw new BusinessException(BizErrorCodes.CATEGORY_NOT_FOUND,
					ServiceExMessages.CATEGORY_NOT_FOUND);
		}
		// 校验数据，其中传入的数据项不为空则保存作更新，为空则不更新
		// 当名称被修改时
		// 名称唯一性校验（排除自身）
		if (bo.getName() != null && !bo.getName().equals(original.getName())) {
			Long effectiveParentId = resolveCategoryParentIdForUniqueness(bo.getParentId(), original.getParentId());
			boolean exists = productCategoryMapper.existsByNameAndParentIdExcludingId(
					bo.getName().trim(), effectiveParentId, bo.getId());
			if (exists) {
				throw new BusinessException(BizErrorCodes.CATEGORY_NAME_EXISTS,
						ServiceExMessages.CATEGORY_NAME_EXISTS);
			}
		}

		// 有图片文件则保存，没有则不做修改
		// 处理图标文件（增量更新）
		String finalIconPath = original.getIcon(); // 默认保留原图标
		if (bo.getIconFile() != null && !bo.getIconFile().isEmpty()) {
			try {
				String webPath = FileUploadUtil.uploadFileReturnWebPath(
						bo.getIconFile(),
						BizConstant.PathParam.ICON_COMPLETE_PATH,
						FileUploadConfig.DEFAULT_ALLOWED_IMAGE_TYPES,
						FileUploadUtil.TIMESTAMP_NAME_GENERATOR);
				finalIconPath = webPath;
				log.info("商品分类图标更新成功，新路径: {}", webPath);
			} catch (IOException e) {
				log.error("上传商品分类图标失败", e);
				throw new BusinessException(BizErrorCodes.CATEGORY_ICON_UPLOAD_FAILED,
						ServiceExMessages.CATEGORY_ICON_UPLOAD_FAILED);
			}
		}

		// UpdateWrapper精准更新
		UpdateWrapper<ProductCategories> updateWrapper = new UpdateWrapper<>();
		updateWrapper.eq(BizConstant.ProductCategory.ID, bo.getId());

		// 仅当 BO 字段非 null 时才更新
		if (bo.getName() != null)
			updateWrapper.set(BizConstant.ProductCategory.NAME,
					bo.getName().trim());

		// parentId 特殊处理：0 表示设为顶级（存为 NULL），null 表示不修改
		if (bo.getParentId() != null) {
			if (bo.getParentId() == BizConstant.ProductCategory.ROOT_PARENT_ID) {
				updateWrapper.set(BizConstant.ProductCategory.PARENT_ID, null); // 顶级分类 -> 存 NULL
			} else {
				// 校验父分类是否存在
				if (bo.getParentId().equals(bo.getId())) {
					// 父类不能是自身
					throw new BusinessException(BizErrorCodes.CATEGORY_INVALID_PARAM,
							ServiceExMessages.INVALID_PARAM);
				}
				if (productCategoryMapper.selectById(bo.getParentId()) == null) {
					// 父类不存在
					throw new BusinessException(BizErrorCodes.CATEGORY_INVALID_PARAM,
							ServiceExMessages.INVALID_PARAM);
				}
				updateWrapper.set(BizConstant.ProductCategory.PARENT_ID, bo.getParentId());
			}
		}

		if (bo.getLevel() != null)
			updateWrapper.set(BizConstant.ProductCategory.LEVEL, bo.getLevel());
		if (bo.getSort() != null)
			updateWrapper.set(BizConstant.ProductCategory.SORT, bo.getSort());

		updateWrapper.set(BizConstant.ProductCategory.ICON, finalIconPath);

		if (bo.getStatus() != null)
			updateWrapper.set(BizConstant.ProductCategory.STATUS, bo.getStatus());
		updateWrapper.set(BizConstant.ProductCategory.UPDATE_TIME, LocalDateTime.now());

		// 全部校验完保存完后更新数据库
		// 执行更新（仅更新 wrapper 中指定的字段）
		int updated = productCategoryMapper.update(null, updateWrapper);
		if (updated == 0) {
			throw new BusinessException(BizErrorCodes.CATEGORY_UPDATE_FAILED,
					ServiceExMessages.CATEGORY_UPDATE_FAILED);
		}

		log.info("商品分类修改成功 | ID: {}, 操作IP: {}", bo.getId(), bo.getIp());
	}

	/**
	 * 商家或管理员添加商品
	 * 
	 * @param bo 新建商品业务类
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void createProduct(ProductCreateBo bo) {
		// 数据校验
		validateProductBo(bo);
		// 保存商品图片文件，并将相对路径存储到实体类

		// 先上传到临时目录，事务提交后确认
		// String mainImageUrl = null;
		// List<String> imagesUrlList = null;
		final AtomicReference<String> mainImageUrlRef = new AtomicReference<>(); // 包装主图URL
		final AtomicReference<List<String>> imagesUrlListRef = new AtomicReference<>(); // 包装多图URL列表

		MultipartFile mainImage = bo.getMainImage();
		List<MultipartFile> images = bo.getImages();
		// 保存商品信息到数据库
		// 保存商品权限信息到数据库
		// 以上失败的会回滚

		try {
			// 上传主图
			if (mainImage == null || mainImage.isEmpty())
				throw new BusinessException(
						BizErrorCodes.PRODUCT_MAIN_IMG_UPLOAD_FAILED,
						ServiceExMessages.PRODUCT_MAIN_IMG_UPLOAD_FAILED);

			String mainImageUrl = FileUploadUtil.uploadFileReturnWebPath(
					mainImage,
					BizConstant.PathParam.IMAGE_COMPLETE_PATH,
					FileUploadConfig.DEFAULT_ALLOWED_IMAGE_TYPES,
					FileUploadUtil.TIMESTAMP_NAME_GENERATOR);
			mainImageUrlRef.set(mainImageUrl); // 赋值到容器中
			bo.setMainImageUrl(mainImageUrl);

			// 上传多图
			if (images == null || images.isEmpty())
				throw new BusinessException(
						BizErrorCodes.PRODUCT_DISPLAY_IMG_UPLOAD_FAILED,
						ServiceExMessages.PRODUCT_DISPLAY_IMG_UPLOAD_FAILED);

			List<String> imagesUrlList = FileUploadUtil.uploadFilesReturnWebPath(
					images,
					BizConstant.PathParam.IMAGE_COMPLETE_PATH,
					FileUploadConfig.DEFAULT_ALLOWED_IMAGE_TYPES,
//					FileUploadUtil.TIMESTAMP_NAME_GENERATOR
					FileUploadUtil.DEFAULT_NAME_GENERATOR
			);
			imagesUrlListRef.set(imagesUrlList); // 赋值到容器中
			bo.setImagesUrl(JSON.toJSONString(imagesUrlList));

			// 构建商品实体（严格匹配你的 Product 实体）
			Product product = new Product();
			product.setName(bo.getName());
			product.setSpuCode(bo.getSpuCode());
			product.setDescription(bo.getDescription());
			product.setPrice(bo.getPrice());
			product.setOriginalPrice(bo.getOriginalPrice());
			product.setStock(bo.getStock());

			// 关联分类（JPA ManyToOne）
			ProductCategories category = productCategoriesRepository.findById(bo.getCategoryId())
					.orElseThrow(() -> new BusinessException(
							BizErrorCodes.CATEGORY_NOT_FOUND,
							ServiceExMessages.CATEGORY_NOT_FOUND
									+ bo.getCategoryId()));
			product.setCategory(category);

			brandService.bindProductBrand(product, bo.getBrandId(), bo.getBrand());
			product.setMainImage(mainImageUrlRef.get()); // 从容器取 mainImage 字段
			product.setImages(JSON.toJSONString(imagesUrlListRef.get())); // 从容器取 JSON 字符串
			product.setStatus(bo.getStatus());
			product.setCreateTime(LocalDateTime.now());
			product.setUpdateTime(LocalDateTime.now());

			// 保存商品
			Product savedProduct = productRepository.save(product);
			Long productId = savedProduct.getId();
			if (productId == null) {
				throw new BusinessException(
						BizErrorCodes.PRODUCT_SAVE_FAILED,
						ServiceExMessages.PRODUCT_SAVE_FAILED);
			}

			// 用 TokenWhitelistService 获取当前用户
			String token = ExtractTokenUtil.extractToken(bo.getRequest());
			// 已通过springSecurity拦截，不需重新检查token
			// if (token == null) {
			// throw new BusinessException("未检测到登录Token，无法分配商品权限");
			// }
			TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
			if (session == null || session.getUserId() == null) {
				throw new BusinessException(
						BizErrorCodes.INVALID_TOKEN_OR_HAS_EXPIRED,
						ServiceExMessages.INVALID_TOKEN_OR_HAS_EXPIRED);
			}
			Long currentUserId = session.getUserId();

			// 默认商品全权限（排除审核）
			Integer permissionType = mapPermissionStrToType(AuthConstant.Permission.MERCHANT_ROOT);

			// 调用ProductManagementService 分配商品权限
			ProductManagementBo permissionBo = new ProductManagementBo();
			permissionBo.setProductId(productId);
			permissionBo.setUserId(currentUserId); // 权限分配给当前登录用户
			permissionBo.setManagementType(permissionType); // 从 Token 获取/默认全权限
			permissionBo.setStatus(
					// 默认启用
					BizConstant.ProductManagement.StatusEnum.ENABLE.getCode());
			permissionBo.setCreateBy(currentUserId); // 创建人 = 当前用户
			permissionBo.setRemark(
					// 默认分配权限
					BizConstant.ProductManagement.AUTO_ALLOC_PERMISSION);
			permissionBo.setRequest(bo.getRequest());

			// 权限分配方法（传递 request）
			productManagementService.assignProductPermission(permissionBo);

			// 事务回调，保证文件原子性
			TxCallbackUtils.afterCompletion(status -> {
				if (status != TransactionSynchronization.STATUS_COMMITTED) {
					log.warn("事务回滚，删除已上传的商品图片");
					// 删除主图
					if (StrUtil.isNotBlank(mainImageUrlRef.get())) {
						FileUploadUtil.deleteFile(mainImageUrlRef.get());
					}
					// 删除多图
					if (imagesUrlListRef.get() != null && !imagesUrlListRef.get().isEmpty()) {
						for (String url : imagesUrlListRef.get()) {
							FileUploadUtil.deleteFile(url);
						}
					}
				}
			});

		} catch (Exception e) {
			// 异常时删除文件
			if (StrUtil.isNotBlank(mainImageUrlRef.get())) {
				FileUploadUtil.deleteFile(mainImageUrlRef.get());
			}
			if (imagesUrlListRef.get() != null && !imagesUrlListRef.get().isEmpty()) {
				for (String url : imagesUrlListRef.get()) {
					FileUploadUtil.deleteFile(url);
				}
			}
			log.error("创建商品失败", e);
			throw e instanceof BusinessException ? (BusinessException) e
					: new BusinessException(
							BizErrorCodes.PRODUCT_CREATE_FAILED,
							ServiceExMessages.PRODUCT_CREATE_FAILED);
		}
	}

	// 修改指定商品信息（需该商品权限或管理员或超级管理员角色）

	/**
	 * 根据ID获取商品信息
	 */
	@Override
	public com.tongxin.smartmall.domain.entity.Product getById(Long productId) {
		try {
			return productRepository.getById(productId);
		} catch (NoSuchElementException e) {
			return null;
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void increaseSales(Long productId, Integer quantity, Long orderId) {
		log.info("开始增加商品销量并减少库存 | 商品ID：{} | 数量：{} | 订单ID：{}", productId, quantity, orderId);

		// 查询商品
		Product product = productRepository.getById(productId);
		if (product == null) {
			throw new BusinessException(
					BizErrorCodes.PRODUCT_NOT_FOUND,
					"商品不存在：" + productId);
		}

		// 检查库存是否足够
		int currentStock = product.getStock() != null ? product.getStock() : 0;
		if (currentStock < quantity) {
			throw new BusinessException(
					BizErrorCodes.PRODUCT_STOCK_INSUFFICIENT,
					"商品库存不足：" + productId + "，当前库存：" + currentStock + "，需要：" + quantity);
		}

		// 增加销量
		long currentSales = product.getSalesVolume() != null ? product.getSalesVolume() : 0;
		product.setSalesVolume(currentSales + quantity);

		// 减少库存
		product.setStock(currentStock - quantity);

		// 保存更新
		productRepository.save(product);

		// 向product_sales表添加记录
		if (orderId != null) {
			ProductSales productSales = new ProductSales();
			productSales.setProduct(product);
			// 查询订单信息
			OrderInfo order = orderInfoRepository.findById(orderId).orElse(null);
			productSales.setOrder(order);
			productSales.setQuantity(quantity);
			productSales.setSaleTime(LocalDateTime.now());
			productSales.setSource((byte) 1); // 1:普通订单 2:活动订单 3:秒杀订单
			productSalesRepository.save(productSales);
			log.info("添加商品销量记录成功 | 商品ID：{} | 数量：{} | 订单ID：{}", productId, quantity, orderId);
		}

		log.info("增加商品销量并减少库存成功 | 商品ID：{} | 新销量：{} | 新库存：{}",
				productId, product.getSalesVolume(), product.getStock());
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void increaseSales(Long productId, Integer quantity) {
		// 调用重载方法，订单ID为null
		increaseSales(productId, quantity, null);
	}

	/**
	 * 修改指定商品信息
	 * 
	 * @param bo 商品修改业务类
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void modifyProduct(ProductModifyBo bo) {
		// 基础参数校验（DTO已处理）
		// if (bo.getId() == null) {
		// throw new BusinessException(BizErrorCodes.PRODUCT_ID_NULL,
		// ServiceExMessages.PRODUCT_ID_NULL);
		// }
		// 获取当前用户信息
		String token = ExtractTokenUtil.extractToken(bo.getRequest());
		TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
		bo.setCurrentUserId(session.getUserId());
		bo.setRoleCodes(session.getRoles());
		// 权限校验
		validateProductModifyPermission(bo);

		// 查询原商品（校验是否存在）
		Product originalProduct = productRepository.findById(bo.getId())
				.orElseThrow(() -> new BusinessException(
						BizErrorCodes.PRODUCT_NOT_FOUND,
						ServiceExMessages.PRODUCT_NOT_FOUND + bo.getId()));

		// 图片处理（增量更新：有新文件则上传，无则保留原路径）
		final AtomicReference<String> newMainImageUrl = new AtomicReference<>(originalProduct.getMainImage());
		final AtomicReference<List<String>> newImagesUrlList = new AtomicReference<>();

		// 解析原多图URL
		if (StrUtil.isNotBlank(originalProduct.getImages())) {
			newImagesUrlList.set(JSON.parseArray(originalProduct.getImages(), String.class));
		}

		try {
			// 处理主图上传（增量更新）
			MultipartFile mainImage = bo.getRequest().getAttribute(Field.Product.MAIN_IMAGE) != null
					? (MultipartFile) bo.getRequest().getAttribute(Field.Product.MAIN_IMAGE)
					: null;
			if (mainImage != null && !mainImage.isEmpty()) {
				String mainImageUrl = FileUploadUtil.uploadFileReturnWebPath(
						mainImage,
						BizConstant.PathParam.IMAGE_COMPLETE_PATH,
						FileUploadConfig.DEFAULT_ALLOWED_IMAGE_TYPES,
						FileUploadUtil.TIMESTAMP_NAME_GENERATOR);
				newMainImageUrl.set(mainImageUrl);
				bo.setMainImageUrl(mainImageUrl);
				log.info("商品[{}]主图更新成功，新路径：{}", bo.getId(), mainImageUrl);
			}

			// 处理多图上传（增量更新）
			List<MultipartFile> images = bo.getRequest().getAttribute(Field.Product.IMAGES) != null
					? (List<MultipartFile>) bo.getRequest().getAttribute(Field.Product.IMAGES)
					: null;
			if (images != null && !images.isEmpty()) {
				List<String> imagesUrlList = FileUploadUtil.uploadFilesReturnWebPath(
						images,
						BizConstant.PathParam.IMAGE_COMPLETE_PATH,
						FileUploadConfig.DEFAULT_ALLOWED_IMAGE_TYPES,
						FileUploadUtil.DEFAULT_NAME_GENERATOR);
				newImagesUrlList.set(imagesUrlList);
				bo.setImagesUrl(JSON.toJSONString(imagesUrlList));
				log.info("商品[{}]多图更新成功，共上传{}张", bo.getId(), imagesUrlList.size());
			}

			// 增量更新商品信息
			Product productToUpdate = new Product();
			BeanUtils.copyProperties(originalProduct, productToUpdate); // 复制原信息
			DTOProductModifyBoConverter.instance.updateProductFromBo(bo, productToUpdate); // 覆盖非null字段

			// 分类关联更新
			if (bo.getCategoryId() != null) {
				ProductCategories category = productCategoriesRepository.findById(bo.getCategoryId())
						.orElseThrow(() -> new BusinessException(
								BizErrorCodes.CATEGORY_NOT_FOUND,
								ServiceExMessages.CATEGORY_NOT_FOUND + bo.getCategoryId()));
				productToUpdate.setCategory(category);
			}

			if (bo.getBrandId() != null || (bo.getBrand() != null && !bo.getBrand().isBlank())) {
				brandService.bindProductBrand(productToUpdate, bo.getBrandId(), bo.getBrand());
			}

			// 图片路径更新
			productToUpdate.setMainImage(newMainImageUrl.get());
			productToUpdate.setImages(JSON.toJSONString(newImagesUrlList.get()));
			productToUpdate.setUpdateTime(LocalDateTime.now());

			// 执行更新
			productRepository.save(productToUpdate);
			log.info("商品[{}]修改成功，操作人：{}，IP：{}", bo.getId(), bo.getCurrentUserId(), bo.getIp());

			// 事务回调：失败则删除已上传图片
			TxCallbackUtils.afterCompletion(status -> {
				if (status != TransactionSynchronization.STATUS_COMMITTED) {
					log.warn("商品修改事务回滚，删除已上传图片 | 商品ID：{}", bo.getId());
					// 删除新上传的主图
					if (!newMainImageUrl.get().equals(originalProduct.getMainImage())) {
						FileUploadUtil.deleteFile(newMainImageUrl.get());
					}
					// 删除新上传的多图
					if (newImagesUrlList.get() != null && !newImagesUrlList.get()
							.equals(JSON.parseArray(originalProduct.getImages(), String.class))) {
						newImagesUrlList.get().forEach(FileUploadUtil::deleteFile);
					}
				}
			});

		} catch (Exception e) {
			// 异常时删除已上传的新图片
			if (newMainImageUrl.get() != null && !newMainImageUrl.get().equals(originalProduct.getMainImage())) {
				FileUploadUtil.deleteFile(newMainImageUrl.get());
			}
			if (newImagesUrlList.get() != null
					&& !newImagesUrlList.get().equals(JSON.parseArray(originalProduct.getImages(), String.class))) {
				newImagesUrlList.get().forEach(FileUploadUtil::deleteFile);
			}
			log.error("修改商品[{}]失败", bo.getId(), e);
			throw e instanceof BusinessException ? (BusinessException) e
					: new BusinessException(BizErrorCodes.PRODUCT_UPDATE_FAILED,
							ServiceExMessages.PRODUCT_UPDATE_FAILED);
		}
	}

	// 商品bo类信息校验方法（暂不处理）
	private void validateProductBo(ProductCreateBo bo) {
		// 基础信息校验
		// if (StrUtil.isBlank(bo.getName())) {
		// throw new BusinessException("商品名称不能为空");
		// }
		// if (StrUtil.isBlank(bo.getSpuCode())) {
		// throw new BusinessException("SPU编码不能为空");
		// }
		// // 校验SPU编码唯一性
		// if (productRepository.existsBySpuCode(bo.getSpuCode())) {
		// throw new BusinessException("SPU编码已存在：" + bo.getSpuCode());
		// }
		//
		// // 价格校验
		// if (bo.getPrice() == null || bo.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
		// throw new BusinessException("商品售价必须大于0");
		// }
		// if (bo.getOriginalPrice() != null &&
		// bo.getOriginalPrice().compareTo(BigDecimal.ZERO) < 0) {
		// throw new BusinessException("商品原价不能为负数");
		// }
		//
		// // 库存校验
		// if (bo.getStock() == null || bo.getStock() < 0) {
		// throw new BusinessException("库存数量不能为负数");
		// }
		//
		// // 分类校验
		// if (bo.getCategoryId() == null) {
		// throw new BusinessException("商品分类ID不能为空");
		// }
		// if (!productCategoriesRepository.existsByIdAndStatus(bo.getCategoryId(),
		// (byte) 1)) {
		// throw new BusinessException("商品分类不存在或已禁用：" + bo.getCategoryId());
		// }
		//
		// // 图片校验
		// if (bo.getMainImage() != null && bo.getMainImage().getSize() > 10 * 1024 *
		// 1024) {
		// throw new BusinessException("主图大小不能超过10MB");
		// }
		// if (bo.getImages() != null) {
		// for (MultipartFile file : bo.getImages()) {
		// if (file.getSize() > 5 * 1024 * 1024) {
		// throw new BusinessException("商品多图单张大小不能超过5MB");
		// }
		// }
		// }
	}

	/**
	 * 商品修改权限校验
	 * 
	 * @param bo 商品修改BO
	 */
	private void validateProductModifyPermission(ProductModifyBo bo) {
		// 超级管理员/管理员：放行

		// 普通用户：校验product_management表的修改权限
		boolean hasPermission = productManagementService.checkUserProductPermission(
				bo.getCurrentUserId(),
				bo.getId(),
				BizConstant.ProductManagement.ManagementTypeEnum.ONLY_EDIT.getCode());

		if (!hasPermission) {
			throw new BusinessException(
					BizErrorCodes.PRODUCT_PERMISSION_DENIED,
					ServiceExMessages.PRODUCT_PERMISSION_DENIED);
		}
		log.info("普通用户权限校验通过 | 用户ID：{}，商品ID：{}", bo.getCurrentUserId(), bo.getId());
	}

	/**
	 * 权限字符串映射为数字类型
	 */
	private Integer mapPermissionStrToType(List<String> userPermissions) {
		// 全权限（1）：包含创建+编辑+删除+上下架
		boolean hasFull = userPermissions.contains(AuthConstant.Permission.PRODUCT_CREATE)
				&& userPermissions.contains(AuthConstant.Permission.PRODUCT_UPDATE)
				&& userPermissions.contains(AuthConstant.Permission.PRODUCT_DELETE)
				&& userPermissions.contains(AuthConstant.Permission.PRODUCT_SHELF);
		if (hasFull) {
			return BizConstant.ProductManagement.ManagementTypeEnum.FULL_AUTHORITY.getCode();
		}

		// 仅编辑（2）：创建+编辑
		boolean hasEdit = userPermissions.contains(AuthConstant.Permission.PRODUCT_CREATE)
				&& userPermissions.contains(AuthConstant.Permission.PRODUCT_UPDATE);
		if (hasEdit) {
			return BizConstant.ProductManagement.ManagementTypeEnum.ONLY_EDIT.getCode();
		}

		// 仅上下架（4）
		boolean hasShelf = userPermissions.contains(AuthConstant.Permission.PRODUCT_SHELF);
		if (hasShelf) {
			return BizConstant.ProductManagement.ManagementTypeEnum.ONLY_SHELF.getCode();
		}

		// 默认仅查看（3）
		return BizConstant.ProductManagement.ManagementTypeEnum.ONLY_VIEW.getCode();
	}

	@Override
	public Integer getSalesCount(Long productId) {
		// 使用ProductSalesRepository查询商品销量总和
		return productSalesRepository.findByProductId(productId)
				.stream()
				.mapToInt(ProductSales::getQuantity)
				.sum();
	}

	/** API 中 0 表示顶级，落库为 NULL */
	private static Long normalizeCategoryParentId(Long parentId) {
		if (parentId == null || parentId == 0L) {
			return null;
		}
		return parentId;
	}

	/** 修改分类时：未传 parentId 则用原父级；传了则按 API 规则规范化 */
	private static Long resolveCategoryParentIdForUniqueness(Long requestParentId, Long originalParentId) {
		if (requestParentId != null) {
			return normalizeCategoryParentId(requestParentId);
		}
		return normalizeCategoryParentId(originalParentId);
	}

}
