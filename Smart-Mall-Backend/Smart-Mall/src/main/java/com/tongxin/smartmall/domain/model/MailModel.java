package com.tongxin.smartmall.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Title: MailModel
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.model
 * @Date: 2026/1/26 16:52
 * @Description: 邮件模型类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MailModel {
	/**
	 * 邮箱地址
	 */
	private String email;

	/**
	 * 验证码
	 */
	private String code;

	/**
	 * 验证码类型(1-注册,2-找回密码,3-登录)
	 */
	private Integer type;

	/**
	 * 过期时间
	 */
	private Date expireTime;
}
