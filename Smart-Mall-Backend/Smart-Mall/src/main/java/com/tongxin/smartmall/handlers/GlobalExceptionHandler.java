package com.tongxin.smartmall.handlers;

import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.http.HttpResponseStatusCode;
import com.tongxin.smartmall.exceptions.BusinessException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

/**
 * @Title: GlobalExceptionHandler
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.handlers
 * @Date: 2026/1/29 21:21
 * @Description: 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * 处理业务异常
	 */
	@ExceptionHandler(BusinessException.class)
	public HttpResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex, HttpServletResponse response) {
		response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
		ErrorResponse error = new ErrorResponse(ex.getCode(), ex.getMessage());
		return HttpResponseEntity.badRequest().body(error); // HTTP 400
	}

	/**
	 * 处理 @RequestBody 对象校验失败
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public HttpResponseEntity<ErrorResponse> handleValidationExceptions(
			MethodArgumentNotValidException ex, HttpServletResponse response) {
		// 获取第一个错误（也可返回所有错误）
		String errorMessage = ex.getBindingResult()
				.getFieldError()
				.getDefaultMessage(); // 自定义的定义的 ValidationMessages中的枚举

		response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
		// 可以自定义错误码，如 "VALIDATION_ERROR"
		ErrorResponse error = new ErrorResponse("VALIDATION_ERROR", errorMessage);
		return HttpResponseEntity.badRequest().body(error);
	}

	/**
	 * 处理 @RequestParam / @PathVariable 等参数校验失败
	 */
	@ExceptionHandler(ConstraintViolationException.class)
	public HttpResponseEntity<ErrorResponse> handleConstraintViolation(
			ConstraintViolationException ex, HttpServletResponse response) {
		String errorMessage = ex.getConstraintViolations().stream()
				.map(ConstraintViolation::getMessage)
				.collect(Collectors.joining("; "));

		response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
		ErrorResponse error = new ErrorResponse("VALIDATION_ERROR", errorMessage);
		return HttpResponseEntity.badRequest().body(error);
	}

	/**
	 * 处理请求参数类型转换失败（如日期格式错误）
	 */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public HttpResponseEntity<ErrorResponse> handleMessageNotReadable(
			HttpMessageNotReadableException ex, HttpServletResponse response) {
		String errorMessage = "请求参数格式错误";
		Throwable cause = ex.getCause();

		// 检查是否是日期转换失败
		if (cause != null && cause.getMessage() != null) {
			String causeMessage = cause.getMessage();
			if (causeMessage.contains("LocalDate") || causeMessage.contains("LocalDateTime") || causeMessage.contains("Date")) {
				errorMessage = "日期格式错误，请使用正确的格式（yyyy-MM-dd）";
			} else {
				errorMessage = "参数类型错误：" + causeMessage;
			}
		}

		response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
		ErrorResponse error = new ErrorResponse("VALIDATION_ERROR", errorMessage);
		return HttpResponseEntity.badRequest().body(error);
	}

	/**
	 * 处理参数类型不匹配异常
	 */
	@ExceptionHandler(TypeMismatchException.class)
	public HttpResponseEntity<ErrorResponse> handleTypeMismatch(
			TypeMismatchException ex, HttpServletResponse response) {
		String errorMessage = "参数类型错误";
		if (ex.getPropertyName() != null && ex.getRequiredType() != null) {
			errorMessage = String.format("参数 '%s' 的类型应为 %s", ex.getPropertyName(), ex.getRequiredType().getSimpleName());
		}

		response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
		ErrorResponse error = new ErrorResponse("VALIDATION_ERROR", errorMessage);
		return HttpResponseEntity.badRequest().body(error);
	}

	/**
	 * 处理异步任务异常（CompletionException）
	 * 当调用CompletableFuture.get()或join()时抛出的异常
	 */
	@ExceptionHandler(CompletionException.class)
	public HttpResponseEntity<ErrorResponse> handleCompletionException(
			CompletionException ex, HttpServletResponse response) {

		// 获取根本原因
		Throwable cause = ex.getCause();

		// 如果是业务异常，按业务异常处理
		if (cause instanceof BusinessException) {
			return handleBusinessException((BusinessException) cause, response);
		}

		// 如果是超时异常
		if (cause instanceof TimeoutException) {
			response.setStatus(HttpResponseStatus.GATEWAY_TIMEOUT.value());
			ErrorResponse error = new ErrorResponse("ASYNC_TIMEOUT", "异步任务执行超时");
			return HttpResponseEntity.status(HttpResponseStatus.GATEWAY_TIMEOUT).body(error);
		}

		// 其他异步异常
		log.error("异步任务执行异常：{}", ex.getMessage(), ex);
		response.setStatus(HttpResponseStatus.INTERNAL_SERVER_ERROR.value());
		ErrorResponse error = new ErrorResponse("ASYNC_ERROR", "异步任务执行失败");
		return HttpResponseEntity.badRequest().body(error);
	}

	/**
	 * 处理超时异常
	 */
	@ExceptionHandler(TimeoutException.class)
	public HttpResponseEntity<ErrorResponse> handleTimeoutException(
			TimeoutException ex, HttpServletResponse response) {
		response.setStatus(HttpResponseStatus.GATEWAY_TIMEOUT.value());
		log.warn("请求超时：{}", ex.getMessage());
		ErrorResponse error = new ErrorResponse("TIMEOUT", "请求处理超时");
		return HttpResponseEntity.status(HttpResponseStatus.REQUEST_TIMEOUT).body(error);
	}

	/**
	 * 处理权限不足异常
	 */
	@ExceptionHandler(AuthorizationDeniedException.class)
	public HttpResponseEntity<ErrorResponse> handleAccessDenied(AuthorizationDeniedException e) {
		ErrorResponse error = new ErrorResponse(
				"ACCESS_DENIED",
				"您没有权限访问该资源"
		);
		return HttpResponseEntity.status(HttpResponseStatus.FORBIDDEN).body(error); // 403
	}

	/**
	 * 处理请求方法不支持异常
	 */
	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public HttpResponseEntity<ErrorResponse> handleRequestMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
		log.warn("不支持的请求方法：{}，支持的方法：{}", ex.getMethod(), ex.getSupportedMethods());
		String supportedMethods = ex.getSupportedMethods() != null ? ex.getSupportedMethods().toString() : "";
		ErrorResponse error = new ErrorResponse(
				"METHOD_NOT_ALLOWED",
				"不支持的请求方法：" + ex.getMethod() + "，支持的方法：" + supportedMethods
		);
		return HttpResponseEntity.status(HttpResponseStatus.METHOD_NOT_ALLOWED).body(error); // 405
	}

	/**
	 * 处理请求媒体类型不支持异常
	 */
	@ExceptionHandler(HttpMediaTypeNotSupportedException.class)
	public HttpResponseEntity<ErrorResponse> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
		log.warn("不支持的媒体类型：{}，支持的媒体类型：{}", ex.getContentType(), ex.getSupportedMediaTypes());
		String supportedTypes = ex.getSupportedMediaTypes() != null ? ex.getSupportedMediaTypes().toString() : "";
		ErrorResponse error = new ErrorResponse(
				"UNSUPPORTED_MEDIA_TYPE",
				"不支持的媒体类型：" + ex.getContentType() + "，支持的媒体类型：" + supportedTypes
		);
		return HttpResponseEntity.status(HttpResponseStatus.UNSUPPORTED_MEDIA_TYPE).body(error); // 415
	}

	/**
	 * 处理所有其他未捕获的异常
	 */
	@ExceptionHandler(Exception.class)
	public HttpResponseEntity<ErrorResponse> handleAllExceptions(
			Exception ex, HttpServletResponse response) {

		// 记录完整的异常堆栈
		log.error("未处理的异常：{}", ex.getMessage(), ex);

		response.setStatus(HttpResponseStatus.INTERNAL_SERVER_ERROR.value());

		// 生产环境隐藏详细错误信息
		String message = "系统内部错误";
		ErrorResponse error = new ErrorResponse("INTERNAL_ERROR", message);
		return HttpResponseEntity.badRequest().body(error);
	}

	@Data
	public static class ErrorResponse {
		private final String code;
		private final String message;
		private final Long timestamp;

		public ErrorResponse(String code, String message) {
			this.code = code;
			this.message = message;
			this.timestamp = System.currentTimeMillis();
		}
	}
}
