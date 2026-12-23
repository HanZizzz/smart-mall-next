package com.tongxin.smartmall.config;

import com.tongxin.smartmall.handlers.JwtAuthenticationFilter;
import com.tongxin.smartmall.handlers.LogoutStatusSuccessHandler;
import com.tongxin.smartmall.handlers.UnAccessDeniedHandler;
import com.tongxin.smartmall.handlers.UnAuthorizedHandler;
import com.tongxin.smartmall.service.impl.CustomUserDetailsServiceImpl;
import com.tongxin.smartmall.utils.PasswordEncoderUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * @Title: SecurityConfig
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.config
 * @Date: 2026/1/26 10:59
 * @Description: Spring Security配置类
 */
@Configuration
@EnableMethodSecurity(securedEnabled = true)
public class SecurityConfig {

	@Autowired
	private JwtAuthenticationFilter jwtAuthenticationFilter;
	@Autowired
	private UnAuthorizedHandler unAuthorizedHandler;
	@Autowired
	private UnAccessDeniedHandler unAccessDeniedHandler;
	@Autowired
	private CustomUserDetailsServiceImpl userDetailsService;
	@Autowired
	private LogoutStatusSuccessHandler logoutStatusSuccessHandler;

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http
				// 启用跨域支持，会使用容器中的 CorsConfigurationSource bean
				.cors(Customizer.withDefaults())
				// 关闭 CSRF（无状态接口常见做法）
				.csrf(AbstractHttpConfigurer::disable)
				// 完全无状态，不创建 HttpSession
				.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				// 授权 DSL
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()  // 放行所有 OPTIONS 预检请求
						.requestMatchers(
								"/swagger-ui/**",// Swagger UI 页面及资源
								"/v3/api-docs",// OpenAPI 主文档
								"/v3/api-docs/**",// OpenAPI 扩展（如分组）
								"/webjars/**"// Swagger UI 依赖的静态资源
						).permitAll()
						.requestMatchers(
								"/auth/login",
								"/auth/test/**",
								"/auth/pre-register",
								"/auth/register",
								"/mail/subscribe",
								"/mail/contact"
						).permitAll()   // 允许匿名访问
						.requestMatchers(
								"/config/resource",
								"/uploads/**"
						).permitAll()   // 允许匿名访问
						.requestMatchers("/ws/chat").permitAll() // WebSocket 握手；JWT 在 HandshakeInterceptor 校验
						.anyRequest().authenticated()            // 其余请求需认证
				)
				// 自定义的过滤器
				.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
				// 异常处理
				.exceptionHandling(ex -> ex
						.authenticationEntryPoint(unAuthorizedHandler)// 401 处理器
						.accessDeniedHandler(unAccessDeniedHandler)// 403 处理器
				)
				// 注销（使用自定义注销）
//				.logout(logout -> logout
//						.logoutSuccessHandler(logoutStatusSuccessHandler)
//						.logoutUrl("/auth/logout"))
		;
		return http.build();
	}

	/**
	 * SpringSecurity 认证管理器
	 */
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
		return authenticationConfiguration.getAuthenticationManager();
	}
}
