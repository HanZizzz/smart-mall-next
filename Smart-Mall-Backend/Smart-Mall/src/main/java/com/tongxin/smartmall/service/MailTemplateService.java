package com.tongxin.smartmall.service;

import java.util.Map;

/**
 * @Title: MailTemplateService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/4/20
 * @Description: 通用模板邮件服务
 */
public interface MailTemplateService {

	/**
	 * 按模板类型发送邮件
	 * @param email 收件邮箱
	 * @param type 模板类型
	 * @param variables 模板变量
	 * @return 发送结果
	 */
	boolean sendByType(String email, Integer type, Map<String, Object> variables);

	/**
	 * 按模板名发送邮件
	 * @param email 收件邮箱
	 * @param templateName 模板名
	 * @param subject 邮件主题
	 * @param variables 模板变量
	 * @return 发送结果
	 */
	boolean sendByTemplate(String email, String templateName, String subject, Map<String, Object> variables);
}
