package com.tongxin.smartmall.utils.config;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Title: EncoderConfig
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils.config
 * @Date: 2026/1/25 13:59
 * @Description: 加密配置类
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class EncoderConfig {
	/**
	 * PasswordEncoderUtil配置
	 */
	// 以$2a$开头
	public static final String BCRYPT_HEAD_WITH_A = "$2a$";
	// 以$2b$开头
	public static final String BCRYPT_HEAD_WITH_B = "$2a$";
	// 以$2y$开头
	public static final String BCRYPT_HEAD_WITH_Y = "$2a$";

	public static final Set<String> BCRYPT_PREFIXES =
			Stream.of(BCRYPT_HEAD_WITH_A,
					BCRYPT_HEAD_WITH_B,
					BCRYPT_HEAD_WITH_Y
			).collect(Collectors.toUnmodifiableSet());

	/**
	 * SymmetricEncryptUtil配置
	 */
	// 加密算法
//	public static final String ALGORITHM = "AES";


}
