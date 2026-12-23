package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.domain.bo.product.ProductViewDetailBo;
import com.tongxin.smartmall.domain.converter.product.DTOProductViewDetailBoConverter;
import com.tongxin.smartmall.domain.dto.product.PdViewDetailDTO;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.domain.vo.product.ProductDetailViewVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.impl.TokenWhitelistService;
import com.tongxin.smartmall.service.ProductUserService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import com.tongxin.smartmall.utils.IpUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @Title: ProductDetailController
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.controller
 * @Date: 2026/3/12
 * @Description: 商品详情控制器
 */
@Slf4j
@RestController
@RequestMapping("/product-det")
public class ProductDetailController {

    @Autowired
    private ProductUserService productUserService;

    @Autowired
    private DTOProductViewDetailBoConverter converter;

    @Autowired
    private TokenWhitelistService tokenWhitelistService;

    /**
     * 查看商品详情（用户端）
     * @param request HTTP请求
     * @param response HTTP响应
     * @param dto 商品详情查询DTO
     * @return 商品详情VO
     */
     @Operation(
             summary = "查看商品详情",
             description = "用户查看指定商品的详细信息，系统会自动记录用户浏览行为并增加行为分",
             parameters = {
                     @Parameter(
                             name = "Authorization",
                             in = ParameterIn.HEADER,
                             required = false,
                             description = "登录时获取的JWT Token（格式：Bearer {token}）",
                             example = "Bearer eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwiaWF0IjoxNzcwMjA5MDQwLCJleHAiOjE3NzA4MTM4NDB9"
                     )
             },
             responses = {
                     @ApiResponse(
                             responseCode = "200",
                             description = "商品详情查询成功",
                             content = @Content(
                                     mediaType = "application/json",
                                     schema = @Schema(implementation = ProductDetailViewVo.class)
                             )
                     ),
                     @ApiResponse(
                             responseCode = "400",
                             description = "商品ID无效或商品不存在"
                     )
             }
     )
    @GetMapping("/detail")
    public HttpResponseEntity<?> getProductDetail(
            HttpServletRequest request,
            HttpServletResponse response,
            @Valid @ModelAttribute PdViewDetailDTO dto) {
        response.setCharacterEncoding(CharEncoding.UTF_8);
        String clientIp = IpUtil.getRealIp(request);
        
        try {
            // 从Token中获取用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = null;
            Long userId = null;
            if (token != null) {
                tokenSession = tokenWhitelistService.getSessionByToken(token);
                if (tokenSession != null) {
                    userId = tokenSession.getUserId();
                }
            }
            
            // 使用转换器将DTO转换为BO
            ProductViewDetailBo bo = converter.dtoToBo(dto);
            bo.setIp(clientIp);
            bo.setUserId(userId);
            
            // 调用服务层获取商品详情
            ProductDetailViewVo vo = productUserService.getProductById(bo);
            
            response.setStatus(HttpResponseStatus.OK.value());
            log.info("商品详情查询成功，商品ID：{}，IP：{}，用户ID：{}", dto.getProductId(), clientIp, userId);
            return HttpResponseEntity.ok(vo);
        } catch (BusinessException e) {
            log.error("商品详情查询失败，商品ID：{}，IP：{}，错误信息：{}", dto.getProductId(), clientIp, e.getMessage());
            throw e; // 再次抛出，由全局异常处理器处理
        } catch (Exception e) {
            log.error("商品详情查询失败，商品ID：{}，IP：{}，错误信息：{}",
                    dto.getProductId(),
                    clientIp,
                    e.getMessage(),
                    e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().build();
        }
    }
}








