package com.tongxin.smartmall.domain.bo.merchant;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MerchantProductListBo {
	private Long userId;

	@NotNull(message = ValidationMessages.PAGE_NUM_IS_NULL)
	@Min(value = 1, message = ValidationMessages.PAGE_NUM_INVALID)
	private Integer pageNum = 1;

	@NotNull(message = ValidationMessages.PAGE_SIZE_IS_NULL)
	@Min(value = 1, message = ValidationMessages.PAGE_SIZE_INVALID)
	private Integer pageSize = 10;

	private String ip;
}
