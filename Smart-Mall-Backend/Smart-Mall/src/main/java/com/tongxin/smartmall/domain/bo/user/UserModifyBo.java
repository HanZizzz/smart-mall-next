package com.tongxin.smartmall.domain.bo.user;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @Title: UserModifyBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.user
 * @Date: 2026/3/7 10:05
 * @Description: 用户修改个人信息业务类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserModifyBo {

	/** 用户ID（从Token解析获取） */
	private Long userId;

	/** 昵称 */
	private String nickname;

	/** 头像URL */
	private String avatar;

	/** 头像文件（用于上传） */
	private MultipartFile avatarFile;

	/** 性别（0-未知 1-男 2-女） */
	private Byte gender;

	/** 生日 */
	private LocalDate birthday;

	/** 邮箱 */
	private String email;

	/** 手机号 */
	private String phone;

	/** 请求对象（用于获取Token） */
	private HttpServletRequest request;

	/** IP地址 */
	private String ip;

	/** 更新时间 */
	private LocalDateTime updateTime;
}
