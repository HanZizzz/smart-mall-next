package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.domain.bo.mail.NewsletterSubscribeBo;
import com.tongxin.smartmall.domain.bo.mail.ContactMessageBo;
import com.tongxin.smartmall.domain.converter.mail.DTOContactMessageBoConverter;
import com.tongxin.smartmall.domain.converter.mail.DTONewsletterSubscribeBoConverter;
import com.tongxin.smartmall.domain.dto.mail.ContactMessageDTO;
import com.tongxin.smartmall.domain.dto.mail.NewsletterSubscribeDTO;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.MailContactService;
import com.tongxin.smartmall.service.MailSubscribeService;
import com.tongxin.smartmall.utils.IpUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Title: MailController
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.controller
 * @Date: 2026/4/20
 * @Description: 邮件相关控制器
 */
@Slf4j
@RestController
@RequestMapping("/mail")
@Tag(name = "邮件控制器", description = "邮件订阅等能力")
public class MailController {

	@Autowired
	private MailSubscribeService mailSubscribeService;

	@Autowired
	private MailContactService mailContactService;

	@Operation(summary = "邮件订阅接口", description = "订阅站点邮件通知")
	@PostMapping("/subscribe")
	public HttpResponseEntity<?> subscribeNewsletter(HttpServletRequest request,
										 HttpServletResponse response,
										 @Validated @RequestBody NewsletterSubscribeDTO dto) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);

		try {
			NewsletterSubscribeBo bo = DTONewsletterSubscribeBoConverter.instance.dtoToBo(dto, clientIp);
			boolean subscribed = mailSubscribeService.subscribeNewsletter(bo);
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(subscribed ? "订阅成功，邮件已发送" : "订阅失败，邮件发送异常");
		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
			log.error("邮件订阅失败，请求：{}，IP：{}，错误信息：{}",
					dto,
					clientIp,
					e.getMessage(),
					e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	@Operation(summary = "联系留言接口", description = "提交联系表单并异步转发到客服邮箱")
	@PostMapping("/contact")
	public HttpResponseEntity<?> submitContactMessage(HttpServletRequest request,
									 HttpServletResponse response,
									 @Validated @RequestBody ContactMessageDTO dto) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);

		try {
			ContactMessageBo bo = DTOContactMessageBoConverter.instance.dtoToBo(dto, clientIp);
			boolean submitted = mailContactService.submitContactMessage(bo);
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(submitted ? "留言提交成功，客服将尽快联系您" : "留言提交失败，请稍后重试");
		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
			log.error("联系留言提交失败，请求：{}，IP：{}，错误信息：{}",
					dto,
					clientIp,
					e.getMessage(),
					e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}
}
