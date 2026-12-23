package com.tongxin.smartmall.domain.vo.product;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * @Title: PdHotCategoryVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.product
 * @Date: 2026/4/20
 * @Description: 热门商品分类卡片VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PdHotCategoryVo extends PdCategoryListAdminVo {
	private Long productCount;
	private List<PdHotCategoryProductVo> hotProducts = new ArrayList<>();
}
