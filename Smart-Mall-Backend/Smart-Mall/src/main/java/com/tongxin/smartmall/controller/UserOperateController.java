package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.domain.bo.user.UserCommentBO;
import com.tongxin.smartmall.domain.converter.user.DTOUserCommentBoConverter;
import com.tongxin.smartmall.domain.dto.user.ProductCommentListDTO;
import com.tongxin.smartmall.domain.dto.user.UserCommentDTO;
import com.tongxin.smartmall.domain.vo.user.UserAddressVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.domain.bo.user.UserAddressBo;
import com.tongxin.smartmall.domain.bo.user.UserModifyBo;
import com.tongxin.smartmall.domain.converter.user.DTOUserAddressBoConverter;
import com.tongxin.smartmall.domain.converter.user.DTOUserModifyBoConverter;
import com.tongxin.smartmall.domain.dto.user.UserAddressDTO;
import com.tongxin.smartmall.domain.dto.user.UserModifyDTO;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.domain.vo.user.UserInfoVo;
import com.tongxin.smartmall.service.UserOperateService;
import com.tongxin.smartmall.service.impl.TokenWhitelistService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import com.tongxin.smartmall.utils.IpUtil;
import com.tongxin.smartmall.utils.config.FileUploadConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Title: UserOperateController
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.controller
 * @Date: 2026/2/5 13:36
 * @Description: 用户操作控制器
 */
@Slf4j
@RestController
@RequestMapping("/user")
@Tag(name = "用户操作控制器", description = "用户信息修改等")
@RequiredArgsConstructor
@Validated
public class UserOperateController {

	private final UserOperateService userOperateService;
	private final TokenWhitelistService tokenWhitelistService;
	private final DTOUserModifyBoConverter dtoUserModifyBoConverter;

	private final DTOUserAddressBoConverter dtoUserAddressBoConverter;

	 private final DTOUserCommentBoConverter dtoUserCommentBoConverter;

	/**
	 * 获取当前用户信息
	 * @param request http请求
	 * @param response http响应
	 * @return 当前用户信息
	 */
	@Operation(
			summary = "获取当前用户信息",
			description = "获取当前登录用户的详细信息",
			parameters = {
					@Parameter(
							name = "Authorization",
							in = ParameterIn.HEADER,
							required = true,
							description = "登录时获取的JWT Token（格式：Bearer {token}）",
							example = "Bearer eyJhbGciOiJSUzI1NiJ9..."
					)
			},
			responses = {
					@ApiResponse(
							responseCode = "200",
							description = "获取成功",
							content = @Content(
									mediaType = "application/json",
									schema = @Schema(implementation = UserInfoVo.class),
									examples = @ExampleObject(
											name = "获取成功示例",
											value = """
												{
												  "headers": {},
												  "body": {
												    "id": 1,
												    "username": "zhangsan",
												    "email": "zhangsan@example.com",
												    "phone": "13800138000",
												    "nickname": "张三",
												    "avatar": "https://example.com/avatar.jpg",
												    "gender": 1,
												    "birthday": "1990-01-01",
												    "status": 1,
												    "createTime": "2026-01-01T10:00:00",
												    "lastLoginTime": "2026-03-07T10:00:00"
												},
												"statusCode": "OK",
												"statusCodeValue": 200
											}
											"""
							)
					)
					),
					@ApiResponse(
							responseCode = "400",
							description = "获取失败（Token无效或用户不存在）"
					)
			}
	)
	@GetMapping("/curr-user-info")
	public HttpResponseEntity<?> getCurrUserInfo(HttpServletRequest request,
											   HttpServletResponse response) {
		// 设置响应编码
		response.setCharacterEncoding(CharEncoding.UTF_8);
		// 获取客户端IP
		String clientIp = IpUtil.getRealIp(request);

		try {
			// 从请求头中提取Token
			String token = ExtractTokenUtil.extractToken(request);
			if (token == null) {
				log.warn("获取用户信息失败，未获取到Token，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("未获取到登录凭证");
			}

			// 从Token中获取会话信息
			TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
			if (session == null || session.getUserId() == null) {
				log.warn("获取用户信息失败，Token无效或已过期，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
			}

			// 调用Service获取用户信息
			UserInfoVo userInfo = userOperateService.getCurrUserInfo(session.getUserId());

			// 设置响应状态码并返回成功结果
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok(userInfo);

		} catch (BusinessException e) {
			// 业务异常，记录日志并抛出给全局异常处理器
			log.error("获取用户信息失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			throw e;
		} catch (Exception e) {
			// 系统异常，记录日志并返回400错误
			log.error("获取用户信息失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	// 获取指定用户信息

	/**
	 * 用户修改个人信息
	 * @param request http请求
	 * @param response http响应
	 * @param dto 用户修改信息DTO
	 * @return 修改结果
	 */
	@Operation(
			summary = "用户修改个人信息",
			description = "用户修改个人信息，包括昵称、头像、性别、生日、邮箱、手机号。头像通过文件上传",
			parameters = {
					@Parameter(
							name = "Authorization",
							in = ParameterIn.HEADER,
							required = true,
							description = "登录时获取的JWT Token（格式：Bearer {token}）",
							example = "Bearer eyJhbGciOiJSUzI1NiJ9..."
					)
			},
			requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
					description = "用户修改信息参数（表单形式，支持文件上传）",
					required = true,
					content = @Content(
							mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
							schema = @Schema(implementation = UserModifyDTO.class)
					)
			),
			responses = {
					@ApiResponse(
							responseCode = "200",
							description = "修改成功",
							content = @Content(
									mediaType = "application/json",
									schema = @Schema(type = "object"),
									examples = @ExampleObject(
											name = "修改成功示例",
											value = """
												{
												  "headers": {},
												  "body": "个人信息修改成功",
												  "statusCode": "OK",
												  "statusCodeValue": 200
												}
												"""
								)
							)
					),
					@ApiResponse(
							responseCode = "400",
							description = "修改失败（参数错误或业务异常）"
					)
			}
	)
	@PutMapping(value = "/modify-info", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public HttpResponseEntity<?> modifyUserInfo(HttpServletRequest request,
												HttpServletResponse response,
												@Valid @ModelAttribute UserModifyDTO dto) {
		// 设置响应编码
		response.setCharacterEncoding(CharEncoding.UTF_8);
		// 获取客户端IP
		String clientIp = IpUtil.getRealIp(request);

		try {
			// 从请求头中提取Token
			String token = ExtractTokenUtil.extractToken(request);
			if (token == null) {
				log.warn("修改个人信息失败，未获取到Token，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("未获取到登录凭证");
			}

			// 从Token中获取会话信息
			TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
			if (session == null || session.getUserId() == null) {
				log.warn("修改个人信息失败，Token无效或已过期，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
			}

			// 构建BO对象
			UserModifyBo bo = dtoUserModifyBoConverter.dtoToBo(
					dto,
					session.getUserId(),
					request,
					clientIp,
					LocalDateTime.now()
			);

			// 手动设置头像文件（Converter中已忽略该字段映射）
			bo.setAvatarFile(dto.getAvatar());

			// 调用Service执行修改（包含头像上传逻辑）
			userOperateService.modifyUserInfo(bo);

			// 设置响应状态码并返回成功结果
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok("个人信息修改成功");

		} catch (BusinessException e) {
			// 业务异常，记录日志并抛出给全局异常处理器
			log.error("修改个人信息失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			throw e;
		} catch (Exception e) {
			// 系统异常，记录日志并返回400错误
			log.error("修改个人信息失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	/**
	 * 用户添加地址
	 * @param request http请求
	 * @param response http响应
	 * @param dto 用户地址DTO
	 * @return 添加结果
	 */
	@Operation(
			summary = "用户添加地址",
			description = "用户添加收货地址，支持设置默认地址",
			parameters = {
					@Parameter(
							name = "Authorization",
							in = ParameterIn.HEADER,
							required = true,
							description = "登录时获取的JWT Token（格式：Bearer {token}）",
							example = "Bearer eyJhbGciOiJSUzI1NiJ9..."
					)
			},
			requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
					description = "用户地址信息",
					required = true,
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = UserAddressDTO.class)
					)
			),
			responses = {
					@ApiResponse(
							responseCode = "200",
							description = "添加成功",
							content = @Content(
									mediaType = "application/json",
									schema = @Schema(type = "object"),
									examples = @ExampleObject(
											name = "添加成功示例",
											value = """
											{
											  "headers": {},
											  "body": "地址添加成功",
											  "statusCode": "OK",
											  "statusCodeValue": 200
											}
											"""
									)
							)
					),
					@ApiResponse(
							responseCode = "400",
							description = "添加失败（参数错误或业务异常）"
					)
			}
	)
	@PostMapping("/address")
	public HttpResponseEntity<?> addAddress(HttpServletRequest request, 
														HttpServletResponse response, 
														@Valid @RequestBody UserAddressDTO dto) {
		// 设置响应编码
		response.setCharacterEncoding(CharEncoding.UTF_8);
		// 获取客户端IP
		String clientIp = IpUtil.getRealIp(request);

		try {
			// 从请求头中提取Token
			String token = ExtractTokenUtil.extractToken(request);
			if (token == null) {
				log.warn("添加地址失败，未获取到Token，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("未获取到登录凭证");
			}

			// 从Token中获取会话信息
			TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
			if (session == null || session.getUserId() == null) {
				log.warn("添加地址失败，Token无效或已过期，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
			}

			// 构建BO对象
			UserAddressBo bo = dtoUserAddressBoConverter.dtoToBo(dto);
			bo.setUserId(session.getUserId());
			bo.setRequest(request);
			bo.setIp(clientIp);

			// 调用Service执行添加
			userOperateService.addAddress(bo);

			// 设置响应状态码并返回成功结果
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok("地址添加成功");

		} catch (BusinessException e) {
			// 业务异常，记录日志并抛出给全局异常处理器
			log.error("添加地址失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			throw e;
		} catch (Exception e) {
			// 系统异常，记录日志并返回400错误
			log.error("添加地址失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	/**
	 * 用户修改地址
	 * @param request http请求
	 * @param response http响应
	 * @param addressId 地址ID
	 * @param dto 用户地址DTO
	 * @return 修改结果
	 */
	@Operation(
			summary = "用户修改地址",
			description = "用户修改收货地址，支持设置默认地址",
			parameters = {
					@Parameter(
							name = "Authorization",
							in = ParameterIn.HEADER,
							required = true,
							description = "登录时获取的JWT Token（格式：Bearer {token}）",
							example = "Bearer eyJhbGciOiJSUzI1NiJ9..."
					),
					@Parameter(
							name = "addressId",
							in = ParameterIn.PATH,
							required = true,
							description = "地址ID",
							example = "1"
					)
			},
			requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
					description = "用户地址信息",
					required = true,
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = UserAddressDTO.class)
					)
			),
			responses = {
					@ApiResponse(
							responseCode = "200",
							description = "修改成功",
							content = @Content(
									mediaType = "application/json",
									schema = @Schema(type = "object"),
									examples = @ExampleObject(
											name = "修改成功示例",
											value = """
											{
											  "headers": {},
											  "body": "地址修改成功",
											  "statusCode": "OK",
											  "statusCodeValue": 200
											}
											"""
									)
							)
					),
					@ApiResponse(
							responseCode = "400",
							description = "修改失败（参数错误或业务异常）"
					)
			}
	)
	@PutMapping("/address/{addressId}")
	public HttpResponseEntity<?> updateAddress(HttpServletRequest request, 
															HttpServletResponse response, 
															@PathVariable Long addressId, 
															@Valid @RequestBody UserAddressDTO dto) {
		// 设置响应编码
		response.setCharacterEncoding(CharEncoding.UTF_8);
		// 获取客户端IP
		String clientIp = IpUtil.getRealIp(request);

		try {
			// 从请求头中提取Token
			String token = ExtractTokenUtil.extractToken(request);
			if (token == null) {
				log.warn("修改地址失败，未获取到Token，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("未获取到登录凭证");
			}

			// 从Token中获取会话信息
			TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
			if (session == null || session.getUserId() == null) {
				log.warn("修改地址失败，Token无效或已过期，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
			}

			// 构建BO对象
			UserAddressBo bo = dtoUserAddressBoConverter.dtoToBo(dto);
			bo.setId(addressId);
			bo.setUserId(session.getUserId());
			bo.setRequest(request);
			bo.setIp(clientIp);

			// 调用Service执行修改
			userOperateService.updateAddress(bo);

			// 设置响应状态码并返回成功结果
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok("地址修改成功");

		} catch (BusinessException e) {
			// 业务异常，记录日志并抛出给全局异常处理器
			log.error("修改地址失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			throw e;
		} catch (Exception e) {
			// 系统异常，记录日志并返回400错误
			log.error("修改地址失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	/**
	 * 用户删除地址
	 * @param request http请求
	 * @param response http响应
	 * @param addressId 地址ID
	 * @return 删除结果
	 */
	@Operation(
			summary = "用户删除地址",
			description = "用户删除收货地址",
			parameters = {
					@Parameter(
							name = "Authorization",
							in = ParameterIn.HEADER,
							required = true,
							description = "登录时获取的JWT Token（格式：Bearer {token}）",
							example = "Bearer eyJhbGciOiJSUzI1NiJ9..."
					),
					@Parameter(
							name = "addressId",
							in = ParameterIn.PATH,
							required = true,
							description = "地址ID",
							example = "1"
					)
			},
			responses = {
					@ApiResponse(
							responseCode = "200",
							description = "删除成功",
							content = @Content(
									mediaType = "application/json",
									schema = @Schema(type = "object"),
									examples = @ExampleObject(
											name = "删除成功示例",
											value = """
											{
											  "headers": {},
											  "body": "地址删除成功",
											  "statusCode": "OK",
											  "statusCodeValue": 200
											}
											"""
									)
							)
					),
					@ApiResponse(
							responseCode = "400",
							description = "删除失败（参数错误或业务异常）"
					)
			}
	)
	@DeleteMapping("/address/{addressId}")
	public HttpResponseEntity<?> deleteAddress(HttpServletRequest request, 
															HttpServletResponse response, 
															@PathVariable Long addressId) {
		// 设置响应编码
		response.setCharacterEncoding(CharEncoding.UTF_8);
		// 获取客户端IP
		String clientIp = IpUtil.getRealIp(request);

		try {
			// 从请求头中提取Token
			String token = ExtractTokenUtil.extractToken(request);
			if (token == null) {
				log.warn("删除地址失败，未获取到Token，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("未获取到登录凭证");
			}

			// 从Token中获取会话信息
			TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
			if (session == null || session.getUserId() == null) {
				log.warn("删除地址失败，Token无效或已过期，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
			}

			// 调用Service执行删除
			userOperateService.deleteAddress(addressId, session.getUserId());

			// 设置响应状态码并返回成功结果
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok("地址删除成功");

		} catch (BusinessException e) {
			// 业务异常，记录日志并抛出给全局异常处理器
			log.error("删除地址失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			throw e;
		} catch (Exception e) {
			// 系统异常，记录日志并返回400错误
			log.error("删除地址失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	/**
	 * 获取用户地址列表
	 * @param request http请求
	 * @param response http响应
	 * @return 地址列表
	 */
	@Operation(
			summary = "获取用户地址列表",
			description = "获取当前登录用户的所有收货地址",
			parameters = {
					@Parameter(
							name = "Authorization",
							in = ParameterIn.HEADER,
							required = true,
							description = "登录时获取的JWT Token（格式：Bearer {token}）",
							example = "Bearer eyJhbGciOiJSUzI1NiJ9..."
					)
			},
			responses = {
					@ApiResponse(
							responseCode = "200",
							description = "获取成功",
							content = @Content(
									mediaType = "application/json",
									schema = @Schema(implementation = com.tongxin.smartmall.domain.vo.user.UserAddressVo.class)
							)
					),
					@ApiResponse(
							responseCode = "400",
							description = "获取失败（参数错误或业务异常）"
					)
			}
	)
	@GetMapping("/address/list")
	public HttpResponseEntity<?> getAddressList(HttpServletRequest request,
												HttpServletResponse response) {
		// 设置响应编码
		response.setCharacterEncoding(CharEncoding.UTF_8);
		// 获取客户端IP
		String clientIp = IpUtil.getRealIp(request);

		try {
			// 从请求头中提取Token
			String token = ExtractTokenUtil.extractToken(request);
			if (token == null) {
				log.warn("获取地址列表失败，未获取到Token，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("未获取到登录凭证");
			}

			// 从Token中获取会话信息
			TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
			if (session == null || session.getUserId() == null) {
				log.warn("获取地址列表失败，Token无效或已过期，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
			}

			// 调用Service获取地址列表
			List<UserAddressBo> addressBoList = userOperateService.getAddressList(session.getUserId());

			// 转换为VO列表
			List<UserAddressVo> addressVoList = addressBoList.stream()
					.map(dtoUserAddressBoConverter::boToVo)
					.collect(Collectors.toList());

			// 设置响应状态码并返回成功结果
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok(addressVoList);

		} catch (BusinessException e) {
			// 业务异常，记录日志并抛出给全局异常处理器
			log.error("获取地址列表失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			throw e;
		} catch (Exception e) {
			// 系统异常，记录日志并返回400错误
			log.error("获取地址列表失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}
	// 用户评论
	@Operation(
			summary = "用户评论", description = "用户评论"
	)
	@PostMapping("/comment")
	public HttpResponseEntity<?> comment(HttpServletRequest request,
										 HttpServletResponse response,
										 @Validated @RequestBody UserCommentDTO dto) {
		// 设置响应编码
		response.setCharacterEncoding(CharEncoding.UTF_8);
		// 获取客户端IP
		String clientIp = IpUtil.getRealIp(request);
		try {
			// 从请求头中提取Token
			String token = ExtractTokenUtil.extractToken(request);
			if (token == null) {
				log.warn("用户评论失败，未获取到Token，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("未获取到登录凭证");
			}

			// 从Token中获取会话信息
			TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
			if (session == null || session.getUserId() == null) {
				log.warn("用户评论失败，Token无效或已过期，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
			}

			// 构建BO对象
			UserCommentBO bo = dtoUserCommentBoConverter.dtoToBo(dto, session.getUserId(), clientIp);

			// 调用Service执行评论
			userOperateService.comment(bo);

			// 设置响应状态码并返回成功结果
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok("评论成功");

		}catch (BusinessException e){
			log.error("用户评论失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			throw e;

		}catch (Exception e){
			log.error("用户评论失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}

	}
	// 获取该商品的评论列表
	@Operation(
			summary = "获取该商品的评论列表", description = "获取该商品的评论列表"
	)
	@GetMapping("/comment/list")
	public HttpResponseEntity<?> getCommentList(HttpServletRequest request,
											  HttpServletResponse response,
											  @ModelAttribute ProductCommentListDTO productCommentListDTO) {
		// 设置响应编码
		response.setCharacterEncoding(CharEncoding.UTF_8);
		// 获取客户端IP
		String clientIp = IpUtil.getRealIp(request);

		try {
			// 从请求头中提取Token
			String token = ExtractTokenUtil.extractToken(request);
			if (token == null) {
				log.warn("获取该商品用户评论失败，未获取到Token，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("未获取到登录凭证");
			}

			// 从Token中获取会话信息
			TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
			if (session == null || session.getUserId() == null) {
				log.warn("获取该商品用户评论失败，Token无效或已过期，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
			}

			// 验证商品ID是否为空
			if (productCommentListDTO.getProductId() == null) {
				log.warn("获取该商品用户评论失败，商品ID不能为空，IP：{}", clientIp);
				response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
				return HttpResponseEntity.badRequest().body("商品ID不能为空");
			}

			// 调用Service获取评论列表
			List<UserCommentBO> commentList = userOperateService.getProductCommentList(
					productCommentListDTO.getProductId(),
					productCommentListDTO.getCurrentPage(),
					productCommentListDTO.getPageSize()
			);

			// 设置响应状态码并返回成功结果
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok(commentList);

		}catch (BusinessException e){
			log.error("获取该商品用户评论失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			throw e;

		}catch (Exception e){
			log.error("获取该商品用户评论失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}



}
