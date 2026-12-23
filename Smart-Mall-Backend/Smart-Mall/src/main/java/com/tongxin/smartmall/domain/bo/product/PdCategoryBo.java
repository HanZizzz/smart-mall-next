package com.tongxin.smartmall.domain.bo.product;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

/**
 * @Title: PdCategoryBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo
 * @Date: 2026/2/6 15:37
 * @Description: 商品分类Bo
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PdCategoryBo {
	@NotBlank(message = ValidationMessages.CATEGORY_NAME_IS_EMPTY)
	@NotNull(message = ValidationMessages.CATEGORY_NAME_IS_NULL)
	private String name;
	private Long parentId = 0L;

	private Byte level = 1;
	private Integer sort = 0;
	private MultipartFile iconFile;// 图标文件
	private String iconPath;// 图标路径
	private Byte status = 1;
	private String ip;

	private LocalDateTime createTime;
	private LocalDateTime updateTime;
}
