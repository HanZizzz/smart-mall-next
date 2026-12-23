package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.vo.dictionary.DictUnAuthVo;
import com.tongxin.smartmall.service.SystemConfigService;
import com.tongxin.smartmall.utils.IpUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Title: ConfigController
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.controller
 * @Date: 2026/2/7 13:42
 * @Description: 系统配置控制器
 */
@Slf4j
@RestController
@RequestMapping("/config")
@Tag(name = "系统配置控制器", description = "获取系统资源配置请求路径等操作")
public class ConfigController {

	@Autowired
	private SystemConfigService systemConfigService;

	// 无认证获取图片资源请求路径参数（待精细化重构）
	@GetMapping("/resource")
	public HttpResponseEntity<?> getResourceAllocation(HttpServletRequest request,
													   HttpServletResponse response){

		List<DictUnAuthVo> dictUnAuthVoList = systemConfigService.getUnauthorisedAccess();
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);
		response.setStatus(HttpResponseStatus.OK.value());
		return HttpResponseEntity.ok().body(dictUnAuthVoList);
	}
}
