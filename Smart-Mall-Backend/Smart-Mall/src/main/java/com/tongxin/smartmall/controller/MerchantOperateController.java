package com.tongxin.smartmall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tongxin.smartmall.common.constants.BizErrorCodes;
import com.tongxin.smartmall.common.constants.ServiceExMessages;
import com.tongxin.smartmall.domain.bo.merchant.MerchantProductCustomerListBo;
import com.tongxin.smartmall.domain.bo.merchant.MerchantDashboardSummaryBo;
import com.tongxin.smartmall.domain.bo.merchant.MerchantOrderDetailBo;
import com.tongxin.smartmall.domain.bo.merchant.MerchantProductDetailBo;
import com.tongxin.smartmall.domain.bo.merchant.RecentSalesBo;
import com.tongxin.smartmall.domain.bo.merchant.SalesByCategoryBo;
import com.tongxin.smartmall.domain.bo.merchant.SalesOverviewBo;
import com.tongxin.smartmall.domain.bo.merchant.TodoCountsBo;
import com.tongxin.smartmall.domain.bo.merchant.TopSellingProductsBo;
import com.tongxin.smartmall.domain.bo.merchant.MerchantProductListBo;
import com.tongxin.smartmall.domain.converter.merchant.DTOMerchantProductCustomerListBoConverter;
import com.tongxin.smartmall.domain.converter.merchant.DTOMerchantDashboardSummaryBoConverter;
import com.tongxin.smartmall.domain.converter.merchant.DTOMerchantOrderDetailBoConverter;
import com.tongxin.smartmall.domain.converter.merchant.DTOMerchantProductDetailBoConverter;
import com.tongxin.smartmall.domain.converter.merchant.DTORecentSalesBoConverter;
import com.tongxin.smartmall.domain.converter.merchant.DTOSalesByCategoryBoConverter;
import com.tongxin.smartmall.domain.converter.merchant.DTOSalesOverviewBoConverter;
import com.tongxin.smartmall.domain.converter.merchant.DTOTodoCountsBoConverter;
import com.tongxin.smartmall.domain.converter.merchant.DTOTopSellingProductsBoConverter;
import com.tongxin.smartmall.domain.converter.merchant.DTOMerchantProductListBoConverter;
import com.tongxin.smartmall.domain.dto.merchant.MerchantDashboardSummaryDTO;
import com.tongxin.smartmall.domain.dto.merchant.MerchantProductCustomerListDTO;
import com.tongxin.smartmall.domain.dto.merchant.MerchantOrderDetailDTO;
import com.tongxin.smartmall.domain.dto.merchant.MerchantProductListDTO;
import com.tongxin.smartmall.domain.dto.merchant.MerchantProductDetailDTO;
import com.tongxin.smartmall.domain.dto.merchant.RecentSalesDTO;
import com.tongxin.smartmall.domain.dto.merchant.SalesByCategoryDTO;
import com.tongxin.smartmall.domain.dto.merchant.SalesOverviewDTO;
import com.tongxin.smartmall.domain.dto.merchant.TodoCountsDTO;
import com.tongxin.smartmall.domain.dto.merchant.TopSellingProductsDTO;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.domain.vo.merchant.MerchantDashboardSummaryVo;
import com.tongxin.smartmall.domain.vo.order.OrderMerchantQueryVo;
import com.tongxin.smartmall.domain.vo.product.ProductDetailViewVo;
import com.tongxin.smartmall.domain.vo.merchant.RecentSaleVo;
import com.tongxin.smartmall.domain.vo.merchant.SalesByCategoryVo;
import com.tongxin.smartmall.domain.vo.merchant.SalesOverviewVo;
import com.tongxin.smartmall.domain.vo.merchant.MerchantProductCustomerVo;
import com.tongxin.smartmall.domain.vo.merchant.TodoCountsVo;
import com.tongxin.smartmall.domain.vo.merchant.TopSellingProductVo;
import com.tongxin.smartmall.domain.vo.product.ProductAdminVo;
import com.tongxin.smartmall.service.MerchantDashboardService;
import com.tongxin.smartmall.service.OrderService;
import com.tongxin.smartmall.service.ProductManagementService;
import com.tongxin.smartmall.service.impl.TokenWhitelistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.codec.CharEncoding;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import com.tongxin.smartmall.utils.IpUtil;

import java.util.List;

/**
 * @Title: MerchantOperateController
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.controller
 * @Date: 2026/2/5 13:38
 * @Description: 商家操作控制器
 */
@Slf4j
@RestController
@RequestMapping("/merchant")
@Tag(name = "商家操作控制器", description = "商家账号信息与权限操作等")
public class MerchantOperateController {

    @Resource
    private TokenWhitelistService tokenWhitelistService;

    @Resource
    private ProductManagementService productManagementService;

    @Resource
    private MerchantDashboardService merchantDashboardService;

    @Resource
    private OrderService orderService;

    // 获取当前商家信息
    // 修改当前商家信息

    // 获取当前商家用户所有有权限商品列表（product_management表记录权限）（分页查询）
    @PreAuthorize("@securityExpressionUtil.isProductOperable()")
    @GetMapping("/products")
    public HttpResponseEntity<?> getMerchantProducts(HttpServletRequest request,
                                                     HttpServletResponse response,
                                                     @Validated @ModelAttribute MerchantProductListDTO merchantProductListDTO
    ) {
        response.setCharacterEncoding(CharEncoding.UTF_8);
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前商家用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            if (tokenSession == null || tokenSession.getUserId() == null) {
                throw new BusinessException(
                        BizErrorCodes.INVALID_TOKEN_OR_HAS_EXPIRED,
                        ServiceExMessages.INVALID_TOKEN_OR_HAS_EXPIRED
                );
            }
            Long userId = tokenSession.getUserId();

            // DTO 转 BO
            MerchantProductListBo bo = DTOMerchantProductListBoConverter.instance.dtoToBo(merchantProductListDTO, clientIp);
            bo.setUserId(userId);

            // 查询当前商家有权限的商品分页列表
            IPage<ProductAdminVo> productPage = productManagementService.pageManageableProductList(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(productPage);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("查询商家权限商品列表失败，请求信息：{}，IP：{}，错误信息：{}",
                    merchantProductListDTO,
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询商家权限商品列表失败：" + e.getMessage());
        }
    }

    @PreAuthorize("@securityExpressionUtil.isProductOperable()")
    @Operation(summary = "商家商品详情", description = "返回当前商家可见的指定商品详细信息")
    @GetMapping("/product/detail")
    public HttpResponseEntity<?> getMerchantProductDetail(HttpServletRequest request,
                                                         HttpServletResponse response,
                                                         @Validated @ModelAttribute MerchantProductDetailDTO dto) {
        response.setCharacterEncoding(CharEncoding.UTF_8);
        String clientIp = IpUtil.getRealIp(request);

        try {
            Long userId = getCurrentMerchantUserId(request);
            MerchantProductDetailBo bo = DTOMerchantProductDetailBoConverter.instance.dtoToBo(dto);
            bo.setUserId(userId);
            ProductDetailViewVo productDetailVo = productManagementService.getMerchantProductDetail(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(productDetailVo);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("查询商家商品详情失败，请求IP：{}，请求参数：{}，错误信息：{}",
                    clientIp,
                    dto,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询商家商品详情失败：" + e.getMessage());
        }
    }

	// 获取当前商家用户有权限的指定订单详情
    @PreAuthorize("@securityExpressionUtil.isProductOperable()")
    @Operation(summary = "商家订单详情", description = "按订单号和商品ID查询商家有权限的指定订单项及订单信息")
    @GetMapping("/order/detail")
    public HttpResponseEntity<?> getMerchantOrderDetail(HttpServletRequest request,
                                                        HttpServletResponse response,
                                                        @Validated @ModelAttribute MerchantOrderDetailDTO dto) {
        response.setCharacterEncoding(CharEncoding.UTF_8);
        String clientIp = IpUtil.getRealIp(request);

        try {
            Long userId = getCurrentMerchantUserId(request);
            MerchantOrderDetailBo bo = DTOMerchantOrderDetailBoConverter.instance.dtoToBo(dto);
            bo.setUserId(userId);
            OrderMerchantQueryVo detailVo = orderService.getMerchantOrderDetail(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(detailVo);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("查询商家订单详情失败，请求IP：{}，请求参数：{}，错误信息：{}",
                    clientIp,
                    dto,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询商家订单详情失败：" + e.getMessage());
        }
    }



    // 客户列表展示（分页查询，需该商品权限）
    @PreAuthorize("@securityExpressionUtil.isProductOperable()")
    @GetMapping("/product/customers")
    public HttpResponseEntity<?> getProductCustomers(HttpServletRequest request,
                                                     HttpServletResponse response,
                                                     @Validated @ModelAttribute MerchantProductCustomerListDTO dto
    ) {
        response.setCharacterEncoding(CharEncoding.UTF_8);
        String clientIp = IpUtil.getRealIp(request);

        try {
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            if (tokenSession == null || tokenSession.getUserId() == null) {
                throw new BusinessException(
                        BizErrorCodes.INVALID_TOKEN_OR_HAS_EXPIRED,
                        ServiceExMessages.INVALID_TOKEN_OR_HAS_EXPIRED
                );
            }
            Long userId = tokenSession.getUserId();

            MerchantProductCustomerListBo bo = DTOMerchantProductCustomerListBoConverter.instance.dtoToBo(dto, clientIp);
            bo.setUserId(userId);

            IPage<MerchantProductCustomerVo> resultPage = productManagementService.pageProductCustomers(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(resultPage);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("查询商品客户列表失败，请求信息：{}，IP：{}，错误信息：{}",
                    dto,
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询商品客户列表失败：" + e.getMessage());
        }
    }


    @PreAuthorize("@securityExpressionUtil.isProductOperable()")
    @Operation(summary = "商家仪表盘概览", description = "按周期返回商家销售额、订单数、客户数和商品数统计")
    @GetMapping("/dashboard/summary")
    public HttpResponseEntity<?> dashboardSummary(HttpServletRequest request,
                                                  HttpServletResponse response,
                                                  @Validated @ModelAttribute MerchantDashboardSummaryDTO dto) {
        response.setCharacterEncoding(CharEncoding.UTF_8);
        String clientIp = IpUtil.getRealIp(request);

        try {
            Long userId = getCurrentMerchantUserId(request);
            MerchantDashboardSummaryBo bo = DTOMerchantDashboardSummaryBoConverter.instance.dtoToBo(dto);
            bo.setUserId(userId);
            MerchantDashboardSummaryVo summaryVo = merchantDashboardService.getDashboardSummary(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(summaryVo);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("查询商家仪表盘概览失败，请求IP：{}，周期：{}，错误信息：{}",
                    clientIp,
                    dto.getPeriod(),
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询商家仪表盘概览失败：" + e.getMessage());
        }
    }


    @PreAuthorize("@securityExpressionUtil.isProductOperable()")
    @Operation(summary = "商家销售总览", description = "按周期和分组维度返回销售额折线与订单数柱状图数据")
    @GetMapping("/dashboard/sales-overview")
    public HttpResponseEntity<?> getSalesOverview(HttpServletRequest request,
                                                  HttpServletResponse response,
                                                  @Validated @ModelAttribute SalesOverviewDTO dto) {
        response.setCharacterEncoding(CharEncoding.UTF_8);
        String clientIp = IpUtil.getRealIp(request);

        try {
            Long userId = getCurrentMerchantUserId(request);
            SalesOverviewBo bo = DTOSalesOverviewBoConverter.instance.dtoToBo(dto);
            bo.setUserId(userId);
            SalesOverviewVo salesOverviewVo = merchantDashboardService.getSalesOverview(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(salesOverviewVo);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("查询商家销售总览失败，请求IP：{}，请求参数：{}，错误信息：{}",
                    clientIp,
                    dto,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询商家销售总览失败：" + e.getMessage());
        }
    }

    @PreAuthorize("@securityExpressionUtil.isProductOperable()")
    @Operation(summary = "商家待办统计", description = "返回待发货、退款中、低库存、今日新增订单统计及待办订单分页")
    @GetMapping("/dashboard/todo-counts")
    public HttpResponseEntity<?> getTodoCounts(HttpServletRequest request,
                                               HttpServletResponse response,
                                               @Validated @ModelAttribute TodoCountsDTO dto) {
        response.setCharacterEncoding(CharEncoding.UTF_8);
        String clientIp = IpUtil.getRealIp(request);

        try {
            Long userId = getCurrentMerchantUserId(request);
            TodoCountsBo bo = DTOTodoCountsBoConverter.instance.dtoToBo(dto);
            bo.setUserId(userId);
            TodoCountsVo todoCountsVo = merchantDashboardService.getTodoCounts(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(todoCountsVo);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("查询商家待办统计失败，请求IP：{}，请求参数：{}，错误信息：{}",
                    clientIp,
                    dto,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询商家待办统计失败：" + e.getMessage());
        }
    }

    @PreAuthorize("@securityExpressionUtil.isProductOperable()")
    @Operation(summary = "商家分类销售占比", description = "按周期返回分类销售额、订单数与占比")
    @GetMapping("/analytics/sales-by-category")
    public HttpResponseEntity<?> getSalesByCategory(HttpServletRequest request,
                                                    HttpServletResponse response,
                                                    @Validated @ModelAttribute SalesByCategoryDTO dto) {
        response.setCharacterEncoding(CharEncoding.UTF_8);
        String clientIp = IpUtil.getRealIp(request);

        try {
            Long userId = getCurrentMerchantUserId(request);
            SalesByCategoryBo bo = DTOSalesByCategoryBoConverter.instance.dtoToBo(dto);
            bo.setUserId(userId);
            List<SalesByCategoryVo> salesByCategoryVoList = merchantDashboardService.getSalesByCategory(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(salesByCategoryVoList);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("查询商家分类销售占比失败，请求IP：{}，请求参数：{}，错误信息：{}",
                    clientIp,
                    dto,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询商家分类销售占比失败：" + e.getMessage());
        }
    }


    @PreAuthorize("@securityExpressionUtil.isProductOperable()")
    @Operation(summary = "商家热销商品排行", description = "按周期返回商家热销商品分页排行")
    @GetMapping("/analytics/top-selling-products")
    public HttpResponseEntity<?> topSellingProducts(HttpServletRequest request,
                                                    HttpServletResponse response,
                                                    @Validated @ModelAttribute TopSellingProductsDTO dto) {
        response.setCharacterEncoding(CharEncoding.UTF_8);
        String clientIp = IpUtil.getRealIp(request);

        try {
            Long userId = getCurrentMerchantUserId(request);
            TopSellingProductsBo bo = DTOTopSellingProductsBoConverter.instance.dtoToBo(dto);
            bo.setUserId(userId);
            IPage<TopSellingProductVo> page = merchantDashboardService.getTopSellingProducts(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(page);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("查询商家热销商品排行失败，请求IP：{}，请求参数：{}，错误信息：{}",
                    clientIp,
                    dto,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询商家热销商品排行失败：" + e.getMessage());
        }
    }


    @PreAuthorize("@securityExpressionUtil.isProductOperable()")
    @Operation(summary = "商家最近成交流水", description = "按周期返回最近成交订单分页列表")
    @GetMapping("/analytics/recent-sales")
    public HttpResponseEntity<?> getRecentSales(HttpServletRequest request,
                                                HttpServletResponse response,
                                                @Validated @ModelAttribute RecentSalesDTO dto) {
        response.setCharacterEncoding(CharEncoding.UTF_8);
        String clientIp = IpUtil.getRealIp(request);

        try {
            Long userId = getCurrentMerchantUserId(request);
            RecentSalesBo bo = DTORecentSalesBoConverter.instance.dtoToBo(dto);
            bo.setUserId(userId);
            IPage<RecentSaleVo> page = merchantDashboardService.getRecentSales(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(page);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("查询商家最近成交流水失败，请求IP：{}，请求参数：{}，错误信息：{}",
                    clientIp,
                    dto,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询商家最近成交流水失败：" + e.getMessage());
        }
    }


    // 添加商品客服账号（需该商品权限）

    private Long getCurrentMerchantUserId(HttpServletRequest request) {
        String token = ExtractTokenUtil.extractToken(request);
        TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
        if (tokenSession == null || tokenSession.getUserId() == null) {
            throw new BusinessException(
                    BizErrorCodes.INVALID_TOKEN_OR_HAS_EXPIRED,
                    ServiceExMessages.INVALID_TOKEN_OR_HAS_EXPIRED
            );
        }
        return tokenSession.getUserId();
    }


}
