package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.domain.bo.search.ProductSearchBo;
import com.tongxin.smartmall.domain.dto.search.ProductSearchDTO;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.vo.search.ProductSearchResultVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.search.ProductSearchService;
import com.tongxin.smartmall.utils.IpUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
@Tag(name = "商品搜索 SRCH", description = "统一搜索、联想、同义词")
public class ProductSearchController {

	private final ProductSearchService productSearchService;

	@GetMapping("/search")
	public HttpResponseEntity<?> search(HttpServletRequest request,
	                                    HttpServletResponse response,
	                                    @Validated ProductSearchDTO dto) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		try {
			ProductSearchBo bo = new ProductSearchBo();
			bo.setPageNum(dto.getPageNum());
			bo.setPageSize(dto.getPageSize());
			bo.setKeyword(dto.getQ());
			bo.setCategoryId(dto.getCategoryId());
			bo.setBrand(dto.getBrand());
			bo.setMinPrice(dto.getMinPrice());
			bo.setMaxPrice(dto.getMaxPrice());
			bo.setSort(dto.getSort());
			bo.setClientIp(IpUtil.getRealIp(request));
			Object userIdAttr = request.getAttribute("userId");
			if (userIdAttr instanceof Long uid) {
				bo.setUserId(uid);
			}
			ProductSearchResultVo result = productSearchService.search(bo);
			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(result);
		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
			log.error("商品搜索失败: {}", e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("搜索失败");
		}
	}

	@GetMapping("/search/suggest")
	public HttpResponseEntity<?> suggest(HttpServletResponse response,
	                                     @RequestParam(defaultValue = "") String q,
	                                     @RequestParam(defaultValue = "8") int limit) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		List<String> items = productSearchService.suggest(q, Math.min(limit, 20));
		response.setStatus(HttpResponseStatus.OK.value());
		return HttpResponseEntity.ok().body(items);
	}
}
