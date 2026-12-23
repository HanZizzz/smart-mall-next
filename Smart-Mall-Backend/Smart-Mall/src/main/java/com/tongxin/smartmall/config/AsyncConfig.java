package com.tongxin.smartmall.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * @Title: AsyncConfig
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.config
 * @Date: 2026/1/28 14:38
 * @Description: 异步任务配置类
 */
@EnableAsync
@Configuration
public class AsyncConfig {

	// 线程池参数
	private static final int MAX_POOL_SIZE = 50;// 最大线程数
	private static final int CORE_POOL_SIZE = 20;// 核心线程数
	private static final int TASK_NUM = 200;// 任务队列容量
	private static final int ACTIVE_TIME = 60;// 线程空闲存活时间（秒）

	public static final String EMAIL_TASK_EXECUTOR = "emailTaskExecutor";// 邮件发送专用异步线程池
	public static final String RECOMMEND_TASK_EXECUTOR = "recommendTaskExecutor";// 推荐功能专用异步线程池

	public static final String PREFIX_EMAIL_TASK_THREAD_POOL = "email-task-thread-pool-";// 线程名称前缀
	public static final String PREFIX_RECOMMEND_TASK_THREAD_POOL = "recommend-task-thread-pool-";// 推荐任务线程名称前缀

	/**
	 * 邮件发送专用异步线程池
	 */
	@Bean(EMAIL_TASK_EXECUTOR)
	public ThreadPoolTaskExecutor emailTaskExecutor() {
		ThreadPoolTaskExecutor emailTaskExecutor = new ThreadPoolTaskExecutor();
		// 核心线程数
		emailTaskExecutor.setCorePoolSize(CORE_POOL_SIZE);
		// 最大线程数
		emailTaskExecutor.setMaxPoolSize(MAX_POOL_SIZE);
		// 任务队列容量
		emailTaskExecutor.setQueueCapacity(TASK_NUM);
		// 线程空闲存活时间
		emailTaskExecutor.setKeepAliveSeconds(ACTIVE_TIME);
		// 邮件线程名称前缀（便于日志排查，区分通用线程池）
		emailTaskExecutor.setThreadNamePrefix(PREFIX_EMAIL_TASK_THREAD_POOL);
		// 拒绝策略：调用者运行（避免任务丢失）
		emailTaskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
		// 初始化线程池
		emailTaskExecutor.initialize();
		return emailTaskExecutor;
	}

	/**
	 * 推荐功能专用异步线程池
	 */
	@Bean(RECOMMEND_TASK_EXECUTOR)
	public ThreadPoolTaskExecutor recommendTaskExecutor() {
		ThreadPoolTaskExecutor recommendTaskExecutor = new ThreadPoolTaskExecutor();
		// 核心线程数
		recommendTaskExecutor.setCorePoolSize(CORE_POOL_SIZE);
		// 最大线程数
		recommendTaskExecutor.setMaxPoolSize(MAX_POOL_SIZE);
		// 任务队列容量
		recommendTaskExecutor.setQueueCapacity(TASK_NUM);
		// 线程空闲存活时间
		recommendTaskExecutor.setKeepAliveSeconds(ACTIVE_TIME);
		// 推荐任务线程名称前缀（便于日志排查，区分通用线程池）
		recommendTaskExecutor.setThreadNamePrefix(PREFIX_RECOMMEND_TASK_THREAD_POOL);
		// 拒绝策略：调用者运行（避免任务丢失）
		recommendTaskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
		// 初始化线程池
		recommendTaskExecutor.initialize();
		return recommendTaskExecutor;
	}
}
