package com.tongxin.smartmall.domain.bo.mail;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: NewsletterSubscribeBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.mail
 * @Date: 2026/4/20
 * @Description: 邮件订阅业务BO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewsletterSubscribeBo {
	@NotBlank
	@Email
	private String email;

	private String ip;
}
