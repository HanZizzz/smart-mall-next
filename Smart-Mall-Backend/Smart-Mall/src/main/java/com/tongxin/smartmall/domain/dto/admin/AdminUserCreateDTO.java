package com.tongxin.smartmall.domain.dto.admin;

import com.tongxin.smartmall.common.constants.RegexConstants;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * @Description: 管理端新增用户请求DTO
 */
@Data
@Schema(description = "管理端新增用户请求DTO")
public class AdminUserCreateDTO {

    @NotBlank(message = ValidationMessages.USERNAME_IS_EMPTY)
    @Pattern(regexp = RegexConstants.USERNAME, message = ValidationMessages.USERNAME_INVALID)
    @Schema(description = "用户名")
    private String username;

    @NotBlank(message = ValidationMessages.PASSWORD_IS_EMPTY)
    @Pattern(regexp = RegexConstants.PASSWORD, message = ValidationMessages.PASSWORD_INVALID)
    @Schema(description = "登录密码")
    private String password;

    @NotBlank(message = ValidationMessages.NICKNAME_IS_EMPTY)
    @Pattern(regexp = RegexConstants.NICKNAME, message = ValidationMessages.NICKNAME_INVALID)
    @Schema(description = "昵称")
    private String nickname;

    @Email(message = ValidationMessages.EMAIL_INVALID)
    @Schema(description = "邮箱")
    private String email;

    @NotBlank(message = ValidationMessages.PHONE_IS_EMPTY)
    @Pattern(regexp = RegexConstants.PHONE, message = ValidationMessages.PHONE_INVALID)
    @Schema(description = "手机号")
    private String phone;

    @Min(value = 0, message = "性别只能是0/1/2")
    @Max(value = 2, message = "性别只能是0/1/2")
    @Schema(description = "性别：0未知，1男，2女")
    private Byte gender;

    @Schema(description = "生日")
    private LocalDate birthday;

    @Min(value = 0, message = "status只能是0或1")
    @Max(value = 1, message = "status只能是0或1")
    @Schema(description = "用户状态：0禁用，1启用")
    private Byte status;

    @NotEmpty(message = ValidationMessages.ROLE_IS_EMPTY)
    @Schema(description = "角色ID列表", example = "[1,2]")
    private List<Long> roleIds;
}
