package com.tongxin.smartmall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tongxin.smartmall.domain.bo.merchant.MerchantProductCustomerListBo;
import com.tongxin.smartmall.domain.bo.merchant.MerchantProductDetailBo;
import com.tongxin.smartmall.domain.bo.merchant.MerchantProductListBo;
import com.tongxin.smartmall.domain.bo.product.ProductManagementBo;
import com.tongxin.smartmall.domain.vo.merchant.MerchantProductCustomerVo;
import com.tongxin.smartmall.domain.vo.product.ProductDetailViewVo;
import com.tongxin.smartmall.domain.vo.product.ProductAdminVo;

import java.util.List;

/**
 * @Title: ProductManagementService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/2/9 16:53
 * @Description: 商品管理服务
 */
public interface ProductManagementService {
	/**
	 * 分配商品管理权限（新增/更新，避免唯一约束冲突）
	 */
	void assignProductPermission(ProductManagementBo bo);

	/**
	 * 校验用户是否有指定商品的指定权限
	 * @param userId 用户ID
	 * @param productId 商品ID
	 * @param requiredType 要求的权限类型（如 1=全权限、3=仅查看）
	 * @return true=有权限，false=无权限
	 */
	boolean checkUserProductPermission(Long userId, Long productId, Integer requiredType);

	/**
	 * 校验用户是否有指定商品的管理权限
	 * @param userId 用户ID
	 * @param productId 商品ID
	 * @param status 权限状态（1-有效）
	 * @return true=有权限，false=无权限
	 */
	boolean checkProductManagementPermission(Long userId, Long productId, Integer status);


	/**
	 * 查询用户可管理的商品ID列表（仅启用状态）
	 */
	List<Long> getManageableProductIds(Long userId);

	/**
	 * 修改权限状态（启用/禁用）
	 */
	void updatePermissionStatus(Long id, Integer status);

	/**
	 * 修改权限类型（如从「仅查看」改为「全权限」）
	 */
	void updatePermissionType(Long userId, Long productId, Integer newType);

	/**
	 * 分页查询当前用户有权限管理的商品列表（基于product_management）
	 */
	IPage<ProductAdminVo> pageManageableProductList(MerchantProductListBo bo);

	/**
	 * 分页查询指定商品客户列表（需该商品权限）
	 */
	IPage<MerchantProductCustomerVo> pageProductCustomers(MerchantProductCustomerListBo bo);

	/**
	 * 查询商家可见的指定商品详情
	 */
	ProductDetailViewVo getMerchantProductDetail(MerchantProductDetailBo bo);
}
