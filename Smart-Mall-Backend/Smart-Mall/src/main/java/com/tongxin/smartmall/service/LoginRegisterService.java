package com.tongxin.smartmall.service;

import com.tongxin.smartmall.domain.bo.auth.LoginBo;
import com.tongxin.smartmall.domain.bo.auth.LogoutBo;
import com.tongxin.smartmall.domain.bo.auth.PreRegisterBo;
import com.tongxin.smartmall.domain.bo.auth.RegisterBo;

/**
 * @Title: LoginRegisterService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/1/28 16:45
 * @Description: 用户登录注册服务
 */
public interface LoginRegisterService {

	/**
	 * 预注册方法
	 * @param preRegisterBo 预注册业务类
	 */
	public void doPreRegister(PreRegisterBo preRegisterBo);

	/**
	 * 注册方法
	 * @param registerBo 注册业务类
	 */
	public void doRegister(RegisterBo registerBo);

	/**
	 * 登录方法
	 * @param bo 登录业务类
	 * @return token
	 */
	public String doLogin(LoginBo bo);

	/**
	 * 退出登录方法
	 * @param bo 退出登录业务类
	 */
	void doLogout(LogoutBo bo);
}
