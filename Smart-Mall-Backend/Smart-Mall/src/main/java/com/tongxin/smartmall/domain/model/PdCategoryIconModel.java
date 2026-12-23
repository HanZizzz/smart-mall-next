package com.tongxin.smartmall.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Title: PdCategoryIconModel
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.model
 * @Date: 2026/2/6 23:36
 * @Description: 商品分类图标模型类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PdCategoryIconModel {
	// icon图标文件
	MultipartFile iconFile;
	// 文件路径
	String uploadPath;
}
