package com.tongxin.smartmall.domain.vo.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: PdCategoryListAdminVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo
 * @Date: 2026/2/6 16:20
 * @Description: 商品分类视图类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PdCategoryListAdminVo {
	private String id;// Long类型的id被json序列化成number之后会有精度溢出，只能用字符串

	private String name;

	private Long parentId;
	private String parentName;// 父级分类名

	private Byte level;
	private Integer sort;
	private String icon;
	private Byte status;

	private LocalDateTime createTime;
	private LocalDateTime updateTime;
}
