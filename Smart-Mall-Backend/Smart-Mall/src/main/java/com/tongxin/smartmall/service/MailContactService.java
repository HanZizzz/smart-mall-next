package com.tongxin.smartmall.service;

import com.tongxin.smartmall.domain.bo.mail.ContactMessageBo;

/**
 * @Title: MailContactService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/4/20
 * @Description: 联系留言服务
 */
public interface MailContactService {

    /**
     * 提交联系留言，并异步转发到客服邮箱
     * @param bo 联系留言业务BO
     * @return 是否提交成功
     */
    boolean submitContactMessage(ContactMessageBo bo);
}
