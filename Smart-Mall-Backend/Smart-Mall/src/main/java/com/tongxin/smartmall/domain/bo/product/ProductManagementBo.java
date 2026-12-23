package com.tongxin.smartmall.domain.bo.product;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: ProductManagementBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.product
 * @Date: 2026/2/9 16:34
 * @Description: 商品管理业务类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductManagementBo {
	private Long userId;          // 关联用户ID
	private Long productId;       // 关联商品ID
	private Integer managementType; // 权限类型（1-4）
	private Integer status;       // 权限状态（0/1）
	private Long createBy;        // 创建人ID
	private String remark;        // 备注
	private String ip;
	private HttpServletRequest request;
}
