package com.tongxin.smartmall.domain.dto.user;

import com.tongxin.smartmall.common.constants.RegexConstants;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

/**
 * @Title: UserModifyDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.user
 * @Date: 2026/3/7 10:00
 * @Description: 用户修改个人信息DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserModifyDTO {

	/** 昵称（选传，非空则更新） */
	@Pattern(regexp = RegexConstants.NICKNAME,
			message = ValidationMessages.NICKNAME_INVALID)
	private String nickname;

	/** 头像文件（选传，支持jpg/png/gif等图片格式） */
	private MultipartFile avatar;

	/** 性别（选传：0-未知 1-男 2-女） */
	private Byte gender;

	/** 生日（选传，格式：yyyy-MM-dd） */
	@Past
	@DateTimeFormat(pattern = RegexConstants.BIRTHDAY)
	private LocalDate birthday;

	/** 邮箱（选传） */
	@Email(message = ValidationMessages.EMAIL_INVALID)
	private String email;

	/** 手机号（选传） */
	@Pattern(regexp = RegexConstants.PHONE,
			message = ValidationMessages.PHONE_INVALID)
	private String phone;
}
