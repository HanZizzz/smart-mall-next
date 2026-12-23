package com.tongxin.smartmall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tongxin.smartmall.common.constants.*;
import com.tongxin.smartmall.domain.bo.product.PdViewAdminBo;
import com.tongxin.smartmall.domain.bo.product.ProductViewUserBo;
import com.tongxin.smartmall.domain.bo.product.ProductViewDetailBo;
import com.tongxin.smartmall.domain.converter.product.BoProductConverter;
import com.tongxin.smartmall.domain.converter.product.DTOPdAdminProductBoConverter;
import com.tongxin.smartmall.domain.dto.product.PdViewUserDTO;
import com.tongxin.smartmall.domain.entity.Product;
import com.tongxin.smartmall.domain.vo.product.ProductAdminVo;
import com.tongxin.smartmall.domain.vo.product.ProductUserVo;
import com.tongxin.smartmall.domain.vo.product.ProductDetailViewVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.mapper.productMapper.ProductAdminMapper;
import com.tongxin.smartmall.mapper.productMapper.ProductMapper;
import com.tongxin.smartmall.service.ProductUserService;
import com.tongxin.smartmall.service.UserBehaviorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.List;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Title: ProductUserServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/2/10 11:24
 * @Description: 商品用户端服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductUserServiceImpl implements ProductUserService {

	@Autowired
	private ProductMapper productMapper;

	@Autowired
	private ProductAdminMapper productAdminMapper;

	@Autowired
	private UserBehaviorService userBehaviorService;

	/**
	 * 通用商品列表分页查询（多条件筛选）
	 * @param bo 业务类bo
	 * @return 分页VO结果
	 */
	@Override
	public IPage<ProductUserVo> pageProductList(ProductViewUserBo bo) {
		// 构建分页对象
		Page<Product> page = new Page<>(bo.getPageNum(), bo.getPageSize());
//		log.warn("bo.price 类型:{}", bo.getPrice().getClass());
//		log.warn("参数：{} {}", bo.getMinPrice(), bo.getMaxPrice());
		// 调用Mapper的纯参数方法
		IPage<Product> productPage = productMapper.selectProductPageWithCondition(
				page,
				bo.getName(),
				bo.getDescription(),
				bo.getPrice(),			// ±20%查询
				bo.getMinPrice(),       // 最低价
				bo.getMaxPrice(),		// 最高价
				bo.getBrand(),
				bo.getCategoryName()
		);

		// 转换结果
		List<ProductUserVo> voList = BoProductConverter.instance.entityToVoList(productPage.getRecords());
		Page<ProductUserVo> voPage = new Page<>();
		voPage.setRecords(voList);
		voPage.setTotal(productPage.getTotal());
		voPage.setPages(productPage.getPages());
		voPage.setCurrent(productPage.getCurrent());
		voPage.setSize(productPage.getSize());

		log.info("通用商品分页查询成功：页码={}, 页大小={}, 总条数={}, 筛选条件={}",
				bo.getPageNum(), bo.getPageSize(), productPage.getTotal(), bo);
		return voPage;
	}

	/**
	 * 管理员查询指定商品信息
	 * @param bo 筛选条件BO
	 * @return
	 */
	@Override
	public IPage<ProductAdminVo> pageProductAdminList(PdViewAdminBo bo) {
		// 构建分页对象
		Page<Map<String, Object>> page = new Page<>(bo.getPageNum(), bo.getPageSize());

		// 调用Mapper查询
		IPage<Map<String, Object>> productMapPage = productAdminMapper.selectProductAdminPage(page, bo);
		log.info("管理员商品查询成功：页码={}, 页大小={}, 总条数={}, 筛选条件={}",
				bo.getPageNum(), bo.getPageSize(), productMapPage.getTotal(), bo);

		// 封装Map到ProductAdminVo
		List<ProductAdminVo> voList = productMapPage.getRecords().stream().map(map -> {
			ProductAdminVo vo = new ProductAdminVo();
			try {
				// 映射字段
				org.springframework.beans.BeanWrapper wrapper = new org.springframework.beans.BeanWrapperImpl(vo);
				map.forEach((key, value) -> {
					if (value != null) {
						// 处理特殊类型转换
						Object targetValue = switch (key) {
							case Field.Product.PRICE, Field.Product.ORIGINAL_PRICE -> new BigDecimal(value.toString());
							case Field.Product.ID, Field.Product.STOCK ->
									Long.parseLong(value.toString());
							case Field.Product.CREATE_TIME, Field.Product.UPDATE_TIME ->
									value instanceof LocalDateTime ? value : LocalDateTime.parse(value.toString());
							// 其他特殊类型可在此扩展
							default -> value;
						};
						wrapper.setPropertyValue(key, targetValue);
					}
				});
				// 单独处理创建人
				vo.setCreateByName(map.get(Field.Bo.CREATE_BY_NAME) != null
						? map.get(Field.Bo.CREATE_BY_NAME).toString()
						: BizConstant.Product.UNKNOWN);
			} catch (Exception e) {
				log.error("Map转ProductAdminVo失败：{}", map, e);
				throw new RuntimeException(
						ServiceExMessages.DATA_CONVERSION_FAILED,
						e);
			}
			return vo;
		}).collect(Collectors.toList());

		// 构建VO分页结果
		IPage<ProductAdminVo> resultPage = new Page<>(
				productMapPage.getCurrent(),
				productMapPage.getSize(),
				productMapPage.getTotal()
		);
		resultPage.setRecords(voList);

		return resultPage;
	}

	/**
	 * 指定分类商品分页查询（精准匹配分类名称）
	 * @param categoryName 分类名称（必传）
	 * @param bo 其他筛选条件+分页参数
	 * @return 分页VO结果
	 */
	@Override
	public IPage<ProductUserVo> pageProductByCategoryName(String categoryName, ProductViewUserBo bo) {
		if (!StringUtils.hasText(categoryName)) {
			throw new BusinessException(BizErrorCodes.CATEGORY_NAME_IS_NULL, ValidationMessages.CATEGORY_NAME_IS_NULL);
		}

		Page<Product> page = new Page<>(bo.getPageNum(), bo.getPageSize());
		// 调用Mapper的纯参数方法
		IPage<Product> productPage = productMapper.selectProductPageByCategoryName(
				page,
				categoryName,
				bo.getName(),
				bo.getDescription(),
				bo.getPrice(),			// ±20%查询
				bo.getMinPrice(),       // 最低价
				bo.getMaxPrice(),		// 最高价
				bo.getBrand()
		);

		List<ProductUserVo> voList = BoProductConverter.instance.entityToVoList(productPage.getRecords());
		Page<ProductUserVo> voPage = new Page<>();
		voPage.setRecords(voList);
		voPage.setTotal(productPage.getTotal());
		voPage.setPages(productPage.getPages());
		voPage.setCurrent(productPage.getCurrent());
		voPage.setSize(productPage.getSize());

		log.info("指定分类商品分页查询成功：分类={}, 页码={}, 页大小={}, 总条数={}",
				categoryName, bo.getPageNum(), bo.getPageSize(), productPage.getTotal());
		return voPage;
	}

	/**
	 * 分页参数校验
	 */
	@Override
	public void validatePageParam(PdViewUserDTO dto) {
//		if (dto.getPageNum() == null || dto.getPageNum() < ProductConstant.Product.MIN_PAGE_NUM) {
//			throw new BusinessException(ValidationMessages.PAGE_NUM_INVALID);
//		}
//		if (dto.getPageSize() == null || dto.getPageSize() < ProductConstant.Product.MIN_PAGE_SIZE) {
//			throw new BusinessException(BizErrorCodes.PAGE_SIZE_INVALID,
//					ServiceExMessages.PAGE_SIZE_INVALID
//					);
//		}
		// 限制最大页大小，防止查全表
//		if (dto.getPageSize() > ProductConstant.Product.MAX_PAGE_SIZE) {
//			throw new BusinessException(ValidationMessages.PAGE_SIZE_EXCEED_MAX);
//		}

		// 价格参数校验
		BigDecimal minPrice = dto.getMinPrice();
		BigDecimal maxPrice = dto.getMaxPrice();
		BigDecimal price = dto.getPrice();

		// 自定义区间：minPrice > maxPrice 抛异常
		if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
			throw new BusinessException(BizErrorCodes.PRICE_RANGE_INVALID,
					ServiceExMessages.PRICE_RANGE_INVALID);
		}

		// 同时传price和min/max：提示冲突
		if (price != null && (minPrice != null || maxPrice != null)) {
			throw new BusinessException(BizErrorCodes.PRICE_PARAM_CONFLICT,
					ServiceExMessages.PRICE_PARAM_CONFLICT);
		}
	}

	/**
	 * 构建动态查询条件（精准匹配，避免笛卡尔积）
	 */
	private LambdaQueryWrapper<Product> buildQueryWrapper(ProductViewUserBo bo) {
		LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();

		// 商品名称：模糊查询
		if (StringUtils.hasText(bo.getName())) {
			wrapper.like(Product::getName, bo.getName());
		}

		// 商品描述：模糊查询
		if (StringUtils.hasText(bo.getDescription())) {
			wrapper.like(Product::getDescription, bo.getDescription());
		}

		// 价格：精准匹配（如需区间可扩展为ge/le）
		if (bo.getPrice() != null && bo.getPrice().compareTo(BigDecimal.ZERO) > 0) {
			wrapper.eq(Product::getPrice, bo.getPrice());
		}

		// 品牌：模糊查询
		if (StringUtils.hasText(bo.getBrand())) {
			wrapper.like(Product::getBrand, bo.getBrand());
		}

		// 分类名称查询（关联product_categories表）
//		if (StringUtils.hasText(bo.getCategoryName())) {
//			// apply拼接联表条件：通过category_id关联分类表，模糊匹配分类名称
//			// 注意：${ew.paramAlias}是MyBatis-Plus的参数别名，避免SQL注入
//			wrapper.apply("EXISTS (SELECT 1 FROM product_categories c WHERE c.id = ${ew.paramAlias}.category_id AND c.name LIKE CONCAT('%', {0}, '%'))", bo.getCategoryName());
//		}

		// 商品状态：默认只查上架商品（用户端不可见下架商品）
		wrapper.eq(Product::getStatus, BizConstant.Product.STATUS_ENABLE);

		// 排序：默认按创建时间降序
		wrapper.orderByDesc(Product::getCreateTime);

		return wrapper;
	}

	/**
	 * 通过商品ID获取商品详情
	 * @param bo 商品详情查询业务对象，包含商品ID和IP
	 * @return 商品详情VO
	 */
	@Override
	public ProductDetailViewVo getProductById(ProductViewDetailBo bo) {
		// 参数校验
		if (bo.getProductId() == null) {
			throw new BusinessException("商品ID不能为空");
		}

		// 通过商品ID查询商品详情
		Product product = productMapper.selectProductById(bo.getProductId());
		
		if (product == null) {
			log.warn("商品不存在或已下架，商品ID：{}", bo.getProductId());
			throw new BusinessException("商品不存在或已下架");
		}

		// 转换为VO对象
		ProductDetailViewVo vo = new ProductDetailViewVo();
		vo.setId(product.getId());
		vo.setName(product.getName());
		vo.setSpuCode(product.getSpuCode());
		vo.setDescription(product.getDescription());
		vo.setPrice(product.getPrice());
		vo.setOriginalPrice(product.getOriginalPrice());
		vo.setCategoryName(product.getCategory() != null ? product.getCategory().getName() : null);
		vo.setBrand(product.getBrand());
		vo.setMainImage(product.getMainImage());
		vo.setVideoUrl(product.getVideoUrl());
		
		// 处理images字段（JSON字符串转List）
		if (product.getImages() != null && !product.getImages().isEmpty()) {
			try {
				com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
				vo.setImages(objectMapper.readValue(product.getImages(), java.util.List.class));
			} catch (Exception e) {
				log.error("解析商品图片JSON失败：{}", product.getImages(), e);
				vo.setImages(java.util.List.of());
			}
		} else {
			vo.setImages(java.util.List.of());
		}
		
		vo.setStock(product.getStock() != null ? product.getStock() : 0L);
		vo.setSalesVolume(product.getSalesVolume() != null ? product.getSalesVolume() : 0L);
		vo.setStatus(product.getStatus() != null ? String.valueOf(product.getStatus()) : "0");
		vo.setCreateTime(product.getCreateTime());
		vo.setUpdateTime(product.getUpdateTime());

		log.info("商品详情查询成功，商品ID：{}，IP：{}", bo.getProductId(), bo.getIp());

		// 记录用户浏览行为（异步）
		if (bo.getUserId() != null) {
			try {
				userBehaviorService.recordBehavior(
						bo.getUserId(),
						bo.getProductId(),
						BehaviourConst.Type.Browse.OPERATION,
						BehaviourConst.Type.Browse.SCORE
				);
				log.debug("记录用户浏览行为，用户ID：{}，商品ID：{}", bo.getUserId(), bo.getProductId());
			} catch (Exception e) {
				log.error("记录用户浏览行为失败，用户ID：{}，商品ID：{}", bo.getUserId(), bo.getProductId(), e);
			}
		}

		return vo;
	}
}