package com.tongxin.smartmall.service.impl;

import cn.hutool.core.util.StrUtil;
import com.tongxin.smartmall.config.AsyncConfig;
import com.tongxin.smartmall.service.MailTemplateService;
import com.tongxin.smartmall.service.config.MailConfig;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDate;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.Map;

/**
 * @Title: MailTemplateServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/4/20
 * @Description: 通用模板邮件服务实现
 */
@Slf4j
@Service
public class MailTemplateServiceImpl implements MailTemplateService {

	@Autowired
	private JavaMailSender mailSender;

	@Autowired
	private TemplateEngine templateEngine;

	@Autowired
	@Qualifier(AsyncConfig.EMAIL_TASK_EXECUTOR)
	private Executor emailTaskExecutor;

	@Value("${spring.mail.username}")
	private String fromEmail;

	@Value("${spring.mail.from-name}")
	private String fromName;

	@Value("${spring.mail.organisation-name}")
	private String organisationName;

	@Override
	public boolean sendByType(String email, Integer type, Map<String, Object> variables) {
		if (MailConfig.TYPE_SUBSCRIBE_SUCCESS.equals(type)) {
			return sendByTemplate(email, MailConfig.TEMPLATE_SUBSCRIBE_SUCCESS,
					organisationName + MailConfig.SUBJECT_SUBSCRIBE_SUCCESS, variables);
		}
		if (MailConfig.TYPE_MARKETING.equals(type)) {
			return sendByTemplate(email, MailConfig.TEMPLATE_MARKETING,
					organisationName + MailConfig.SUBJECT_MARKETING, variables);
		}
		return sendByTemplate(email, MailConfig.TEMPLATE_VERIFY,
				organisationName + MailConfig.SUBJECT_VERIFY, variables);
	}

	@Override
	public boolean sendByTemplate(String email, String templateName, String subject, Map<String, Object> variables) {
		String targetEmail = StrUtil.trim(email);
		if (StrUtil.isBlank(targetEmail) || StrUtil.isBlank(templateName) || StrUtil.isBlank(subject)) {
			return false;
		}
		try {
			// 使用与验证码邮件相同的线程池执行异步发送。
			CompletableFuture.runAsync(
					() -> doSendTemplateEmail(targetEmail, templateName, subject, variables),
					emailTaskExecutor
			);
			log.info("模板邮件已提交异步发送，邮箱：{}，模板：{}", targetEmail, templateName);
			return true;
		} catch (Exception e) {
			log.error("模板邮件提交异步任务失败，邮箱：{}，模板：{}，错误：{}", targetEmail, templateName, e.getMessage(), e);
			return false;
		}
	}

	private void doSendTemplateEmail(String email, String templateName, String subject, Map<String, Object> variables) {
		try {
			Context context = new Context();
			context.setVariable(MailConfig.NOW_YEAR, LocalDate.now().getYear());
			context.setVariable(MailConfig.ORGANISATION_NAME, organisationName);
			if (variables != null && !variables.isEmpty()) {
				variables.forEach(context::setVariable);
			}

			String htmlContent = templateEngine.process(templateName, context);
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, CharEncoding.UTF_8);
			helper.setFrom(new InternetAddress(fromEmail, fromName, CharEncoding.UTF_8));
			helper.setTo(email);
			helper.setSubject(subject);
			helper.setText(htmlContent, true);
			mailSender.send(mimeMessage);
			log.info("模板邮件发送成功，邮箱：{}，模板：{}", email, templateName);
		} catch (Exception e) {
			log.error("模板邮件异步发送失败，邮箱：{}，模板：{}，错误：{}", email, templateName, e.getMessage(), e);
		}
	}
}
