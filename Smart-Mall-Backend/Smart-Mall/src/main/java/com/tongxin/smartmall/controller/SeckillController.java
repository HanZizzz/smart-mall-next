package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.domain.vo.activity.ActivityVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.TokenWhitelistService;
import com.tongxin.smartmall.service.seckill.SeckillService;
import com.tongxin.smartmall.service.seckill.SeckillStockService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import com.tongxin.smartmall.utils.IpUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/seckill")
@RequiredArgsConstructor
@Tag(name = "秒杀", description = "独立秒杀频道与下单")
public class SeckillController {

	private final SeckillService seckillService;
	private final SeckillStockService seckillStockService;
	private final TokenWhitelistService tokenWhitelistService;

	@GetMapping("/list")
	public HttpResponseEntity<?> list(HttpServletResponse response) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		List<ActivityVo> list = seckillService.listActiveFlashSales();
		response.setStatus(HttpResponseStatus.OK.value());
		return HttpResponseEntity.ok().body(list);
	}

	@GetMapping("/{activityCode}/stock")
	public HttpResponseEntity<?> stock(HttpServletResponse response, @PathVariable String activityCode) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		List<ActivityVo> acts = seckillService.listActiveFlashSales();
		ActivityVo act = acts.stream()
				.filter(a -> activityCode.equalsIgnoreCase(a.getActivityCode()))
				.findFirst().orElse(null);
		Map<String, Object> body = new HashMap<>();
		if (act != null) {
			int remain = seckillStockService.getRemain(act.getId());
			if (remain < 0 && act.getStockLimit() != null && act.getSoldCount() != null) {
				remain = Math.max(act.getStockLimit() - act.getSoldCount(), 0);
			}
			body.put("activityId", act.getId());
			body.put("remain", remain);
			body.put("stockLimit", act.getStockLimit());
			body.put("soldCount", act.getSoldCount());
		}
		response.setStatus(HttpResponseStatus.OK.value());
		return HttpResponseEntity.ok().body(body);
	}

	@PostMapping("/{activityCode}/order")
	public HttpResponseEntity<?> placeOrder(HttpServletRequest request,
	                                        HttpServletResponse response,
	                                        @PathVariable String activityCode,
	                                        @RequestParam Long addressId,
	                                        @RequestParam(defaultValue = "1") int quantity) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);
		try {
			String token = ExtractTokenUtil.extractToken(request);
			TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
			OrderInfo order = seckillService.placeOrder(activityCode, session.getUserId(), addressId, quantity);
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(order);
		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
			log.error("秒杀下单失败 activityCode={} ip={}: {}", activityCode, clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("秒杀下单失败");
		}
	}
}
