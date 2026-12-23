package com.tongxin.smartmall.utils;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

/**
 * @Title: JwtUtilTest
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils
 * @Date: 2026/1/25 12:20
 * @Description: 测试JWT工具类
 */
@SpringBootTest
public class JwtUtilTest {
	@Autowired
	private JwtUtil jwtUtil;

	@Test
	void testGetJwt(){
		String token = jwtUtil.generateToken("user123", Map.of("Role", "admin"));
		System.out.println("token:" + token);
	}

	// 获取claim中任意类型的字段
	@Test
	void testGetClaimFromToken(){
		String token = jwtUtil.generateToken("user123", Map.of("Role", "admin"));
		// 获取 "Role" 字段（String 类型）
		String role = jwtUtil.getClaimFromToken(token, claims -> claims.get("Role", String.class));
		System.out.println("Role:" + role);
	}

	// 获取主体
	@Test
	void testGetSubject(){
		String token = jwtUtil.generateToken("user123", Map.of("Role", "admin"));
		//  获取主体（通常是用户 ID）
		String claim = jwtUtil.getClaimFromToken(token, Claims::getSubject);
		System.out.println("claim:" + claim);
	}

	// 验证jwt是否有效
	@Test
	void testVerifyJwt(){
		String token = jwtUtil.generateToken("user123", Map.of("Role", "admin"));
		if (jwtUtil.validateToken(token)) {
			System.out.println("User: " + jwtUtil.getSubject(token) + ", Role: " +
					jwtUtil.parseClaims(token).get("Role"));
			return;
		}
		System.out.println("错误token");
	}
}
