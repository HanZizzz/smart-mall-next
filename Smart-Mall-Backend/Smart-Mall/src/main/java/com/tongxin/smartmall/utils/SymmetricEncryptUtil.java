package com.tongxin.smartmall.utils;

import com.tongxin.smartmall.common.constants.UtilsExMessages;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

/**
 * @Title: SymmetricEncryptUtil
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils
 * @Date: 2026/1/25 13:54
 * @Description: 对称加密工具类（AES-CBC）
 * 	适用于身份证号、邮箱等敏感信息的加密和解密（对称加密可还原原文）
 * 	核心特性：
 * 		1. 采用AES-256-CBC算法，安全性高；
 *		2. 随机生成IV向量（16字节），嵌入密文，无需单独存储；
 *		3. 密钥配置化（从配置文件读取），避免硬编码；
 *		4. 加密结果Base64编码，方便存储/传输；
 *		5. 线程安全（Cipher实例每次新建，避免线程安全问题）。
 *	单例模式：私有构造器，防止外部实例化
 */
@Component
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SymmetricEncryptUtil {
	/**
	 * 加密算法：AES
	 */
	private static final String ALGORITHM = "AES";

	/**
	 * 加密模式+填充：AES/CBC/PKCS5Padding
	 * CBC模式需IV向量，PKCS5Padding适配Java默认填充规则
	 */
	private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";

	/**
	 * AES密钥长度：256位（32字节）
	 * 注：JDK8+ 需确保安装无限制权限策略文件（高版本JDK已默认支持）
	 */
	private static final int KEY_SIZE = 256;

	/**
	 * IV向量长度：16字节（CBC模式固定）
	 */
	private static final int IV_SIZE = 16;

	/**
	 * AES默认密钥（从application.yml文件读取）
	 */
	private static String secretKey;

	@Value("${encrypt.aes.secret-key}")
	public void setSecretKey(String key) {
		// 静态读取密钥，把值灌进静态字段
		secretKey = key;
	}

	/**
	 * 生成一次性密钥，供前端使用
	 *
	 * @return String 返回的一次性密钥
	 */
	public static String generDispKey(){
		String disposableKey = UUID.randomUUID().toString().replace("-", "");
//		log.info("密钥：{}", disposableKey);
		return disposableKey.length() > 32 ? disposableKey.substring(0, 32) : disposableKey;
	}

	/**
	 * 静态加密方法
	 * @param plainText 明文
	 * @param key       32 位字符串（generDispKey 生成）
	 * @return Base64 密文（IV 前 16 字节 + 加密数据）
	 */
	public static String encrypt(String plainText, String key) {
//		log.info("密钥：{}", key);
		try {
			byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
			SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, ALGORITHM);

			// 随机 IV
			byte[] iv = new byte[IV_SIZE];
			new SecureRandom().nextBytes(iv);
			IvParameterSpec ivSpec = new IvParameterSpec(iv);

			Cipher cipher = Cipher.getInstance(TRANSFORMATION);
			cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivSpec);

			byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

			// IV 密文拼接
			byte[] cipherBytes = new byte[IV_SIZE + encrypted.length];
			System.arraycopy(iv, 0, cipherBytes, 0, IV_SIZE);
			System.arraycopy(encrypted, 0, cipherBytes, IV_SIZE, encrypted.length);

			return Base64.getEncoder().encodeToString(cipherBytes);
		} catch (Exception e) {
			throw new RuntimeException(UtilsExMessages.AES_256_CBC_ENCRYPTION_FAILED, e);
		}
	}

	/**
	 * 静态解密方法
	 * @param cipherText Base64 密文（IV 前 16 字节 + 加密数据）
	 * @param key        32 位字符串
	 * @return 明文
	 */
	public static String decrypt(String cipherText, String key) {
		try {
			byte[] cipherBytes = Base64.getDecoder().decode(cipherText);
			if (cipherBytes.length < IV_SIZE) {
				throw new IllegalArgumentException(UtilsExMessages.CIPHERTEXT_LENGTH_IS_INSUFFICIENT);
			}

			// 拆分 IV 和密文
			byte[] iv = new byte[IV_SIZE];
			System.arraycopy(cipherBytes, 0, iv, 0, IV_SIZE);
			byte[] encrypted = new byte[cipherBytes.length - IV_SIZE];
			System.arraycopy(cipherBytes, IV_SIZE, encrypted, 0, encrypted.length);

			SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), ALGORITHM);
			IvParameterSpec ivSpec = new IvParameterSpec(iv);

			Cipher cipher = Cipher.getInstance(TRANSFORMATION);
			cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivSpec);

			byte[] plainBytes = cipher.doFinal(encrypted);
			return new String(plainBytes, StandardCharsets.UTF_8);
		} catch (Exception e) {
			throw new RuntimeException(UtilsExMessages.AES_256_CBC_DECRYPTION_FAILED, e);
		}
	}

	/**
	 * 加密方法（适用于身份证号、邮箱等敏感字段）
	 * 使用默认密钥
	 * @param plainText 明文（身份证号/邮箱）
	 * @return Base64编码的密文（格式：IV向量(16字节) + 加密数据）
	 * @throws RuntimeException 加密失败时抛出
	 */
	public String encrypt(String plainText) {
		// 参数校验
		if (!StringUtils.hasText(plainText)) {
			throw new IllegalArgumentException(UtilsExMessages
					.PENDING_ENCRYPTION_PLAINTEXT_IS_EMPTY);
		}
//		log.info("encrypt密钥：{}", secretKey);
		if (!StringUtils.hasText(secretKey) || secretKey.length() != KEY_SIZE / 8) {
			throw new IllegalStateException(UtilsExMessages
					.AES_256_CBC_INVALID_KEY);
		}

		try {
			// 生成随机IV向量（16字节）
			byte[] iv = new byte[IV_SIZE];
			SecureRandom secureRandom = new SecureRandom();
			secureRandom.nextBytes(iv);
			IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);

			// 初始化AES密钥
			SecretKeySpec secretKeySpec = new SecretKeySpec(
					secretKey.getBytes(StandardCharsets.UTF_8),
					ALGORITHM);

			// 初始化加密器（CBC模式）
			Cipher cipher = Cipher.getInstance(TRANSFORMATION);
			cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec);

			// 加密明文
			byte[] encryptData = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

			// 拼接IV和加密数据（IV在前，方便解密时拆分）
			byte[] result = new byte[IV_SIZE + encryptData.length];
			System.arraycopy(iv, 0, result, 0, IV_SIZE);
			System.arraycopy(encryptData, 0, result, IV_SIZE, encryptData.length);

			// 转Base64编码返回（避免二进制乱码）
			return Base64.getEncoder().encodeToString(result);
		} catch (Exception e) {
			throw new RuntimeException(UtilsExMessages
					.AES_256_CBC_ENCRYPTION_FAILED, e);
		}
	}

	/**
	 * 解密方法（还原身份证号/邮箱明文）
	 * 使用默认密钥
	 * @param cipherText Base64编码的密文
	 * @return 明文（身份证号/邮箱）
	 * @throws RuntimeException 解密失败时抛出
	 */
	public String decrypt(String cipherText) {
		// 参数校验
		if (!StringUtils.hasText(cipherText)) {
			throw new IllegalArgumentException(UtilsExMessages
					.PENDING_DECRYPTION_CIPHERTEXT_IS_EMPTY);
		}
		if (!StringUtils.hasText(secretKey) || secretKey.length() != KEY_SIZE / 8) {
//			log.info("decrypt密钥：{}", secretKey);
			throw new IllegalStateException(UtilsExMessages
					.AES_256_CBC_INVALID_KEY);
		}

		try {
			// Base64解码密文
			byte[] cipherBytes = Base64.getDecoder().decode(cipherText);
			if (cipherBytes.length < IV_SIZE) {
				throw new IllegalArgumentException(UtilsExMessages
						.CIPHERTEXT_LENGTH_IS_INSUFFICIENT);
			}

			// 拆分IV向量和加密数据
			byte[] iv = new byte[IV_SIZE];
			System.arraycopy(cipherBytes, 0, iv, 0, IV_SIZE);
			byte[] encryptData = new byte[cipherBytes.length - IV_SIZE];
			System.arraycopy(cipherBytes, IV_SIZE, encryptData, 0, encryptData.length);

			// 初始化AES密钥和IV
			SecretKeySpec secretKeySpec = new SecretKeySpec(
					secretKey.getBytes(StandardCharsets.UTF_8), ALGORITHM);
			IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);

			// 初始化解密器
			Cipher cipher = Cipher.getInstance(TRANSFORMATION);
			cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec);

			// 解密数据
			byte[] plainBytes = cipher.doFinal(encryptData);

			// 转字符串返回
			return new String(plainBytes, StandardCharsets.UTF_8);
		} catch (Exception e) {
			throw new RuntimeException(UtilsExMessages
					.AES_256_CBC_DECRYPTION_FAILED, e);
		}
	}
}
