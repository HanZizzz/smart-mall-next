package com.tongxin.smartmall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tongxin.smartmall.domain.bo.product.*;
import com.tongxin.smartmall.domain.vo.product.PdHotCategoryVo;
import com.tongxin.smartmall.domain.vo.product.PdCategoryListAdminVo;
import com.tongxin.smartmall.domain.vo.product.PdCategoryTreeAdminVo;

/**
 * @Title: ProductService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/2/6 17:11
 * @Description: 商品分类服务
 */
public interface ProductService {

	/**
	 * 管理员获取商品分类列表，默认
	 * @param bo 商品分类业务类
	 * @return 商品分类分页查询结果
	 */
	IPage<PdCategoryListAdminVo> getProductCategoryList(PdCategoryListBo bo);

	/**
	 * 管理员获取商品分类列表，按父id聚合
	 * @param bo 商品分类业务类
	 * @return 商品分类分页查询结果
	 */
	IPage<PdCategoryTreeAdminVo> getProductCategoryTree(PdCategoryListBo bo);

	/**
	 * 热门商品分类分页查询
	 * @param bo 热门分类查询业务类
	 * @return 热门分类分页结果
	 */
	IPage<PdHotCategoryVo> getHotProductCategory(PdHotCategoryBo bo);

	/**
	 * 管理员添加商品分类
	 * @param bo 商品分类业务类
	 */
	void addProductCategory(PdCategoryBo bo);


	/**
	 * 管理员修改商品分类
	 * @param bo 商品分类修改业务类
	 */
	void modifyProductCategory(PdCategoryModifyBo bo);



	/**
	 * 新建商品
	 * @param bo 新建商品业务类
	 */
	void createProduct(ProductCreateBo bo);

	/**
	 * 修改商品信息（需管理员权限或商家权限）
	 * @param bo 商品修改业务类
	 */
	void modifyProduct(ProductModifyBo bo);
	
	/**
	 * 根据ID获取商品信息
	 */
	com.tongxin.smartmall.domain.entity.Product getById(Long productId);

	/**
	 * 增加商品销量
	 *
	 * @param productId 商品ID
	 * @param quantity  数量
	 */
	void increaseSales(Long productId, Integer quantity);

	/**
	 * 增加商品销量，并在product_sales表中添加记录
	 *
	 * @param productId 商品ID
	 * @param quantity  数量
	 * @param orderId   订单ID
	 */
	void increaseSales(Long productId, Integer quantity, Long orderId);

	/**
	 * 查询商品销量
	 *
	 * @param productId 商品ID
	 * @return 商品销量
	 */
	Integer getSalesCount(Long productId);
}
