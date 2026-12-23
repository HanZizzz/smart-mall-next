package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.domain.entity.ProductQa;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.service.TokenWhitelistService;
import com.tongxin.smartmall.service.ugc.UgcService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.CharEncoding;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ugc")
@RequiredArgsConstructor
@Tag(name = "UGC", description = "商品问答")
public class UgcController {

	private final UgcService ugcService;
	private final TokenWhitelistService tokenWhitelistService;

	@GetMapping("/qa")
	public HttpResponseEntity<?> listQa(HttpServletResponse response,
	                                    @RequestParam Long productId,
	                                    @RequestParam(defaultValue = "1") int pageNum,
	                                    @RequestParam(defaultValue = "10") int pageSize) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		Page<ProductQa> page = ugcService.listQa(productId, pageNum, pageSize);
		response.setStatus(HttpResponseStatus.OK.value());
		return HttpResponseEntity.ok().body(page);
	}

	@PostMapping("/qa")
	public HttpResponseEntity<?> ask(HttpServletRequest request,
	                                 HttpServletResponse response,
	                                 @RequestParam Long productId,
	                                 @RequestParam String question) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		Long userId = userId(request);
		ProductQa qa = ugcService.askQuestion(userId, productId, question);
		response.setStatus(HttpResponseStatus.OK.value());
		return HttpResponseEntity.ok().body(qa);
	}

	private Long userId(HttpServletRequest request) {
		String token = ExtractTokenUtil.extractToken(request);
		TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
		return session.getUserId();
	}
}
