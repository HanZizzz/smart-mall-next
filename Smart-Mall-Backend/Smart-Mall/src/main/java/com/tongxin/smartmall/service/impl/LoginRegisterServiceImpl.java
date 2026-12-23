package com.tongxin.smartmall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tongxin.smartmall.common.constants.*;
import com.tongxin.smartmall.domain.bo.auth.LoginBo;
import com.tongxin.smartmall.domain.bo.auth.LogoutBo;
import com.tongxin.smartmall.domain.bo.auth.PreRegisterBo;
import com.tongxin.smartmall.domain.bo.auth.RegisterBo;
import com.tongxin.smartmall.domain.converter.auth.BoUserConverter;
import com.tongxin.smartmall.domain.entity.Role;
import com.tongxin.smartmall.domain.entity.User;
import com.tongxin.smartmall.domain.entity.UserRole;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.mapper.authMapper.*;
import com.tongxin.smartmall.service.EmailSendService;
import com.tongxin.smartmall.service.LoginRegisterService;
import com.tongxin.smartmall.service.impl.TokenWhitelistService;
import com.tongxin.smartmall.service.config.MailConfig;
import com.tongxin.smartmall.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Title: LoginRegisterServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/1/28 17:37
 * @Description: 用户登录注册服务实现类
 */
@Slf4j
@Service
public class LoginRegisterServiceImpl implements LoginRegisterService {

	@Autowired
	private AuthRepository authRepository;

	@Autowired
	private AuthMapper authMapper;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private RoleMapper roleMapper;

	@Autowired
	private PermissionMapper permissionMapper;

	@Autowired
	private UserRoleRepository userRoleRepository;

	@Autowired
	private RedisUtil redisUtil;

	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private EmailSendService emailSendService;

	@Autowired
	private TokenWhitelistService tokenWhitelistService;

	/**
	 * 预注册方法
	 * @param preRegisterBo 预注册业务类
	 */
	@Override
	public void doPreRegister(PreRegisterBo preRegisterBo){
		// 校验信息合法性
		// 用户权限校验
		List<String> roleCodes = preRegisterBo.getRoleCodes();
		if (roleCodes == null || roleCodes.isEmpty()) {
			throw new BusinessException(
					BizErrorCodes.ROLE_IS_EMPTY,
					ServiceExMessages.ROLE_IS_EMPTY
			);
		}
		// 角色码必须全都属于可创建角色
		if (!roleCodes.stream().allMatch(AuthConstant.Role.REGISTERABLE_ROLE_LIST::contains)){
			throw new BusinessException(
					BizErrorCodes.INVALID_ROLE_CODE,
					ServiceExMessages.INVALID_ROLE_CODE
			);
		}

		// 信息处理（验证用户是否已注册，一个邮箱和一个用户名只能使用一次）
		String email = preRegisterBo.getEmail();
		if (authRepository.existsByUsername(preRegisterBo.getUsername())){
			log.debug("用户名已注册：{}", preRegisterBo.getUsername());
			throw new BusinessException(
					BizErrorCodes.USERNAME_EXISTS,
					ServiceExMessages.USERNAME_EXISTS
			);
		}
		if (authRepository.existsByEmail(email)){
			log.debug("邮箱已注册：{}", preRegisterBo.getEmail());
			throw new BusinessException(
					BizErrorCodes.EMAIL_REGISTERED,
					ServiceExMessages.EMAIL_REGISTERED
			);
		}
		if (authRepository.existsByPhone(preRegisterBo.getPhone())){
			log.debug("手机号已注册：{}", preRegisterBo.getPhone());
			throw new BusinessException(
					BizErrorCodes.PHONE_REGISTERED,
					ServiceExMessages.PHONE_REGISTERED
			);
		}

		String[] key = {BizConstant.Register.BIZ_EMAIL, preRegisterBo.getEmail()};
		// 校验是否重复发送验证码
		if (redisUtil.hasKey(RedisUtil.RedisType.AUTH, key)){
			throw new BusinessException(
					BizErrorCodes.RESEND_VERIFICATION_CODE,
					ServiceExMessages.RESEND_VERIFICATION_CODE
			);
		}

		// 验证时前端传入预注册时的邮箱，校验邮箱和验证码是否匹配
		// 如匹配则将预注册信息封装成数据库实体类存入数据库
		String code = emailSendService.generateRandomCode();
		// 发送邮箱验证码
		emailSendService.sendEmailWithSpecifiedCodeAsync(
				email,
				MailConfig.TYPE_REGISTER,
				code
		);
		preRegisterBo.setCode(code);

		// 存入redis，等待校验
		// 将邮箱作为键，用户预注册信息（带验证码）作为值存入auth数据库
		try {
			redisUtil.set(
					RedisUtil.RedisType.AUTH,
					key,
					preRegisterBo,
					BizConstant.Register.PRE_REGI_EXPIRE,
					BizConstant.Register.PRE_REGI_EXPIRE_UNIT
			);
		} catch (Exception ex){
			log.warn("用户注册信息存入异常：{}", ex.getMessage());
			throw new BusinessException(
					BizErrorCodes.REGISTRATION_INFOR_STORED,
					ServiceExMessages.REGISTRATION_INFO_STORED_FAIL
			);
		}
	}

	/**
	 * 注册方法
	 * 验证预注册信息，实现注册
	 * @param registerBo 注册业务类
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)// 事务回滚
	public void  doRegister(RegisterBo registerBo) {
		// 信息处理
		// 验证邮箱与验证码是否匹配
		String email = registerBo.getEmail();
		String code = registerBo.getCode();
		String[] key = {BizConstant.Register.BIZ_EMAIL, registerBo.getEmail()};
		PreRegisterBo preRegisterBo = null;
		try {
			preRegisterBo = (PreRegisterBo) redisUtil.get(
					RedisUtil.RedisType.AUTH, key);
		} catch (Exception e) {
			log.warn("未找到注册信息！邮箱：{}，IP地址：{}",
					registerBo.getEmail(),
					registerBo.getIp());
			throw new BusinessException(
					BizErrorCodes.REGISTER_INFO_NOT_FOUND,
					ServiceExMessages.REGISTER_INFO_NOT_FOUND
			);
		}

		if (!code.equals(preRegisterBo.getCode())){
			log.info("验证码错误！邮箱：{}，IP地址：{}",
					registerBo.getEmail(),
					registerBo.getIp());
			throw new BusinessException(
					BizErrorCodes.INVALID_VERIFICATION_CODE,
					ServiceExMessages.INVALID_VERIFICATION_CODE
			);
		}


		// 验证预注册信息是否已经被注册
		if (authRepository.existsByUsername(preRegisterBo.getUsername())){
			log.debug("用户名已注册：{}", preRegisterBo.getUsername());
			throw new BusinessException(
					BizErrorCodes.USERNAME_EXISTS,
					ServiceExMessages.USERNAME_EXISTS
			);
		}
		if (authRepository.existsByEmail(email)){
			log.debug("邮箱已注册：{}", preRegisterBo.getEmail());
			throw new BusinessException(
					BizErrorCodes.EMAIL_REGISTERED,
					ServiceExMessages.EMAIL_REGISTERED
			);
		}
		if (authRepository.existsByPhone(preRegisterBo.getPhone())){
			log.debug("手机号已注册：{}", preRegisterBo.getPhone());
			throw new BusinessException(
					BizErrorCodes.PHONE_REGISTERED,
					ServiceExMessages.PHONE_REGISTERED
			);
		}
		log.info("用户注册信息：{}", preRegisterBo);

		// 将信息实现规范化后存入数据库
		// 保存用户
		User user = BoUserConverter.INSTANCE.boToUser(preRegisterBo);
		user.setPassword(PasswordEncoderUtil.encode(user.getPassword()));
		User savedUser = authRepository.save(user);
		List<String> roleCodes = preRegisterBo.getRoleCodes();
		// 处理角色分配
		if (roleCodes != null && !roleCodes.isEmpty()){
			List<UserRole> userRoles = new ArrayList<>();
			for (String roleCode : roleCodes) {
				// 从数据库查询待授予角色是否存在
				Role role = roleRepository.findByRoleCode(roleCode)
						.orElseThrow(() -> new BusinessException(
								BizErrorCodes.ROLE_NOT_FOUND + roleCode,
								ServiceExMessages.ROLE_NOT_FOUND));

				// 创建 UserRole 关联
				UserRole userRole = new UserRole();
				userRole.setUser(savedUser);
				userRole.setRole(role);
				userRoles.add(userRole);
			}
			// 批量保存关联
			userRoleRepository.saveAll(userRoles);
		}

		// 注册事务成功后的回调：清理 Redis
		// 只有事务真正提交成功，才删除验证码（避免注册失败但验证码被删）
		TxCallbackUtils.afterCommit(() -> {
			redisUtil.delete(RedisUtil.RedisType.AUTH, key);
			log.info("注册成功，已清理 Redis 验证码: {}", email);
		});
	}

	/**
	 * 登录方法
	 * @param bo 登录业务类
	 * @return token
	 */
	@Override
	public String doLogin(LoginBo bo) {
		String account = bo.getAccount();

		// 查询启用状态的用户（username 或 email 匹配）
		User user = authMapper.selectOne(
				new LambdaQueryWrapper<User>()
						.eq(User::getStatus, BizConstant.accStatus.ENABLE)
						.and(wrapper ->
								wrapper.eq(User::getUsername, account)
										.or()
										.eq(User::getEmail, account)
						)
		);
		// 用户不存在或已被禁用
		if (user == null) {
			throw new BusinessException(
					BizErrorCodes.USER_NOT_EXIST_OR_DISABLED,
					ServiceExMessages.USER_NOT_EXIST_OR_DISABLED
			);
		}

		// 验证密码
		if (!PasswordEncoderUtil.matches(bo.getPassword(), user.getPassword())) {
			throw new BusinessException(
					BizErrorCodes.USER_LOGIN_PASSWORD_INCORRECT,
					ServiceExMessages.USER_LOGIN_PASSWORD_INCORRECT
			);
		}

		// 获取用户角色 codes
		List<Role> roleList = roleMapper.selectRolesByUserId(user.getId());
		List<String> roleCodes = roleList.stream()
				.map(Role::getRoleCode)
				.filter(code -> code != null && !code.trim().isEmpty())
				.collect(Collectors.toList());

		// 获取用户权限 codes
		List<String> permissionCodes = permissionMapper.selectPermissionCodesByUserId(user.getId());

		// 生成 JWT Token
		// 构建 claims 并生成 Token
		Map<String, Object> claims = new HashMap<>();
		claims.put(Field.Bo.ROLE_CODES, roleCodes);

		String token = jwtUtil.generateToken(user.getUsername(), claims);

		// 存入 Redis 白名单
		// 构建会话模型（其中：roles 是 List<String>）
		TokenSessionModel session = TokenSessionModel.builder()
				.userId(user.getId())
				.username(user.getUsername())
				.roles(roleCodes)
				.permissions(permissionCodes)
				.loginTime(System.currentTimeMillis())
				.expireTime(System.currentTimeMillis() +
						BizConstant.Auth.LOGIN_EXPIRE_UNIT
								.toMillis(BizConstant.Auth.LOGIN_EXPIRE)
				)
				.build();

		// 单点登录：踢掉旧会话
		tokenWhitelistService.kickOtherSessions(user.getId(), token);
		// 把当前 token 加入白名单
		tokenWhitelistService.addTokenToWhitelist(token, session);

		return token;
	}

	/**
	 * 退出登录方法（暂不使用，默认使用spring-security中配置的登出状态处理器）
	 * @param bo 退出登录业务类
	 */
	public void doLogout(LogoutBo bo){
		String token = ExtractTokenUtil.extractToken(bo.getRequest());
		if (token == null) {
			log.info("无token请求尝试退出登录，IP{}", bo.getIp());
			return ; // 无 Token 视为已登出
		}
		// 获取token对应的会话信息
		TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
		// 执行登出逻辑
		tokenWhitelistService.removeTokenFromWhitelist(token, session.getUserId());
		log.info("用户退出登录：{}，当前IP：{}", session, bo.getIp());
	}
}
