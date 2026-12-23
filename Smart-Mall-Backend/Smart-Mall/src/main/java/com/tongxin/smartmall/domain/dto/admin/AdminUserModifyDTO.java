package com.tongxin.smartmall.domain.dto.admin;

import com.tongxin.smartmall.common.constants.RegexConstants;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Description: 管理端用户基础信息修改请求DTO
 */
@Data
@Schema(description = "管理端用户基础信息修改请求DTO")
public class AdminUserModifyDTO {

    @Schema(description = "用户名")
    @Pattern(regexp = RegexConstants.USERNAME, message = ValidationMessages.USERNAME_INVALID)
    private String username;

    @Schema(description = "昵称")
    @Pattern(regexp = RegexConstants.NICKNAME, message = ValidationMessages.NICKNAME_INVALID)
    private String nickname;

    @Schema(description = "邮箱")
    @Email(message = ValidationMessages.EMAIL_INVALID)
    private String email;

    @Schema(description = "手机号")
    @Pattern(regexp = RegexConstants.PHONE, message = ValidationMessages.PHONE_INVALID)
    private String phone;

    @Schema(description = "头像文件")
    private MultipartFile avatar;
}
