package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.common.constants.AuthConstant;
import com.tongxin.smartmall.common.constants.BizConstant;
import com.tongxin.smartmall.domain.bo.auth.LoginBo;
import com.tongxin.smartmall.domain.bo.auth.LogoutBo;
import com.tongxin.smartmall.domain.bo.auth.PreRegisterBo;
import com.tongxin.smartmall.domain.bo.auth.RegisterBo;
import com.tongxin.smartmall.domain.converter.auth.DTOLoginBoConverter;
import com.tongxin.smartmall.domain.converter.auth.DTOPreRegisterBoConverter;
import com.tongxin.smartmall.domain.converter.auth.DTORegisterBoConverter;
import com.tongxin.smartmall.domain.dto.auth.LoginDTO;
import com.tongxin.smartmall.domain.dto.auth.PreRegisterDTO;
import com.tongxin.smartmall.domain.dto.auth.RegisterDTO;
import com.tongxin.smartmall.domain.http.CustomMessage;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.LoginRegisterService;
import com.tongxin.smartmall.utils.IpUtil;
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
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Title: LoginRegisterController
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.controller
 * @Date: 2026/1/26 10:36
 * @Description: 登录注册控制器
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@Tag(name = "基本用户注册登录认证", description = "用户注册、登录发送等接口")
public class LoginRegisterController {

	@Autowired
	private LoginRegisterService loginRegisterService;

	/** http状态码为200
	 * 获取当前用户的所有权限
	 * 响应如下：
	 * {
	 *   "username": "merchant",
	 *   "authorities": [
	 *     "ROLE_USER"
	 *   ]
	 * }
	 */
	@GetMapping("/test/1")
	public Object debugAuth() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return Map.of(
				"username", auth.getName(),
				"authorities", auth.getAuthorities().stream()
						.map(GrantedAuthority::getAuthority)
						.collect(Collectors.toList())
		);
	}

	/** http状态码为201
	 * 响应如下：
	 * {
	 *   "headers": {},
	 *   "body": "测试成功",
	 *   "statusCode": "CREATED",
	 *   "statusCodeValue": 201
	 * }
	 */
	//T(类全限定名) 是 SpEL (Spring Expression Language) 的语法，用于引用静态常量 / 方法；
	@PreAuthorize("hasAnyRole(T(com.tongxin.smartmall.common.constants.AuthConstant.Role).REGISTERABLE_ROLE_LIST)")
	@GetMapping("/test/2")
	public HttpResponseEntity<?> test2(HttpServletResponse httpServletResponse){
		httpServletResponse.setStatus(HttpResponseStatus.CREATED.value());
		return HttpResponseEntity.status(HttpResponseStatus.CREATED).body("测试成功");
	}

	/** http状态码为201
	 * 响应如下：
	 * {
	 *   "headers": {},
	 *   "body": {
	 *     "code": 200,
	 *     "message": "操作成功",
	 *     "data": "nice",
	 *     "timestamp": "2026-01-28 16:16:29"
	 *   },
	 *   "statusCode": "CREATED",
	 *   "statusCodeValue": 201
	 * }
	 */
//	@PreAuthorize("@securityExpressionUtil.hasAnyRole(T(com.tongxin.smartmall.common.constants.AuthConstant.Role).ADMIN_LIST)")
	@PreAuthorize("@securityExpressionUtil.hasAnyAdminRole()")// 简化
	@Deprecated
	@GetMapping("/test/3")
	public HttpResponseEntity<?> test3(HttpServletResponse httpServletResponse){
		httpServletResponse.setStatus(HttpResponseStatus.CREATED.value());
		return HttpResponseEntity.status(HttpResponseStatus.CREATED).body(CustomMessage.success("nice"));
	}

	/** http状态码为201
	 * 响应如下：
	 * {
	 *   "code": 200,
	 *   "message": "操作成功",
	 *   "data": "nice",
	 *   "timestamp": "2026-01-29 21:44:15"
	 * }
	 */
	@PreAuthorize("hasRole('" + AuthConstant.Role.USER + "') and hasAuthority('"+ AuthConstant.Permission.ORDER_VIEW_OWN +"')")
	@GetMapping("/test/4")
	public ResponseEntity<?> test4(HttpServletResponse httpServletResponse){
		return ResponseEntity.status(HttpStatus.CREATED).body(CustomMessage.success("nice"));
	}

	/**
	 * 普通用户预注册接口
	 * @param request http请求
	 * @param response http响应
	 * @param dto 预注册dto
	 * @return 预注册结果
	 */
	@Operation(
			summary = "预注册（发送验证码）",
			description = "用户提交邮箱进行预注册，系统将发送验证码到该邮箱。IP 地址会自动记录。",
			requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
					description = "预注册请求体",
					required = true,
					content = @Content(mediaType = BizConstant.MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = PreRegisterDTO.class)
					)
			),
			responses = {
					@ApiResponse(
							responseCode = BizConstant.Swagger.OK,
							description = "成功发送验证码",
							content = @Content(mediaType = BizConstant.MediaType.APPLICATION_JSON,
									schema = @Schema(contentMediaType = BizConstant.Swagger.TYPE_STRING,
									example = """
									{
										"headers": {},
										"body": "成功发送验证码",
										"statusCode": "OK",
										"statusCodeValue": 200
									}
									""")
							)
					),
					@ApiResponse(
							responseCode = BizConstant.Swagger.BAD_REQUEST,
							description = "请求参数错误或验证码发送失败",
//							content = @Content(mediaType = BizConstant.MediaType.APPLICATION_JSON,
//									schema = @Schema(implementation = HttpResponseEntity.class))
							content = @Content(mediaType = BizConstant.MediaType.APPLICATION_JSON,
									schema = @Schema(contentMediaType = BizConstant.Swagger.TYPE_STRING,
									example = """
									{
										"headers": {},
										"body": "验证码发送失败",
										"statusCode": "BAD_REQUEST",
										"statusCodeValue": 400
									}
									""")
							)
					)
			}
	)
	@PostMapping("/pre-register")
	public HttpResponseEntity<?> preRegister(HttpServletRequest request,
											 HttpServletResponse response,
											 @Validated @RequestBody PreRegisterDTO dto){
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);
		try {
			PreRegisterBo preRegisterBo = DTOPreRegisterBoConverter.INSTANCE.dtoToBo(dto);
			preRegisterBo.setIp(clientIp);
			loginRegisterService.doPreRegister(preRegisterBo);
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body("成功发送验证码");
		} catch (BusinessException e) {
			log.error("预注册失败，邮箱：{}，预注册信息：{}，错误信息：{}", dto.getEmail(), dto, e.getMessage());
			throw e; // 再次抛出，由全局异常处理器处理
		} catch (Exception e){
			log.error("预注册失败，邮箱：{}，预注册信息：{}，IP：{}，错误信息：{}",
					dto.getEmail(),
					dto,
					clientIp,
					e.getMessage());
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	/**
	 * 普通用户注册接口（验证预注册信息并将预注册信息完成注册）
	 * @param request http请求
	 * @param response http响应
	 * @param dto 注册dto
	 * @return 注册成功信息
	 */
	@Operation(
			summary = "注册，验证预注册信息与验证码",
			description = "用户发送验证码之后，将邮箱与验证码匹配，正确则将预注册信息有效化",
			requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
					description = "注册请求体",
					required = true,
					content = @Content(mediaType = BizConstant.MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = RegisterDTO.class)
					)
			),
			responses = {
					@ApiResponse(
							responseCode = BizConstant.Swagger.OK,
							description = "注册成功",
							content = @Content(mediaType = BizConstant.MediaType.APPLICATION_JSON,
									schema = @Schema(type = BizConstant.Swagger.TYPE_STRING,
									example = """
									{
										"headers": {},
										"body": "注册成功",
										"statusCode": "OK",
										"statusCodeValue": 200
									}
									""")
							)
					),
					@ApiResponse(
							responseCode = BizConstant.Swagger.BAD_REQUEST,
							description = "注册失败",
							content = @Content(mediaType = BizConstant.MediaType.APPLICATION_JSON,
									schema = @Schema(type = BizConstant.Swagger.TYPE_STRING,
									example = """
           							{
										"headers": {},
										"body": "注册失败",
										"statusCode": "BAD_REQUEST",
										"statusCodeValue": 400
									}
									"""))
					)

			}
	)
	@PostMapping("/register")
	public HttpResponseEntity<?> register(HttpServletRequest request,
										  HttpServletResponse response,
										  @Validated @RequestBody RegisterDTO dto){
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);
		try {
			RegisterBo bo = DTORegisterBoConverter.instance.dtoToBo(dto);

			loginRegisterService.doRegister(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body("注册成功");
		} catch (BusinessException e){
			log.error("注册失败，邮箱：{}，注册信息：{}，错误信息：{}", dto.getEmail(), dto, e.getMessage());
			throw e;
		} catch (Exception e){
			log.error("预注册失败，邮箱：{}，预注册信息：{}，IP：{}，错误信息：{}",
					dto.getEmail(),
					dto,
					clientIp,
					e.getMessage());
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	/**
	 * 用户登录接口
	 * @param request http请求
	 * @param response http响应
	 * @param dto 登录dto
	 * @return 登录token
	 */
	@Operation(
			summary = "用户登录接口",
			description = "可以通过用户名或者邮箱+密码登录",
			requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
					description = "登录请求体",
					required = true,
					content = @Content(mediaType = BizConstant.MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = LoginDTO.class)
					)
			),
			responses = {
					@ApiResponse(
							responseCode = BizConstant.Swagger.OK,
							description = "登录成功",
							content = @Content(mediaType = BizConstant.MediaType.APPLICATION_JSON,
									schema = @Schema(type = BizConstant.Swagger.TYPE_STRING,
											example = """
											{
												"headers": {},
												"body": {
												"token": "eyJhbGciOiJSUzI1NiJ9.example-payload.example-signature"
												},
												"statusCode": "OK",
												"statusCodeValue": 200
											}
											""")
							)
					),
					@ApiResponse(
							responseCode = BizConstant.Swagger.BAD_REQUEST,
							description = "登录失败",
							content = @Content(mediaType = BizConstant.MediaType.APPLICATION_JSON,
									schema = @Schema(type = BizConstant.Swagger.TYPE_STRING,
											example = """
											{
												"headers": {},
												"body": {
												"code": "USER.LOGIN.INFO_INCORRECT",
												"message": "用户名或密码错误！",
												"timestamp": 1770210322045
												},
												"statusCode": "BAD_REQUEST",
												"statusCodeValue": 400
											}
											"""))
					)

			}
	)
	@PostMapping("/login")
	public HttpResponseEntity<?> login(HttpServletRequest request,
									   HttpServletResponse response,
									   @Validated @RequestBody LoginDTO dto){
		// 登录接口（生成 JWT + 写入白名单）
		// 单点登录（SSO）登录时先踢掉该用户所有旧会话：
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);
		try {
			LoginBo bo = DTOLoginBoConverter.instance.dtoToBo(dto);
			bo.setIp(clientIp);
			String token = loginRegisterService.doLogin(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(Map.of(
					BizConstant.Auth.TOKEN,
					token
			));
		} catch (BusinessException e) {
			log.error("登录失败，登录信息：{}，错误信息：{}", dto, e.getMessage());
			throw e;
		} catch (Exception e){
			log.error("登录失败，登录信息：{}，IP：{}，错误信息：{}",
					dto,
					clientIp,
					e.getMessage());
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	/**
	 * 退出登录方法
	 * @param request http请求
	 * @param response http响应
	 * @return 退出登录结果
	 */
	@Operation(
			summary = "退出登录接口",
			description = "通过请求头中的Token（Authorization）退出登录，移除Token白名单",
			parameters = {
					@Parameter(
							name = "Authorization",
							in = ParameterIn.HEADER,
							required = true,
							description = "登录时获取的JWT Token（格式：Bearer {token}）",
							example = "Bearer eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJtZXJjaGFudCIsInJvbGVDb2RlcyI6WyJNRVJDSEFOVCIsIlVTRVIiXSwiaWF0IjoxNzcwMjA5MDQwLCJleHAiOjE3NzA4MTM4NDB9"
					)
			},
			responses = {
					@ApiResponse(
							responseCode = BizConstant.Swagger.OK, // 对应200
							description = "退出登录成功",
							content = @Content(
									mediaType = BizConstant.MediaType.APPLICATION_JSON,
									schema = @Schema(
											type = BizConstant.Swagger.TYPE_OBJECT,
											description = "退出登录成功响应"
									),
									examples = @ExampleObject(
											name = "退出登录成功示例",
											value = """
                                                {
                                                  "headers": {},
                                                  "body": "成功退出登录",
                                                  "statusCode": "OK",
                                                  "statusCodeValue": 200
                                                }
                                                """
									)
							)
					),
					@ApiResponse(
							responseCode = BizConstant.Swagger.BAD_REQUEST,
							description = "退出登录失败（如Token无效/为空）",
							content = @Content(
									mediaType = BizConstant.MediaType.APPLICATION_JSON,
									schema = @Schema(
											type = BizConstant.Swagger.TYPE_OBJECT,
											description = "退出登录失败响应"
									),
									examples = @ExampleObject(
											name = "退出登录失败示例",
											value = """
                                                {
                                                  "headers": {},
                                                  "body": {
                                                    "code": "USER.LOGOUT.FAIL",
                                                    "message": "Token无效，退出登录失败！",
                                                    "timestamp": 1770210322045
                                                  },
                                                  "statusCode": "BAD_REQUEST",
                                                  "statusCodeValue": 400
                                                }
                                                """
									)
							)
					)
			}
	)
	@PostMapping("/logout")
	public HttpResponseEntity<?> logout(HttpServletRequest request,
										HttpServletResponse response){
		// 登出接口（从白名单移除）
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);
		try {
			LogoutBo bo = LogoutBo.builder().request(request).ip(clientIp).build();
			loginRegisterService.doLogout(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok("成功退出登录");
		} catch (BusinessException e) {
			log.error("退出登录失败，IP：{}", clientIp);
			throw e;
		} catch (Exception e){
			log.error("退出登录失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}
}
