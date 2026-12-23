package com.tongxin.smartmall;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @Title: 启动类
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall
 * @Date: 2026/1/24 16:58
 * @Description: springboot启动类
 */
@EnableAsync
@EnableScheduling
@SpringBootApplication
@EnableJpaRepositories(basePackages = {
//		"com.tongxin.smartmall.repository",
		"com.tongxin.smartmall.mapper",
	})
@EntityScan(basePackages = "com.tongxin.smartmall.domain.entity")
public class SmartMallApplication {
	public static void main(String[] args) {
		SpringApplication.run(SmartMallApplication.class, args);
	}
}
