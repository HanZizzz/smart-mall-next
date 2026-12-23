package com.tongxin.smartmall.utils;

import org.junit.jupiter.api.Test;

/**
 * @Title: PasswordEncoderUtilTest
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils
 * @Date: 2026/1/28 22:02
 * @Description: 密码加密工具测试类
 */
public class PasswordEncoderUtilTest {

	@Test
	void TestEncode(){
		String originalPassword = "TestPassword123!";
		String encodePassword = PasswordEncoderUtil.encode(originalPassword);
		System.out.println(encodePassword);
	}
}
