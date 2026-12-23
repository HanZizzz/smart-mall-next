package com.tongxin.smartmall.domain.dto.product;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Title: ProductCategoryDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto
 * @Date: 2026/2/6 15:37
 * @Description: 商品分类DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PdCategoryDTO {
	@NotBlank(message = ValidationMessages.CATEGORY_NAME_IS_EMPTY)
	@NotNull(message = ValidationMessages.CATEGORY_NAME_IS_NULL)
	private String name;
	private Long parentId = 0L;

	private Byte level = 1;
	private Integer sort = 0;
	private MultipartFile iconFile;
	private Byte status = 1;
}
