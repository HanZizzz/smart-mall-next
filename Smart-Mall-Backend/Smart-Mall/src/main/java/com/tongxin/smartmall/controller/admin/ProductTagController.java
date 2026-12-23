package com.tongxin.smartmall.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tongxin.smartmall.domain.entity.ProductTag;
import com.tongxin.smartmall.domain.bo.product.PdTagViewAdminBo;
import com.tongxin.smartmall.domain.bo.product.AssociateTagsBO;
import com.tongxin.smartmall.domain.dto.product.PdTagViewAdminDTO;
import com.tongxin.smartmall.domain.dto.product.AssociateTagsDTO;
import com.tongxin.smartmall.domain.converter.product.DTOPdTagAdminProductBoConverter;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.IProductTagService;
import com.tongxin.smartmall.service.impl.TokenWhitelistService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import com.tongxin.smartmall.utils.IpUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Title: ProductTagController
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.controller.admin
 * @Date: 2026/3/10 22:30
 * @Description: 商品标签关联管理控制器
 */
@Slf4j
@Tag(name = "商品标签关联管理", description = "商品标签关联相关接口")
@RestController
@RequestMapping("/admin/product-tag")
@RequiredArgsConstructor
public class ProductTagController {

    private final IProductTagService productTagService;
    private final TokenWhitelistService tokenWhitelistService;

    @Operation(summary = "给商品关联标签", description = "给指定商品关联多个标签")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "关联成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": null}"))),
            @ApiResponse(responseCode = "400", description = "关联失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"给商品关联标签失败\", \"data\": null}")))
    })
    @PostMapping("/associate")
    public HttpResponseEntity<?> associateTags(HttpServletRequest request,
                                               HttpServletResponse response,
                                               @Valid @RequestBody AssociateTagsDTO dto) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();

            // DTO 转 BO
            AssociateTagsBO bo = new AssociateTagsBO();
            bo.setProductId(dto.getProductId());
            bo.setTagIds(dto.getTagIds());
            bo.setUserId(userId);
            bo.setClientIp(clientIp);

            productTagService.associateTags(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().build();
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("给商品关联标签失败，请求信息：{}，IP：{}，错误信息：{}",
                    dto,
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("给商品关联标签失败：" + e.getMessage());
        }
    }

    @Operation(summary = "移除商品标签关联", description = "移除指定商品的多个标签关联")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "移除成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": null}"))),
            @ApiResponse(responseCode = "400", description = "移除失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"移除商品标签关联失败\", \"data\": null}")))
    })
    @PostMapping("/disassociate")
    public HttpResponseEntity<?> disassociateTags(HttpServletRequest request, HttpServletResponse response, @Valid @RequestBody AssociateTagsDTO dto) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();

            // DTO 转 BO
            AssociateTagsBO bo = new AssociateTagsBO();
            bo.setProductId(dto.getProductId());
            bo.setTagIds(dto.getTagIds());
            bo.setUserId(userId);
            bo.setClientIp(clientIp);

            productTagService.disassociateTags(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().build();
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("移除商品标签关联失败，请求信息：{}，IP：{}，错误信息：{}",
                    dto,
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("移除商品标签关联失败：" + e.getMessage());
        }
    }

    @Operation(summary = "清空商品标签关联", description = "清空指定商品的所有标签关联")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "清空成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": null}"))),
            @ApiResponse(responseCode = "400", description = "清空失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"清空商品标签关联失败\", \"data\": null}")))
    })
    @PostMapping("/clear/{productId}")
    public HttpResponseEntity<?> clearTags(HttpServletRequest request, HttpServletResponse response, @PathVariable Long productId) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();

            productTagService.clearTags(productId);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().build();
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("清空商品标签关联失败，商品ID：{}，IP：{}，错误信息：{}",
                    productId,
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("清空商品标签关联失败：" + e.getMessage());
        }
    }

    @Operation(summary = "分页查询商品标签关联列表", description = "分页查询商品标签关联列表，支持按商品ID筛选")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": {\"records\": [], \"total\": 0, \"size\": 10, \"current\": 1, \"pages\": 0}}"))),
            @ApiResponse(responseCode = "400", description = "查询失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"分页查询商品标签关联列表失败\", \"data\": null}")))
    })
    @GetMapping("/page")
    public HttpResponseEntity<?> pageProductTagList(HttpServletRequest request,
                                                    HttpServletResponse response,
                                                    @Validated @ModelAttribute PdTagViewAdminDTO dto) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();

            // DTO 转 BO
            PdTagViewAdminBo bo = DTOPdTagAdminProductBoConverter.INSTANCE.dtoToBo(dto);
            bo.setIp(clientIp);

            IPage<ProductTag> pageProductTagList = productTagService.pageProductTagList(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(pageProductTagList);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("分页查询商品标签关联列表失败，请求信息：{}，IP：{}，错误信息：{}",
                    dto,
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("分页查询商品标签关联列表失败：" + e.getMessage());
        }
    }
}