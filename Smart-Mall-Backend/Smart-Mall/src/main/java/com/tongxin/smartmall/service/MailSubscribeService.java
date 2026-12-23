package com.tongxin.smartmall.service;

import com.tongxin.smartmall.domain.bo.mail.NewsletterSubscribeBo;

/**
 * @Title: MailSubscribeService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/4/20
 * @Description: 邮件订阅服务
 */
public interface MailSubscribeService {

	/**
	 * 邮箱订阅
	 * @param bo 邮件订阅业务BO
	 * @return true=新订阅，false=已订阅
	 */
	boolean subscribeNewsletter(NewsletterSubscribeBo bo);
}
