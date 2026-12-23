package com.tongxin.smartmall.service;

import com.tongxin.smartmall.domain.vo.dictionary.DictUnAuthVo;

import java.util.List;

/**
 * @Title: SystemConfigService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/2/7 13:57
 * @Description: 系统配置服务
 */
public interface SystemConfigService {

	/**
	 * 获取字典配置（未认证）
	 * @return 配置list
	 */
	List<DictUnAuthVo> getUnauthorisedAccess();
}
