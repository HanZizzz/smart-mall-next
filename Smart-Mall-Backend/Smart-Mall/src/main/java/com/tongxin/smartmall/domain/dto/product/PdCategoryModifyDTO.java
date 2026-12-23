package com.tongxin.smartmall.domain.dto.product;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Title: PdCategoryModifyDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto
 * @Date: 2026/2/8 14:43
 * @Description: 商品分类修改DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PdCategoryModifyDTO {
	@NotNull(message = ValidationMessages.ID_REQUIRED)
	private Long id;
	private String name;
	private Long parentId;

	private Byte level;
	private Integer sort;
	private MultipartFile iconFile;
	private Byte status;
}
