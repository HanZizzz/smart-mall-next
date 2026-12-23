package com.tongxin.smartmall.handlers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * @Title: GlobalAsyncExceptionHandler
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.handlers
 * @Date: 2026/1/31 11:34
 * @Description: 全局异步异常处理器（处理返回void的@Async方法异常）
 */
@Slf4j
@Component
public class GlobalAsyncExceptionHandler implements AsyncUncaughtExceptionHandler {
	/**
	 * 处理@Async方法抛出的未捕获异常
	 *
	 * @param throwable 异常
	 * @param method    方法
	 * @param params    参数
	 */
	@Override
	public void handleUncaughtException(Throwable throwable, Method method, Object... params) {
		log.error("异步任务执行异常 - 方法: {}.{}, 参数: {}, 异常类型: {}, 异常信息: {}",
				method.getDeclaringClass().getSimpleName(),
				method.getName(),
				Arrays.toString(params),
				throwable.getClass().getName(),
				throwable.getMessage(),
				throwable);

		// 发送告警（邮件、短信、钉钉等）
		sendAlert(method, throwable, params);

		// 记录监控指标
		recordMetrics(method, throwable);
	}

	/**
	 * 发送告警
	 */
	private void sendAlert(Method method, Throwable throwable, Object... params) {
		try {
			// 构建告警信息
			String alertMessage = String.format(
					"【异步任务异常告警】\n" +
							"服务: Smart-Mall\n" +
							"时间: %s\n" +
							"方法: %s.%s\n" +
							"参数: %s\n" +
							"异常: %s\n" +
							"堆栈: %s",
					java.time.LocalDateTime.now(),
					method.getDeclaringClass().getSimpleName(),
					method.getName(),
					Arrays.toString(params),
					throwable.getMessage(),
					getStackTraceSummary(throwable)
			);

			log.warn("异步任务异常告警: {}", alertMessage);

			// 集成告警系统
			// 发送邮件
			// sendEmailAlert(alertMessage);

			// 发送钉钉/企业微信
			// sendDingTalkAlert(alertMessage);

			// 写入监控系统
			// writeToMonitor(alertMessage);

		} catch (Exception e) {
			log.error("发送异步任务告警失败", e);
		}
	}

	/**
	 * 记录监控指标
	 */
	private void recordMetrics(Method method, Throwable throwable) {
		try {
			// 记录到监控系统
			String metricName = "async.task.error";
			String[] tags = new String[] {
					"class:" + method.getDeclaringClass().getSimpleName(),
					"method:" + method.getName(),
					"exception:" + throwable.getClass().getSimpleName()
			};

			// 可以集成Micrometer、Prometheus等监控系统
			log.debug("记录异步任务异常指标: {}, tags: {}", metricName, Arrays.toString(tags));

		} catch (Exception e) {
			log.error("记录异步任务指标失败", e);
		}
	}

	/**
	 * 获取堆栈摘要（前5行）
	 */
	private String getStackTraceSummary(Throwable throwable) {
		StringBuilder sb = new StringBuilder();
		StackTraceElement[] stackTrace = throwable.getStackTrace();
		int limit = Math.min(stackTrace.length, 5);

		for (int i = 0; i < limit; i++) {
			sb.append(stackTrace[i].toString()).append("\n");
		}

		if (stackTrace.length > limit) {
			sb.append("... 更多");
		}

		return sb.toString();
	}

	/**
	 * 异步任务异常统计
	 */
	public static class AsyncExceptionStats {
		private int totalExceptions;
		private int todayExceptions;
		private java.util.Map<String, Integer> methodExceptionCount = new java.util.HashMap<>();
		private java.util.Map<String, Integer> exceptionTypeCount = new java.util.HashMap<>();

		public void recordException(Method method, Throwable throwable) {
			totalExceptions++;

			// 按方法统计
			String methodKey = method.getDeclaringClass().getSimpleName() + "." + method.getName();
			methodExceptionCount.put(methodKey, methodExceptionCount.getOrDefault(methodKey, 0) + 1);

			// 按异常类型统计
			String exceptionType = throwable.getClass().getSimpleName();
			exceptionTypeCount.put(exceptionType, exceptionTypeCount.getOrDefault(exceptionType, 0) + 1);
		}

		public java.util.Map<String, Object> getStats() {
			java.util.Map<String, Object> stats = new java.util.HashMap<>();
			stats.put("totalExceptions", totalExceptions);
			stats.put("methodExceptionCount", methodExceptionCount);
			stats.put("exceptionTypeCount", exceptionTypeCount);
			return stats;
		}
	}

	// 单例统计实例
	private static final AsyncExceptionStats asyncExceptionStats = new AsyncExceptionStats();

	/**
	 * 获取异步任务异常统计
	 */
	public static java.util.Map<String, Object> getAsyncExceptionStats() {
		return asyncExceptionStats.getStats();
	}
}
