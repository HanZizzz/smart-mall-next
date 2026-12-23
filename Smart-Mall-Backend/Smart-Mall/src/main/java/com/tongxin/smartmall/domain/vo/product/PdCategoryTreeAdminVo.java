package com.tongxin.smartmall.domain.vo.product;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * @Title: PdCategoryTreeAdminVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.product
 * @Date: 2026/2/8 22:24
 * @Description: 商品分类树形 VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PdCategoryTreeAdminVo extends PdCategoryListAdminVo {
	private List<PdCategoryTreeAdminVo> children = new ArrayList<>();

	// 添加是否叶子节点标识（前端优化）
	@JSONField(serialize = false) // 仅内部使用，不返回前端
	private boolean isLeaf;
}
