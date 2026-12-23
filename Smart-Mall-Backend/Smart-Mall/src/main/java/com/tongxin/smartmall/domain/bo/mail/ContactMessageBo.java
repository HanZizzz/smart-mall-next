package com.tongxin.smartmall.domain.bo.mail;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: ContactMessageBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.mail
 * @Date: 2026/4/20
 * @Description: 联系留言业务BO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContactMessageBo {

    @NotBlank
    private String name;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String subject;

    @NotBlank
    private String message;

    private String ip;
}
