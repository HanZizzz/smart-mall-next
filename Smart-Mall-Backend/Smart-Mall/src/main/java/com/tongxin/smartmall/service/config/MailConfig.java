package com.tongxin.smartmall.service.config;

import org.apache.commons.codec.CharEncoding;

import java.nio.charset.StandardCharsets;

/**
 * @Title: MailConfig
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.config
 * @Date: 2026/1/26 17:31
 * @Description: 邮件配置类
 */
public class MailConfig {

	// 验证码有效期（10分钟）
	public static final int CODE_EXPIRATION_TIME = 10 * 60 * 1000;

	// 验证码长度
	public static final int CODE_LENGTH = 6;

	// 验证码模板渲染字段
	public static final String VERIFICATION_CODE = "verification_code";

	// 时间模板渲染字段
	public static final String NOW_YEAR = "now_year";

	public static final String ORGANISATION_NAME = "organisation_name";

	// 主体信息模板渲染字段
	public static final String VERIFICATION_SUBJECT = "验证码";

	/**********验证码类型**********/
	// 注册
	public static final Integer TYPE_REGISTER = 1;

	// 找回密码
	public static final Integer TYPE_RETRIEVE_PASSWORD = 2;

	// 登录
	public static final Integer TYPE_LOGIN = 3;

	// 订阅成功
	public static final Integer TYPE_SUBSCRIBE_SUCCESS = 11;

	// 营销通知
	public static final Integer TYPE_MARKETING = 12;

	// 联系留言
	public static final Integer TYPE_CONTACT_MESSAGE = 13;

	// 模板名称
	public static final String TEMPLATE_VERIFY = "mail.html";
	public static final String TEMPLATE_SUBSCRIBE_SUCCESS = "mail-subscribe-success.html";
	public static final String TEMPLATE_MARKETING = "mail-marketing.html";
	public static final String TEMPLATE_CONTACT_MESSAGE = "mail-contact-message-hero-minimal.html";

	// 主题模板
	public static final String SUBJECT_VERIFY = "验证码";
	public static final String SUBJECT_SUBSCRIBE_SUCCESS = "订阅成功通知";
	public static final String SUBJECT_MARKETING = "营销通知";
	public static final String SUBJECT_CONTACT_MESSAGE = "联系留言通知";
}
