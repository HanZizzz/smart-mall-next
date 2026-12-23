package com.tongxin.smartmall.domain.dto.merchant;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MerchantProductCustomerListDTO {
//	@NotNull(message = ValidationMessages.PRODUCT_ID_IS_NULL)
	@Schema(description = "商品ID")
	private Long productId;

	@Schema(description = "关键词（客户名/邮箱/手机号）")
	private String keyword;

	@Schema(description = "客户状态（0-禁用，1-启用）")
	private Byte status;

	@Schema(description = "注册开始时间")
	private LocalDateTime joinStartTime;

	@Schema(description = "注册结束时间")
	private LocalDateTime joinEndTime;

	@Schema(description = "页码（默认1）")
	@NotNull(message = ValidationMessages.PAGE_NUM_IS_NULL)
	@Min(value = 1, message = ValidationMessages.PAGE_NUM_INVALID)
	private Integer pageNum = 1;

	@Schema(description = "每页大小（默认10）")
	@NotNull(message = ValidationMessages.PAGE_SIZE_IS_NULL)
	@Min(value = 1, message = ValidationMessages.PAGE_SIZE_INVALID)
	private Integer pageSize = 10;
}
