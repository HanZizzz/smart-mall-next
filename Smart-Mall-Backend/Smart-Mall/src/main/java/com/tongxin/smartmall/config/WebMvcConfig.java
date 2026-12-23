package com.tongxin.smartmall.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @Title: WebMvcConfig
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.config
 * @Date: 2026/3/7 21:30
 * @Description: Web MVC配置类
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

	/**
	 * 配置路径匹配
	 */
	@Override
	public void configurePathMatch(PathMatchConfigurer configurer) {
		// 设置路径匹配策略为ANT_PATH_MATCHER（Spring Boot 3默认使用PathPatternParser）
		// 这可以确保Controller路径匹配更加灵活
		configurer.setUseTrailingSlashMatch(true);
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		// 使用 file: 前缀指向项目根目录的 uploads
		registry.addResourceHandler("/uploads/**")
				.addResourceLocations("file:uploads/"); // 指向项目根目录的 uploads
	}
}
