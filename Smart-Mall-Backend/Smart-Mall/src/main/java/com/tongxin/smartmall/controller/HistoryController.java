package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.domain.bo.history.BrowsingHistoryQueryBo;
import com.tongxin.smartmall.domain.converter.history.DTOBrowsingHistoryQueryBoConverter;
import com.tongxin.smartmall.domain.dto.history.BrowsingHistoryQueryDTO;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.domain.vo.history.BrowsingHistoryPageVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.UserBehaviorService;
import com.tongxin.smartmall.service.impl.TokenWhitelistService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import com.tongxin.smartmall.utils.IpUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.web.bind.annotation.*;

/**
 * @Title: HistoryController
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.controller
 * @Date: 2026/4/20
 * @Description: 用户历史记录控制器
 */
@Slf4j
@RestController
@RequestMapping("/history")
@RequiredArgsConstructor
@Tag(name = "历史记录控制器", description = "处理用户浏览历史相关接口")
public class HistoryController {

    private final UserBehaviorService userBehaviorService;
    private final TokenWhitelistService tokenWhitelistService;

    @Operation(
            summary = "获取浏览历史分页接口",
            description = "用户分页获取自己的浏览历史，返回列表和总数",
            parameters = {
                    @Parameter(
                            name = "Authorization",
                            in = ParameterIn.HEADER,
                            required = true,
                            description = "登录时获取的JWT Token（格式：Bearer {token}）",
                            example = "Bearer eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwiaWF0IjoxNzcwMjA5MDQwLCJleHAiOjE3NzA4MTM4NDB9"
                    )
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "查询成功",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = BrowsingHistoryPageVo.class),
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                      "list": [
                                                        {
                                                          "productId": 1001,
                                                          "productName": "Wireless Headphones",
                                                          "productImage": "https://example.com/p-1001.jpg",
                                                          "lastBrowseTime": "2026-04-20T09:32:10"
                                                        }
                                                      ],
                                                      "total": 23
                                                    }
                                                    """
                                    )
                            )
                    )
            }
    )
    @GetMapping("/browsing")
    public HttpResponseEntity<?> getBrowsingHistory(HttpServletRequest request,
                                                    HttpServletResponse response,
                                                    @Valid BrowsingHistoryQueryDTO dto) {
        response.setCharacterEncoding(CharEncoding.UTF_8);
        String clientIp = IpUtil.getRealIp(request);

        try {
            TokenSessionModel session = getSessionFromRequest(request);
            BrowsingHistoryQueryBo bo = DTOBrowsingHistoryQueryBoConverter.instance.dtoToBo(dto);
            bo.setUserId(session.getUserId());

            BrowsingHistoryPageVo vo = userBehaviorService.getBrowsingHistory(bo);
            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(vo);
        } catch (BusinessException e) {
            log.warn("查询浏览历史失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("查询浏览历史失败，IP：{}，请求参数：{}，错误信息：{}", clientIp, dto, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询浏览历史失败：" + e.getMessage());
        }
    }

    @Operation(
            summary = "删除单条浏览历史接口",
            description = "用户删除指定商品的一条浏览历史"
    )
    @DeleteMapping("/browsing/{productId:\\d+}")
    public HttpResponseEntity<?> deleteBrowsingHistory(HttpServletRequest request,
                                                       HttpServletResponse response,
                                                       @PathVariable Long productId) {
        response.setCharacterEncoding(CharEncoding.UTF_8);
        String clientIp = IpUtil.getRealIp(request);

        try {
            TokenSessionModel session = getSessionFromRequest(request);
            userBehaviorService.deleteBrowsingHistory(session.getUserId(), productId);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body("删除成功");
        } catch (BusinessException e) {
            log.warn("删除浏览历史失败，IP：{}，商品ID：{}，错误信息：{}", clientIp, productId, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("删除浏览历史失败，IP：{}，商品ID：{}，错误信息：{}", clientIp, productId, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("删除浏览历史失败：" + e.getMessage());
        }
    }

    @Operation(
            summary = "清空浏览历史接口",
            description = "用户清空自己的浏览历史"
    )
    @DeleteMapping("/browsing/clear")
    public HttpResponseEntity<?> clearBrowsingHistory(HttpServletRequest request,
                                                      HttpServletResponse response) {
        response.setCharacterEncoding(CharEncoding.UTF_8);
        String clientIp = IpUtil.getRealIp(request);

        try {
            TokenSessionModel session = getSessionFromRequest(request);
            userBehaviorService.clearBrowsingHistory(session.getUserId());

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body("清空成功");
        } catch (BusinessException e) {
            log.warn("清空浏览历史失败，IP：{}，错误信息：{}", clientIp, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("清空浏览历史失败，IP：{}，错误信息：{}", clientIp, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("清空浏览历史失败：" + e.getMessage());
        }
    }

    private TokenSessionModel getSessionFromRequest(HttpServletRequest request) {
        String token = ExtractTokenUtil.extractToken(request);
        if (token == null) {
            throw new BusinessException("未获取到登录凭证");
        }

        TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
        if (session == null || session.getUserId() == null) {
            throw new BusinessException("登录凭证无效或已过期");
        }
        return session;
    }
}
