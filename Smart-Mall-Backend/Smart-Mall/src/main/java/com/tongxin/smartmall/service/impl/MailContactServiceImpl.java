package com.tongxin.smartmall.service.impl;

import cn.hutool.core.util.StrUtil;
import com.tongxin.smartmall.domain.bo.mail.ContactMessageBo;
import com.tongxin.smartmall.service.MailContactService;
import com.tongxin.smartmall.service.MailTemplateService;
import com.tongxin.smartmall.service.config.MailConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @Title: MailContactServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/4/20
 * @Description: 联系留言服务实现
 */
@Slf4j
@Service
public class MailContactServiceImpl implements MailContactService {

    @Autowired
    private MailTemplateService mailTemplateService;

    @Value("${spring.mail.contact-receiver:${spring.mail.username}}")
    private String contactReceiver;

    @Value("${spring.mail.organisation-name}")
    private String organisationName;

    @Override
    public boolean submitContactMessage(ContactMessageBo bo) {
        String senderName = StrUtil.trim(bo.getName());
        String senderEmail = StrUtil.trim(bo.getEmail()).toLowerCase();
        String subject = StrUtil.trim(bo.getSubject());
        String message = StrUtil.trim(bo.getMessage());

        Map<String, Object> variables = new HashMap<>();
        variables.put("senderName", senderName);
        variables.put("senderEmail", senderEmail);
        variables.put("subject", subject);
        variables.put("message", message);
        variables.put("ip", bo.getIp());

        String mailSubject = organisationName + MailConfig.SUBJECT_CONTACT_MESSAGE;
        boolean sent = mailTemplateService.sendByTemplate(
                contactReceiver,
                MailConfig.TEMPLATE_CONTACT_MESSAGE,
                mailSubject,
                variables
        );
        if (sent) {
            log.info("联系留言已提交，发送人邮箱：{}，转发目标：{}，IP：{}", senderEmail, contactReceiver, bo.getIp());
        }
        return sent;
    }
}
