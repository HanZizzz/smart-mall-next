package com.tongxin.smartmall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tongxin.smartmall.config.AsyncConfig;
import com.tongxin.smartmall.domain.model.MailModel;
import com.tongxin.smartmall.service.config.MailConfig;
import org.springframework.scheduling.annotation.Async;

/**
 * @Title: EmailSendService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/1/26 19:12
 * @Description: 邮件发送接口类
 */
public interface EmailSendService {

	/**
	 * 发送验证码邮件（自动生成验证码）
	 * @param email 收件人邮箱
	 * @param type 验证码类型
	 * @return 发送结果
	 */
	boolean sendEmailCode(String email, Integer type);

	/**
	 * 验证验证码
	 * @param email 邮箱
	 * @param code 验证码
	 * @return 验证结果
	 */
	boolean verifyEmailCode(String email, String code);

	/**
	 * 生成随机验证码
	 * @param length 验证码长度
	 * @return 随机验证码
	 */
	String generateRandomCode(int length);

	/**
	 * 生成随机验证码（重载，默认6位验证码）
	 * @return 验证码字符串
	 */
	String generateRandomCode();

	/**
	 * 异步发送验证码邮件（自动生成验证码，不存库）
	 * @param email 接收人邮箱
	 * @param type 验证码类型
	 * @return 立即返回true，不等待执行结果
	 */
	public boolean sendEmailCodeAsync(String email, Integer type);

	/**
	 * 使用指定验证码发送邮件
	 * @param email 收件人邮箱
	 * @param type 验证码类型
	 * @param code 指定的验证码
	 * @param saveToDb 是否存入数据库
	 * @return 发送结果
	 */
	boolean sendEmailWithSpecifiedCode(String email, Integer type, String code, boolean saveToDb);

	/**
	 * 异步发送指定验证码的邮件（核心异步方法）
	 * @param email 收件人邮箱
	 * @param type 验证码类型
	 * @param code 指定的验证码
	 * @param saveToDb 是否存入数据库
	 * @return 立即返回true，不等待执行结果
	 */
	public boolean sendEmailWithSpecifiedCodeAsync(String email, Integer type, String code, boolean saveToDb);

	/**
	 * 异步发送指定验证码的邮件（重载，默认不存库）
	 * @param email 收件人邮箱
	 * @param type 验证码类型
	 * @param code 指定的验证码
	 * @return 立即返回true，不等待执行结果
	 */
	public boolean sendEmailWithSpecifiedCodeAsync(String email, Integer type, String code);

	/**
	 * 使用指定验证码发送邮件（默认不存入数据库）
	 * @param email 收件人邮箱
	 * @param type 验证码类型
	 * @param code 指定的验证码
	 * @return 发送结果
	 */
	boolean sendEmailWithSpecifiedCode(String email, Integer type, String code);

	/**
	 * 异步发送邮件（核心异步方法）
	 * @param email 收件人邮箱
	 * @param code 验证码
	 * @return 异步执行结果
	 */
	@Async(AsyncConfig.EMAIL_TASK_EXECUTOR)
	public void sendEmailAsync(String email, String code);

}
