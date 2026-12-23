package com.tongxin.smartmall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tongxin.smartmall.domain.bo.product.PdViewAdminBo;
import com.tongxin.smartmall.domain.bo.product.ProductViewDetailBo;
import com.tongxin.smartmall.domain.bo.product.ProductViewUserBo;
import com.tongxin.smartmall.domain.dto.product.PdViewUserDTO;
import com.tongxin.smartmall.domain.vo.product.ProductAdminVo;
import com.tongxin.smartmall.domain.vo.product.ProductUserVo;
import com.tongxin.smartmall.domain.vo.product.ProductDetailViewVo;

/**
 * @Title: ProductUserService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/2/10 11:23
 * @Description: 商品用户端服务
 */
public interface ProductUserService {

	/**
	 * 通用商品列表分页查询（多条件筛选）
	 * @param bo 业务类bo
	 * @return 分页VO结果
	 */
	public IPage<ProductUserVo> pageProductList(ProductViewUserBo bo);

	/**
	 * 指定分类商品分页查询（精准匹配分类名称）
	 * @param categoryName 分类名称（必传）
	 * @param bo 其他筛选条件+分页参数
	 * @return 分页VO结果
	 */
	public IPage<ProductUserVo> pageProductByCategoryName(String categoryName, ProductViewUserBo bo);

	/**
	 * 分页参数校验
	 */
	public void validatePageParam(PdViewUserDTO dto);

	/**
	 * 多条件分页查询商品（管理员）
	 * @param bo 筛选条件BO
	 * @return 分页VO结果
	 */
	IPage<ProductAdminVo> pageProductAdminList(PdViewAdminBo bo);

	/**
	 * 通过商品ID查看商品详情
	 * @param bo 商品详情查询业务对象
	 * @return 商品详情VO
	 */
	ProductDetailViewVo getProductById(ProductViewDetailBo bo);
}
