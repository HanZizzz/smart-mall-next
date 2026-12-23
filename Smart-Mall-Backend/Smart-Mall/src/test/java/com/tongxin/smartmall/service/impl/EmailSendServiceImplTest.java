package com.tongxin.smartmall.service.impl;

import com.tongxin.smartmall.service.EmailSendService;
import com.tongxin.smartmall.service.config.MailConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @Title: EmailSendServiceImplTest
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/1/26 22:07
 * @Description: 邮件服务测试类
 */
@SpringBootTest
public class EmailSendServiceImplTest {

	@Autowired
	private EmailSendService emailSendService;

	private String testRecipient() {
		return System.getenv().getOrDefault("TEST_MAIL_TO", "test@example.com");
	}

	// 邮件发送基础类
	@Test
	void TestSendMail(){
		String mail = testRecipient();
		emailSendService.sendEmailCode(mail, MailConfig.TYPE_REGISTER);
	}

	// 邮件发送核心类
	@Test
	void TestSendEmailCodeWithSpecifiedCode(){
		String mail = testRecipient();
		String code = emailSendService.generateRandomCode(MailConfig.CODE_LENGTH);
		emailSendService.sendEmailWithSpecifiedCode(
				mail,// 收件人邮箱
				MailConfig.TYPE_REGISTER,// 验证码类型
				code,// 验证码
				false// 是否存入数据库
				);
	}

	// 异步发送邮件测试
	@Test
	void TestSendEmailAsync(){
		String mail = testRecipient();
		String code = emailSendService.generateRandomCode();
		emailSendService.sendEmailWithSpecifiedCodeAsync(mail, MailConfig.TYPE_REGISTER, code);
	}

}
