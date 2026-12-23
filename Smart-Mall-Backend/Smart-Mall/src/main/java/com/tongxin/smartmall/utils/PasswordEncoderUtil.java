package com.tongxin.smartmall.utils;

import com.tongxin.smartmall.common.constants.UtilsExMessages;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static com.tongxin.smartmall.utils.config.EncoderConfig.BCRYPT_PREFIXES;

/**
 * @Title: PasswordEncoderUtil
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils
 * @Date: 2026/1/24 23:05
 * @Description: 密码加密工具类
 * 	核心基于 BCrypt 哈希算法实现密码的安全加密、验证及加密规则校验
 * 	BCrypt 特性：
 * 		1. 不可逆性：加密后无法反向解密出原始密码
 * 		2. 加盐机制：自动生成随机盐（Salt），避免彩虹表攻击
 * 		3. 自适应哈希：可通过工作因子调整计算复杂度，抵御算力提升的暴力破解
 *		4. 兼容性：生成的哈希串包含盐和算法信息，无需额外存储盐
 * 	适用场景：用户注册/登录时的密码加密与验证、密码重置后的加密存储
 *  注意事项：BCrypt 加密后的密码长度固定为 60 字符，数据库密码字段需设置长度 ≥ 60
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE) //构造器私有，禁止外部实例化工具类
public class PasswordEncoderUtil {

	/**
	 * 密码编码器核心实例（BCrypt 实现）
	 * 采用默认工作因子（10）：工作因子越高，加密耗时越长，安全性越高（范围 4-31）
	 * 单例模式：避免重复创建编码器实例，提升性能
	 */
	private static final PasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

	/**
	 * 对原始密码进行 BCrypt 加密
	 *
	 * @param rawPassword 原始明文密码（用户输入的密码）
	 * @return 加密后的哈希字符串（格式：$2a$10$[盐值][哈希值]，长度固定60字符）
	 * @throws IllegalArgumentException 当原始密码为 null/空字符串时抛出
	 */
	public static String encode(String rawPassword) {
		// 空值校验：密码不能为空，避免空密码加密
		if (rawPassword == null || rawPassword.trim().isEmpty()) {
			throw new IllegalArgumentException(UtilsExMessages.ORIGINAL_PASSWORD_IS_EMPTY);
		}
		// BCrypt 自动生成随机盐并加密，返回包含算法、工作因子、盐和哈希的完整字符串
		return PASSWORD_ENCODER.encode(rawPassword);
	}

	/**
	 * 验证原始密码与加密后的密码是否匹配
	 *
	 * @param rawPassword     待验证的原始明文密码（用户登录时输入的密码）
	 * @param encodedPassword 已加密的密码（从数据库中查询到的密码）
	 * @return true=匹配，false=不匹配
	 * @throws IllegalArgumentException 当任一参数为 null/空字符串时抛出
	 */
	public static boolean matches(String rawPassword, String encodedPassword) {
		// 空值校验：避免空指针或无效验证
		if (rawPassword == null || rawPassword.trim().isEmpty()) {
			throw new IllegalArgumentException(UtilsExMessages.PENDING_VERIFICATION_PASSWORD_IS_EMPTY);
		}
		if (encodedPassword == null || encodedPassword.trim().isEmpty()) {
			throw new IllegalArgumentException(UtilsExMessages.ENCODED_PASSWORD_IS_EMPTY);
		}
		// BCrypt 自动从 encodedPassword 中解析盐值，与原始密码加密后对比
		return PASSWORD_ENCODER.matches(rawPassword, encodedPassword);
	}

	/**
	 * 检查加密后的密码是否需要重新加密（适配算法升级场景）
	 * 场景：若系统早期使用非 BCrypt 算法（如 MD5），或 BCrypt 版本升级（如 $2a$ → $2b$），需重新加密
	 *
	 * @param encodedPassword 已加密的密码
	 * @return true=需要重新加密，false=无需重新加密
	 * @throws IllegalArgumentException 当加密密码为 null/空字符串时抛出
	 */
	public static boolean needsReEncode(String encodedPassword) {
		// 空值校验
		if (encodedPassword == null || encodedPassword.trim().isEmpty()) {
			throw new IllegalArgumentException(UtilsExMessages.ENCODED_PASSWORD_IS_EMPTY);
		}
		// BCrypt 标准加密串以 $2a$/$2b$/$2y$ 开头（不同版本标识），非该前缀则需重新加密
		// 此处仅校验 $2a$，可根据实际需求扩展为包含 $2b$/$2y$
		return BCRYPT_PREFIXES.stream()
				.noneMatch(encodedPassword::startsWith);
	}
}
