package com.tongxin.smartmall.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tongxin.smartmall.common.constants.EmailErrorCode;
import com.tongxin.smartmall.config.AsyncConfig;
import com.tongxin.smartmall.domain.model.MailModel;
import com.tongxin.smartmall.exceptions.EmailSendException;
import com.tongxin.smartmall.service.EmailSendService;
import com.tongxin.smartmall.service.config.MailConfig;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDate;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * @Title: EmailSendServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/1/26 17:24
 * @Description: 邮件发送服务实现类（同步+异步，简化版）
 */
@Slf4j
@Service
public class EmailSendServiceImpl implements EmailSendService {

	@Autowired
	private JavaMailSender mailSender;

	@Autowired
	private TemplateEngine templateEngine;

	@Autowired
	@Qualifier(AsyncConfig.EMAIL_TASK_EXECUTOR)
	private Executor emailTaskExecutor;

	// 注入自身代理
	@Autowired
	@Lazy
	private EmailSendService selfProxy;

	@Value("${spring.mail.username}")
	private String fromEmail;

	@Value("${spring.mail.from-name}")
	private String fromName;

	@Value("${spring.mail.organisation-name}")
	private String organisationName;

	@Value("${spring.mail.template-file}")
	private String templateFile;

	/**
	 * 生成随机验证码
	 * @param length 验证码长度
	 * @return 验证码字符串
	 */
	@Override
	public String generateRandomCode(int length) {
		String characters = "0123456789";
		StringBuilder sb = new StringBuilder(length);
		Random random = new Random();
		for (int i = 0; i < length; i++) {
			sb.append(characters.charAt(random.nextInt(characters.length())));
		}
		return sb.toString();
	}

	/**
	 * 生成随机验证码（重载，默认6位验证码）
	 * @return 验证码字符串
	 */
	@Override
	public String generateRandomCode(){
		return generateRandomCode(MailConfig.CODE_LENGTH);
	}

	/**
	 * 发送邮件核心方法
	 * @param email 收件人邮箱
	 * @param code 验证码
	 * @return 发送结果
	 */
	private boolean doSendEmail(String email, String code) throws Exception {
		// 构建Thymeleaf上下文
		Context context = new Context();
		context.setVariable(MailConfig.VERIFICATION_CODE, code);
		context.setVariable(MailConfig.NOW_YEAR, LocalDate.now().getYear());
		context.setVariable(MailConfig.ORGANISATION_NAME, organisationName);

		// 渲染HTML模板
		String htmlContent = templateEngine.process(templateFile, context);

		// 构建邮件消息
		MimeMessage mimeMessage = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, CharEncoding.UTF_8);
		helper.setFrom(new InternetAddress(fromEmail, fromName, CharEncoding.UTF_8));
		helper.setTo(email);
		helper.setSubject(organisationName + MailConfig.VERIFICATION_SUBJECT);
		helper.setText(htmlContent, true);// 设置为HTML内容

		// 发送邮件
		mailSender.send(mimeMessage);
		log.info("验证码邮件发送成功，收件人：{}", email);
		return true;
	}

	/**
	 * 保存验证码到数据库（暂未实现）
	 * @param email 收件人邮箱
	 * @param type 验证码类型
	 * @param code 验证码
	 */
	private void doSaveEmailCodeToDb(String email, Integer type, String code) {
		// 待补充数据库保存逻辑
		log.info("验证码已保存到数据库，收件人：{}，验证码：{}", email, code);
	}

	/**
	 * 发送指定验证码的邮件（核心方法）
	 * @param email 收件人邮箱
	 * @param type 验证码类型
	 * @param code 指定的验证码
	 * @param saveToDb 是否存入数据库
	 * @return 发送结果
	 */
	@Override
	public boolean sendEmailWithSpecifiedCode(String email, Integer type, String code, boolean saveToDb) {
		try {
			// 同步发送邮件
			boolean sendSuccess = doSendEmail(email, code);
			// 同步保存到数据库（如需）
			if (sendSuccess && saveToDb) {
				doSaveEmailCodeToDb(email, type, code);
			}
			return sendSuccess;
		} catch (Exception e) {
			log.error("发送验证码邮件失败，收件人：{}，验证码：{}，错误：{}", email, code, e.getMessage(), e);
			throw new EmailSendException(EmailErrorCode.EMAIL_SEND_FAIL, email, e);
//			return false;
		}
	}

	/**
	 * 发送验证码邮件（自动生成验证码，默认不存数据库）
	 * @param email 收件人邮箱
	 * @param type 验证码类型
	 */
	@Override
	public boolean sendEmailCode(String email, Integer type) {
		String code = generateRandomCode(MailConfig.CODE_LENGTH);
		return sendEmailWithSpecifiedCode(email, type, code, false);
	}

	/**
	 * 同步重载方法：指定验证码发送（不存库）
	 */
	@Override
	public boolean sendEmailWithSpecifiedCode(String email, Integer type, String code) {
		return sendEmailWithSpecifiedCode(email, type, code, false);
	}

	/**
	 * 异步发送验证码邮件（自动生成验证码，不存库）
	 * @param email 接收人邮箱
	 * @param type 验证码类型
	 * @return 立即返回true，不等待执行结果
	 */
	@Override
	public boolean sendEmailCodeAsync(String email, Integer type) {
		String code = generateRandomCode(MailConfig.CODE_LENGTH);
		return sendEmailWithSpecifiedCodeAsync(email, type, code, false);
	}

	/**
	 * 异步发送指定验证码的邮件（核心异步方法）
	 * @param email 收件人邮箱
	 * @param type 验证码类型
	 * @param code 指定的验证码
	 * @param saveToDb 是否存入数据库
	 * @return 立即返回true，不等待执行结果
	 */
	@Override
	public boolean sendEmailWithSpecifiedCodeAsync(String email, Integer type, String code, boolean saveToDb) {
		try {
			// 异步执行邮件发送（无返回值，仅记录日志）
			// 通过代理对象调用
			selfProxy.sendEmailAsync(email, code);
			// 异步保存到数据库
			if (saveToDb) {
				CompletableFuture.runAsync(() -> doSaveEmailCodeToDb(email, type, code), emailTaskExecutor);
			}
			return true; // 立即返回，不等待结果
		} catch (Exception e) {
			log.error("邮件发送失败，收件人：{}，验证码：{}，错误：{}", email, code, e.getMessage(), e);
			throw new EmailSendException(EmailErrorCode.EMAIL_SEND_FAIL, email, e);
//			return false;
		}
	}

	/**
	 * 异步发送指定验证码的邮件（重载，默认不存库）
	 * @param email 收件人邮箱
	 * @param type 验证码类型
	 * @param code 指定的验证码
	 * @return 立即返回true，不等待执行结果
	 */
	@Override
	public boolean sendEmailWithSpecifiedCodeAsync(String email, Integer type, String code) {
		return sendEmailWithSpecifiedCodeAsync(email, type, code, false);
	}

	/**
	 * 异步发送邮件（核心异步方法）
	 * @param email 收件人邮箱
	 * @param code 验证码
	 * @return 异步执行结果
	 */
	@Override
	@Async(AsyncConfig.EMAIL_TASK_EXECUTOR)
	public void sendEmailAsync(String email, String code) {
//		log.debug("[异步]当前执行线程名：{}", Thread.currentThread().getName());
		try {
			doSendEmail(email, code); // 复用核心发送逻辑
//			log.info("验证码邮件发送完成，收件人：{}", email);
		} catch (Exception e) {
			log.error("执行邮件发送失败，收件人：{}，验证码：{}，错误：{}", email, code, e.getMessage(), e);
			throw new EmailSendException(EmailErrorCode.EMAIL_SEND_FAIL, email, e);
		}
	}

	// 验证验证码（未实现）
	@Override
	public boolean verifyEmailCode(String email, String code) {
		// 待补充验证码验证逻辑
		return false;
	}
}
