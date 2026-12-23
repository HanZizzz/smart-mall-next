package com.tongxin.smartmall.domain.dto.mail;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: NewsletterSubscribeDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.mail
 * @Date: 2026/4/20
 * @Description: 邮件订阅请求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "邮件订阅请求DTO")
public class NewsletterSubscribeDTO {
	@NotBlank(message = ValidationMessages.NEWSLETTER_EMAIL_IS_EMPTY)
	@Email(message = ValidationMessages.EMAIL_INVALID)
	@Schema(description = "订阅邮箱", example = "user@example.com")
	private String email;
}
