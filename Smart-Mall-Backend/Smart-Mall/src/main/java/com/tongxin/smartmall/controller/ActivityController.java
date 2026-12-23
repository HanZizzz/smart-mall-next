package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.domain.converter.activity.DTOActivityCreateBoConverter;
import com.tongxin.smartmall.domain.dto.activity.ActivityCreateDTO;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.activity.ActivityService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@Validated
@RequestMapping("/activity")
@RequiredArgsConstructor
public class ActivityController {

	private final ActivityService activityService;

	@GetMapping("/list")
	public HttpResponseEntity<?> listActive(@RequestParam(required = false) Byte activityType) {
		return HttpResponseEntity.ok().body(activityService.listActive(activityType));
	}

	@GetMapping("/product")
	public HttpResponseEntity<?> listByProduct(@RequestParam @NotNull Long productId) {
		return HttpResponseEntity.ok().body(activityService.listActiveForProduct(productId));
	}

	@PostMapping("/admin")
	@PreAuthorize("@securityExpressionUtil.hasAnyAdminRole()")
	public HttpResponseEntity<?> create(HttpServletResponse response,
	                                    @Valid @RequestBody ActivityCreateDTO dto) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		try {
			var bo = DTOActivityCreateBoConverter.instance.dtoToBo(dto);
			return HttpResponseEntity.ok().body(activityService.create(bo));
		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
			log.error("创建活动失败", e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("创建活动失败：" + e.getMessage());
		}
	}

	@GetMapping("/admin/list")
	@PreAuthorize("@securityExpressionUtil.hasAnyAdminRole()")
	public HttpResponseEntity<?> listAdmin() {
		return HttpResponseEntity.ok().body(activityService.listForAdmin());
	}
}
