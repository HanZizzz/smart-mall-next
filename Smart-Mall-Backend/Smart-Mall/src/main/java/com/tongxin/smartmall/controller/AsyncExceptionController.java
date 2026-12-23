package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.config.AsyncConfig;
import com.tongxin.smartmall.handlers.GlobalAsyncExceptionHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @Title: AsyncExceptionController
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.controller
 * @Date: 2026/1/31 11:37
 * @Description: 异步异常管理接口
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/async/exception")
@Tag(name = "异步异常管理", description = "异步任务异常监控和管理接口")
public class AsyncExceptionController {
	/**
	 * 获取异步任务异常统计
	 */
	@GetMapping("/stats")
	@Operation(summary = "获取异步任务异常统计")
	public Map<String, Object> getAsyncExceptionStats() {
		return GlobalAsyncExceptionHandler.getAsyncExceptionStats();
	}

	/**
	 * 健康检查 - 异步任务
	 */
	@GetMapping("/health")
	@Operation(summary = "异步任务健康检查")
	public Map<String, Object> asyncHealthCheck() {
		return Map.of(
				"status", "UP",
				"timestamp", System.currentTimeMillis(),
				"async", "enabled",
				"threadPool", AsyncConfig.EMAIL_TASK_EXECUTOR
		);
	}
}
