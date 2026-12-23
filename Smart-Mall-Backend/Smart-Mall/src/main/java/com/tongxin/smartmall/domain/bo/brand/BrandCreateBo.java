package com.tongxin.smartmall.domain.bo.brand;

import lombok.Data;

@Data
public class BrandCreateBo {
	private String brandCode;
	private String name;
	private String logo;
	private String description;
	private Integer sort;
}
