package com.tongxin.smartmall.utils;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @Title: SymmetricEncryptUtilTest
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils
 * @Date: 2026/1/25 15:52
 * @Description: 对称加密测试类
 */
@SpringBootTest
public class SymmetricEncryptUtilTest {

	@Autowired
	private SymmetricEncryptUtil symmetricEncryptUtil;

	// 生成一次性密钥测试
	@Test
	void TestGenerDispKey(){
		String key = SymmetricEncryptUtil.generDispKey();
		System.out.println("key:" + key);
	}

	// 静态加密方法测试（带密钥）
	@Test
	void TestStaticEncrypt(){
		String key = SymmetricEncryptUtil.generDispKey();
		String phone = "13800138000";
		String ciphertext = SymmetricEncryptUtil.encrypt(phone, key);
		System.out.println("密文:" + ciphertext);
	}

	// 静态解密方法测试（带密钥）
	@Test
	void TestStaticDecrypt(){
		String key = SymmetricEncryptUtil.generDispKey();
		String phone = "13800138000";
		String ciphertext = SymmetricEncryptUtil.encrypt(phone, key);
		String plaintext = SymmetricEncryptUtil.decrypt(ciphertext, key);
		System.out.println("解密出的明文:" + plaintext);
	}

	// 加密方法（使用默认密钥）
	@Test
	void TestEncrypt(){
		String phone = "13800138000";
		String ciphertext = symmetricEncryptUtil.encrypt(phone);
		System.out.println("密文:" + ciphertext);
	}

	// 解密方法（使用默认密钥）
	@Test
	void TestDecrypt(){
		String phone = "13800138000";
		String ciphertext = symmetricEncryptUtil.encrypt(phone);
		String plaintext = symmetricEncryptUtil.decrypt(ciphertext);
//		System.out.println("解密出的明文:" + plaintext);
		Assertions.assertEquals(phone, plaintext);
	}
}
