package com.tongxin.smartmall.domain.vo.brand;

import lombok.Data;

@Data
public class BrandVo {
	private Long id;
	private String brandCode;
	private String name;
	private String logo;
	private String description;
	private Integer sort;
	private Byte status;
}
