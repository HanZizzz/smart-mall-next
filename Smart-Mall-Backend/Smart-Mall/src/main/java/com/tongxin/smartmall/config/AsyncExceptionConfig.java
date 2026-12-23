package com.tongxin.smartmall.config;

import com.tongxin.smartmall.handlers.GlobalAsyncExceptionHandler;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * @Title: AsyncExceptionConfig
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.config
 * @Date: 2026/1/31 10:33
 * @Description: 异步异常配置类
 */
@Slf4j
@EnableAsync
@Configuration
public class AsyncExceptionConfig implements AsyncConfigurer {

	private final ThreadPoolTaskExecutor emailTaskExecutor;
	private final GlobalAsyncExceptionHandler asyncExceptionHandler;

	public AsyncExceptionConfig(
			@Qualifier(AsyncConfig.EMAIL_TASK_EXECUTOR) ThreadPoolTaskExecutor emailTaskExecutor,
			GlobalAsyncExceptionHandler asyncExceptionHandler) {
		this.emailTaskExecutor = emailTaskExecutor;
		this.asyncExceptionHandler = asyncExceptionHandler;
	}

	@Override
	public Executor getAsyncExecutor() {
		return emailTaskExecutor;
	}

	@Override
	public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
		return asyncExceptionHandler;
	}
}
