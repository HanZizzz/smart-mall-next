package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.domain.vo.logistics.LogisticsTrackingVo;
import com.tongxin.smartmall.domain.vo.rma.RefundTimelineVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.mapper.orderMapper.OrderInfoRepository;
import com.tongxin.smartmall.service.TokenWhitelistService;
import com.tongxin.smartmall.service.logistics.LogisticsQueryService;
import com.tongxin.smartmall.service.rma.RmaService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import com.tongxin.smartmall.utils.IpUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "RMA/物流", description = "退款与物流轨迹")
public class RmaLogisticsController {

	private final RmaService rmaService;
	private final LogisticsQueryService logisticsQueryService;
	private final OrderInfoRepository orderInfoRepository;
	private final TokenWhitelistService tokenWhitelistService;

	@PostMapping("/order/refund/apply")
	public HttpResponseEntity<?> applyRefund(HttpServletRequest request,
	                                         HttpServletResponse response,
	                                         @RequestParam String orderNo,
	                                         @RequestParam BigDecimal refundAmount,
	                                         @RequestParam String reason) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		try {
			Long userId = currentUserId(request);
			OrderInfo order = rmaService.applyRefund(orderNo, userId, refundAmount, reason);
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(order);
		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("申请退款失败");
		}
	}

	@GetMapping("/order/refund/timeline")
	public HttpResponseEntity<?> refundTimeline(HttpServletResponse response, @RequestParam String orderNo) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		List<RefundTimelineVo> timeline = rmaService.getTimeline(orderNo);
		response.setStatus(HttpResponseStatus.OK.value());
		return HttpResponseEntity.ok().body(timeline);
	}

	@GetMapping("/order/{orderNo}/tracking")
	public HttpResponseEntity<?> tracking(HttpServletRequest request,
	                                      HttpServletResponse response,
	                                      @PathVariable String orderNo) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		Long userId = currentUserId(request);
		OrderInfo order = orderInfoRepository.findByOrderNo(orderNo)
				.orElseThrow(() -> new BusinessException("ORDER.NOT_FOUND", "订单不存在"));
		if (!order.getUserId().equals(userId)) {
			throw new BusinessException("ORDER.PERMISSION", "无权查看该订单物流");
		}
		LogisticsTrackingVo vo = logisticsQueryService.getTracking(orderNo);
		response.setStatus(HttpResponseStatus.OK.value());
		return HttpResponseEntity.ok().body(vo);
	}

	private Long currentUserId(HttpServletRequest request) {
		String token = ExtractTokenUtil.extractToken(request);
		TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
		return session.getUserId();
	}
}
