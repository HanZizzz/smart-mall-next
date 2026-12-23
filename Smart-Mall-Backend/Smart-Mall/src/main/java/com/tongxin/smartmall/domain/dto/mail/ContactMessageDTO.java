package com.tongxin.smartmall.domain.dto.mail;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: ContactMessageDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.mail
 * @Date: 2026/4/20
 * @Description: 联系留言请求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "联系留言请求DTO")
public class ContactMessageDTO {

    @NotBlank(message = ValidationMessages.CONTACT_NAME_IS_EMPTY)
    @Size(max = 50, message = ValidationMessages.CONTACT_NAME_TOO_LONG)
    @Schema(description = "联系人姓名", example = "张三")
    private String name;

    @NotBlank(message = ValidationMessages.CONTACT_EMAIL_IS_EMPTY)
    @Email(message = ValidationMessages.EMAIL_INVALID)
    @Schema(description = "联系人邮箱", example = "user@example.com")
    private String email;

    @NotBlank(message = ValidationMessages.CONTACT_SUBJECT_IS_EMPTY)
    @Size(max = 120, message = ValidationMessages.CONTACT_SUBJECT_TOO_LONG)
    @Schema(description = "留言主题", example = "关于订单咨询")
    private String subject;

    @NotBlank(message = ValidationMessages.CONTACT_MESSAGE_IS_EMPTY)
    @Size(max = 2000, message = ValidationMessages.CONTACT_MESSAGE_TOO_LONG)
    @Schema(description = "留言内容", example = "你好，我想咨询一下订单物流进度。")
    private String message;
}
