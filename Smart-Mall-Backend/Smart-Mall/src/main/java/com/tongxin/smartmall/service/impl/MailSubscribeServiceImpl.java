package com.tongxin.smartmall.service.impl;

import cn.hutool.core.util.StrUtil;
import com.tongxin.smartmall.domain.bo.mail.NewsletterSubscribeBo;
import com.tongxin.smartmall.service.MailTemplateService;
import com.tongxin.smartmall.service.MailSubscribeService;
import com.tongxin.smartmall.service.config.MailConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @Title: MailSubscribeServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/4/20
 * @Description: 邮件订阅服务实现
 */
@Slf4j
@Service
public class MailSubscribeServiceImpl implements MailSubscribeService {

	@Autowired
	private MailTemplateService mailTemplateService;

	@Override
	public boolean subscribeNewsletter(NewsletterSubscribeBo bo) {
		String email = StrUtil.trim(bo.getEmail()).toLowerCase();

		Map<String, Object> variables = new HashMap<>();
		variables.put("email", email);
		boolean sent = mailTemplateService.sendByType(email, MailConfig.TYPE_SUBSCRIBE_SUCCESS, variables);
		if (sent) {
			log.info("订阅成功邮件发送完成，邮箱：{}，IP：{}", email, bo.getIp());
		}
		return sent;
	}
}
