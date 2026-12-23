package com.tongxin.smartmall.controller;

import com.alibaba.excel.EasyExcel;
import com.tongxin.smartmall.common.constants.OrderStatusConstant;
import com.tongxin.smartmall.domain.bo.order.*;
import com.tongxin.smartmall.domain.converter.order.*;
import com.tongxin.smartmall.domain.dto.order.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.domain.entity.OrderItem;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.vo.order.AdminOrderListVo;
import com.tongxin.smartmall.domain.vo.order.AdminOrderExportExcelVo;
import com.tongxin.smartmall.domain.vo.order.MerchantOrderListVo;
import com.tongxin.smartmall.domain.vo.order.OrderItemVo;
import com.tongxin.smartmall.domain.vo.order.OrderMerchantQueryVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.OrderService;
import com.tongxin.smartmall.service.impl.TokenWhitelistService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import com.tongxin.smartmall.utils.IpUtil;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.util.List;

/**
 * @Title: OrderController
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.controller
 * @Date: 2026/3/5 17:07
 * @Description: 订单控制器
 */
@Slf4j
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
@Tag(name = "订单控制器", description = "处理订单操作等")
public class OrderController {

    private final OrderService orderService;
    private final TokenWhitelistService tokenWhitelistService;

    /**
     * 创建订单
     */
    @PostMapping("/create")
    @Operation(summary = "创建订单", description = "用户从商品直接创建订单")
    @ApiResponse(responseCode = "200", description = "创建成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": {\"id\": 1, \"orderNo\": \"202401010001\", \"userId\": 1, \"totalAmount\": 100.0, \"status\": 0, \"createTime\": \"2024-01-01T00:00:00\"}}")))
    @ApiResponse(responseCode = "400", description = "创建失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"创建订单失败\", \"data\": null}")))
    public HttpResponseEntity<?> createOrder(HttpServletRequest request, 
                                          HttpServletResponse response, 
                                          @Valid @RequestBody OrderCreateFromProductDTO dto) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();
            
            // DTO 转 BO
            OrderCreateFromProductBo bo = DTOOrderCreateFromProductBoConverter.instance.dtoToBo(dto, clientIp);
            bo.setCurrentUserId(userId);

            // 创建订单
            OrderInfo order = orderService.createOrder(userId, bo.getAddressId(), bo.getOrderItems(), bo.getRemark());

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(order);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("创建订单失败，请求信息：{}，IP：{}，错误信息：{}", 
                    dto, 
                    clientIp, 
                    e.getMessage(), 
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("创建订单失败：" + e.getMessage());
        }
    }

    /**
     * 从购物车创建订单（暂定）
     */
    @PostMapping("/create-from-cart")
    @Operation(summary = "从购物车创建订单", description = "用户从购物车选择商品创建订单")
    @ApiResponse(responseCode = "200", description = "创建成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": {\"id\": 1, \"orderNo\": \"202401010001\", \"userId\": 1, \"totalAmount\": 100.0, \"status\": 0, \"createTime\": \"2024-01-01T00:00:00\"}}")))
    @ApiResponse(responseCode = "400", description = "创建失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"从购物车创建订单失败\", \"data\": null}")))
    public HttpResponseEntity<?> createOrderFromCart(HttpServletRequest request,
                                                  HttpServletResponse response,
                                                  @Valid @RequestBody OrderCreateFromCartDTO dto) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();
            
            // DTO 转 BO
            OrderCreateFromCartBo bo = DTOOrderCreateFromCartBoConverter.instance.dtoToBo(dto, clientIp);
            bo.setCurrentUserId(userId);

            // 从购物车创建订单
            OrderInfo order = orderService.createOrderFromCart(userId, bo.getAddressId(),
                    bo.getCartIds(), bo.getRemark(), bo.getUserCouponId(),
                    bo.getActivityId(), bo.getGroupNo());

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(order);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("从购物车创建订单失败，请求信息：{}，IP：{}，错误信息：{}",
                    dto,
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("从购物车创建订单失败：" + e.getMessage());
        }
    }

    /**
     * 支付订单
     */
    @PostMapping("/pay")
    @Operation(summary = "支付订单", description = "用户支付订单")
    @ApiResponse(responseCode = "200", description = "支付成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": {\"id\": 1, \"orderNo\": \"202401010001\", \"userId\": 1, \"totalAmount\": 100.0, \"status\": 1, \"createTime\": \"2024-01-01T00:00:00\"}}")))
    @ApiResponse(responseCode = "400", description = "支付失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"支付订单失败\", \"data\": null}")))
    public HttpResponseEntity<?> payOrder(HttpServletRequest request,
                                      HttpServletResponse response,
                                      @Parameter(description = "订单号", in = ParameterIn.QUERY, required = true)
                                              @RequestParam String orderNo,
                                      @Parameter(description = "支付订单请求", required = true)
                                              @Valid @RequestBody OrderPayDTO orderPayDTO) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();

            // DTO 转换为 BO
            OrderPayBo orderPayBo = DTOOrderPayBoConverter.instance.dtoToBo(orderPayDTO, clientIp);
            orderPayBo.setOperatorId(userId);
            orderPayBo.setOrderNo(orderNo);

            // 支付订单
            OrderInfo order = orderService.payOrder(orderPayBo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(order);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("支付订单失败，订单号：{}，IP：{}，错误信息：{}", orderNo, clientIp, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("支付订单失败：" + e.getMessage());
        }
    }

    /**
     * 发货订单（商家）
     */
    @PostMapping("/ship")
    @Operation(summary = "发货订单", description = "商家发货订单")
    @ApiResponse(responseCode = "200", description = "发货成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": {\"id\": 1, \"orderNo\": \"202401010001\", \"userId\": 1, \"totalAmount\": 100.0, \"status\": 2, \"createTime\": \"2024-01-01T00:00:00\"}}")))
    @ApiResponse(responseCode = "400", description = "发货失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"发货订单失败\", \"data\": null}")))
    public HttpResponseEntity<?> shipOrder(HttpServletRequest request,
                                      HttpServletResponse response,
                                      @Parameter(description = "订单号", in = ParameterIn.QUERY, required = true) @RequestParam String orderNo,
                                      @Parameter(description = "快递单号", in = ParameterIn.QUERY, required = true) @RequestParam String trackingNo) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前商家ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long merchantId = tokenSession.getUserId();

            // 发货订单
            OrderInfo order = orderService.shipOrder(orderNo, trackingNo, merchantId);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(order);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("发货订单失败，订单号：{}，IP：{}，错误信息：{}", orderNo, clientIp, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("发货订单失败：" + e.getMessage());
        }
    }

    /**
     * 确认收货（用户）
     */
    @PostMapping("/confirm-receipt/{orderNo}")
    @Operation(summary = "确认收货", description = "用户确认收货")
    @ApiResponse(responseCode = "200", description = "确认收货成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": {\"id\": 1, \"orderNo\": \"202401010001\", \"userId\": 1, \"totalAmount\": 100.0, \"status\": 3, \"createTime\": \"2024-01-01T00:00:00\"}}")))
    @ApiResponse(responseCode = "400", description = "确认收货失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"确认收货失败\", \"data\": null}")))
    public HttpResponseEntity<?> confirmReceipt(HttpServletRequest request,
                                           HttpServletResponse response,
                                           @Parameter(description = "订单号", in = ParameterIn.PATH, required = true) @PathVariable String orderNo) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();

            // 确认收货
            OrderInfo order = orderService.confirmReceipt(orderNo, userId);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(order);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("确认收货失败，订单号：{}，IP：{}，错误信息：{}", orderNo, clientIp, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("确认收货失败：" + e.getMessage());
        }
    }

    /**
     * 取消订单
     */
    @PostMapping("/cancel/{orderNo}")
    @Operation(summary = "取消订单", description = "用户取消订单")
    @ApiResponse(responseCode = "200", description = "取消成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": {\"id\": 1, \"orderNo\": \"202401010001\", \"userId\": 1, \"totalAmount\": 100.0, \"status\": 4, \"createTime\": \"2024-01-01T00:00:00\"}}")))
    @ApiResponse(responseCode = "400", description = "取消失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"取消订单失败\", \"data\": null}")))
    public HttpResponseEntity<?> cancelOrder(HttpServletRequest request,
                                         HttpServletResponse response,
                                         @Parameter(description = "订单号", in = ParameterIn.PATH, required = true) @PathVariable String orderNo,
                                         @Parameter(description = "取消原因", in = ParameterIn.QUERY, required = true) @RequestParam String reason) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();

            // 取消订单
            OrderInfo order = orderService.cancelOrder(orderNo, userId, reason);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(order);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("取消订单失败，订单号：{}，IP：{}，错误信息：{}", orderNo, clientIp, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("取消订单失败：" + e.getMessage());
        }
    }

    /**
     * 申请退款
     */
    @PostMapping("/apply-refund/{orderNo}")
    @Operation(summary = "申请退款", description = "用户申请退款")
    @ApiResponse(responseCode = "200", description = "申请成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": {\"id\": 1, \"orderNo\": \"202401010001\", \"userId\": 1, \"totalAmount\": 100.0, \"status\": 5, \"createTime\": \"2024-01-01T00:00:00\"}}")))
    @ApiResponse(responseCode = "400", description = "申请失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"申请退款失败\", \"data\": null}")))
    public HttpResponseEntity<?> applyRefund(HttpServletRequest request,
                                       HttpServletResponse response,
                                       @Parameter(description = "订单号", in = ParameterIn.PATH, required = true) @PathVariable String orderNo,
                                       @Parameter(description = "退款金额", in = ParameterIn.QUERY, required = true) @RequestParam BigDecimal refundAmount,
                                       @Parameter(description = "退款原因", in = ParameterIn.QUERY, required = true) @RequestParam String reason) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();

            // 申请退款
            OrderInfo order = orderService.applyRefund(orderNo, userId, refundAmount, reason);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(order);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("申请退款失败，订单号：{}，IP：{}，错误信息：{}", orderNo, clientIp, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("申请退款失败：" + e.getMessage());
        }
    }

    /**
     * 处理退款（商家）
     */
    @PostMapping("/process-refund/{orderNo}")
    @Operation(summary = "处理退款", description = "商家处理退款申请")
    @ApiResponse(responseCode = "200", description = "处理成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": {\"id\": 1, \"orderNo\": \"202401010001\", \"userId\": 1, \"totalAmount\": 100.0, \"status\": 6, \"createTime\": \"2024-01-01T00:00:00\"}}")))
    @ApiResponse(responseCode = "400", description = "处理失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"处理退款失败\", \"data\": null}")))
    public HttpResponseEntity<?> processRefund(HttpServletRequest request,
                                          HttpServletResponse response,
                                          @Parameter(description = "订单号", in = ParameterIn.PATH, required = true) @PathVariable String orderNo,
                                          @Parameter(description = "是否同意退款", in = ParameterIn.QUERY, required = true) @RequestParam boolean approved) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前商家ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long merchantId = tokenSession.getUserId();

            // 处理退款
            OrderInfo order = orderService.processRefund(orderNo, merchantId, approved);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(order);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("处理退款失败，订单号：{}，IP：{}，错误信息：{}", orderNo, clientIp, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("处理退款失败：" + e.getMessage());
        }
    }
    
    /**
     * 查询用户订单列表
     */
    @GetMapping("/list")
    @Operation(summary = "查询用户订单列表", description = "用户查询自己的订单列表，支持分页和状态筛选")
    @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": {\"records\": [{\"id\": 1, \"orderNo\": \"202401010001\", \"userId\": 1, \"totalAmount\": 100.0, \"stat...")))
    @ApiResponse(responseCode = "400", description = "查询失败", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 400, \"message\": \"查询订单列表失败\", \"data\": null}")))
    public HttpResponseEntity<?> getUserOrderList(HttpServletRequest request, 
                                              HttpServletResponse response, 
                                              @Valid OrderQueryDTO dto) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            // 获取当前用户ID
            String token = ExtractTokenUtil.extractToken(request);
            TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);
            Long userId = tokenSession.getUserId();
            
            // DTO 转 BO
            OrderQueryBo bo = DTOOrderQueryBoConverter.instance.dtoToBo(dto);
            bo.setUserId(userId);

            // 查询订单列表
            IPage<OrderInfo> orderPage = orderService.getUserOrderList(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(orderPage);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("查询订单列表失败，请求信息：{}，IP：{}，错误信息：{}", 
                    dto, 
                    clientIp, 
                    e.getMessage(), 
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询订单列表失败：" + e.getMessage());
        }
    }

    /**
     * 查询用户订单详情
     */
    @GetMapping("/details")
    public HttpResponseEntity<?> getOrderDetails(HttpServletRequest request,
                                                 HttpServletResponse response
    ,@NotNull String orderNo){
        String clientIp = IpUtil.getRealIp(request);
        String token = ExtractTokenUtil.extractToken(request);
        TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);

        try {
            List<OrderItemVo> orderItemList = orderService.getOrderDetails(orderNo, tokenSession);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(orderItemList);
        }catch (BusinessException e){
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        }catch (Exception e){
            log.error("查询订单列表失败，IP：{}，错误信息：{}",
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询详情失败：" + e.getMessage());
        }
    }

    // 商家查询指定商品订单（需该商品权限）
    @PreAuthorize("@securityExpressionUtil.isProductOperable")
    @GetMapping("/merchantQuery")
    public HttpResponseEntity<?> MerchantQueryProduct(HttpServletRequest request,
                                                      HttpServletResponse response,
                                                      @Valid OrderMerchantQueryDTO dto){
        String clientIp = IpUtil.getRealIp(request);
        String token = ExtractTokenUtil.extractToken(request);
        TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);

        try {
            OrderMerchantQueryBo bo = DTOOrderMerchantQueryConverter.instance.dtoToBo(dto);
            bo.setMerchantId(tokenSession.getUserId());
            OrderMerchantQueryVo vo = orderService.merchantQuery(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(vo);
        }catch (BusinessException e){
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        }catch (Exception e){
            log.error("查询订单列表失败，IP：{}，错误信息：{}",
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询详情失败：" + e.getMessage());
        }
    }

    // 商家查询本店铺下商品的订单列表
    /**
     * 商家查询本店铺下商品的订单列表
     * @param request
     * @param response
     * @param dto
     * @return
     */
    @PreAuthorize("@securityExpressionUtil.isProductOperable")
    @GetMapping("/merchantOrderList")
    public HttpResponseEntity<?> MerchantOrderList(HttpServletRequest request,
                                                      HttpServletResponse response,
                                                      @Valid MerchantOrderListDTO dto){
        String clientIp = IpUtil.getRealIp(request);
        String token = ExtractTokenUtil.extractToken(request);
        TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);

        try {
            MerchantOrderListBo bo = DTOMerchantOrderListConverter.instance.dtoToBo(dto);
            bo.setMerchantId(tokenSession.getUserId());
            bo.setIp(clientIp);
//            OrderMerchantQueryVo vo = orderService.merchantQuery(bo);
            List<MerchantOrderListVo> vo = orderService.merchantOrderList(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(vo);
        }catch (BusinessException e){
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        }catch (Exception e){
            log.error("查询订单列表失败，IP：{}，错误信息：{}",
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询详情失败：" + e.getMessage());
        }
    }

    //管理员查看所有订单列表
    @GetMapping("/adminOrderList")
    public HttpResponseEntity<?> AdminOrderList(HttpServletRequest request,
                                                HttpServletResponse response,
                                                @Valid AdminOrderListDTO dto){
        String clientIp = IpUtil.getRealIp(request);
//        String token = ExtractTokenUtil.extractToken(request);
//        TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);

        try {
            AdminOrderListBo bo = DTOAdminOrderListConverter.instance.dtoToBo(dto);
 //            bo.setMerchantId(tokenSession.getUserId());
             bo.setIp(clientIp);
 //            OrderMerchantQueryVo vo = orderService.merchantQuery(bo);
             IPage<AdminOrderListVo> vo = orderService.adminOrderList(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(vo);
        }catch (BusinessException e){
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        }catch (Exception e){
            log.error("查询订单列表失败，IP：{}，错误信息：{}",
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询详情失败：" + e.getMessage());
        }
    }

    /**
     * 管理员导出订单（按日期和多条件）
     */
    @GetMapping("/adminOrderExport")
    public HttpResponseEntity<?> adminOrderExport(HttpServletRequest request,
                                                  HttpServletResponse response,
                                                  @Valid AdminOrderExportDTO dto) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            AdminOrderExportBo bo = DTOAdminOrderExportConverter.instance.dtoToBo(dto);
            bo.setIp(clientIp);
            List<AdminOrderListVo> vo = orderService.exportAdminOrderList(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(vo);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("导出订单失败，IP：{}，请求参数：{}，错误信息：{}",
                    clientIp,
                    dto,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("导出订单失败：" + e.getMessage());
        }
    }

    /**
     * 管理员导出订单xlsx文件流（按日期和多条件）
     */
    @GetMapping("/adminOrderExport/xlsx")
    public void adminOrderExportXlsx(HttpServletRequest request,
                                     HttpServletResponse response,
                                     @Valid AdminOrderExportDTO dto) {
        String clientIp = IpUtil.getRealIp(request);

        try {
            AdminOrderExportBo bo = DTOAdminOrderExportConverter.instance.dtoToBo(dto);
            bo.setIp(clientIp);
            List<AdminOrderExportExcelVo> rows = orderService.exportAdminOrderExcelList(bo);

            String fileName = URLEncoder.encode("订单导出_" + System.currentTimeMillis(), StandardCharsets.UTF_8)
                    .replaceAll("\\+", "%20");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

            EasyExcel.write(response.getOutputStream(), AdminOrderExportExcelVo.class)
                    .autoCloseStream(Boolean.FALSE)
                    .sheet("订单导出")
                    .doWrite(rows);
        } catch (BusinessException e) {
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("导出订单xlsx失败，IP：{}，请求参数：{}，错误信息：{}",
                    clientIp,
                    dto,
                    e.getMessage(),
                    e
            );
            throw new RuntimeException("导出订单xlsx失败：" + e.getMessage(), e);
        }
    }

    /**
     * 用户确认收货
     */
    @PutMapping("/confirmReceipt")
    public HttpResponseEntity<?> UserConfirmReceipt(HttpServletRequest request,
                                                    HttpServletResponse response,
                                                    @ModelAttribute UserConfirmReceiptDTO dto){
        String clientIp = IpUtil.getRealIp(request);
        String token = ExtractTokenUtil.extractToken(request);
        TokenSessionModel tokenSession = tokenWhitelistService.getSessionByToken(token);

        try {
            UserConfirmReceiptBo bo = DTOUserConfirmReceiptConverter.instance.dtoToBo(dto);
            bo.setIp(clientIp);
            bo.setUserId(tokenSession.getUserId());
            orderService.userConfirmReceipt(bo);

            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().build();
        }catch (BusinessException e){
            log.warn("业务异常：{}", e.getMessage());
            throw e;
        }catch (Exception e){
            log.error("用户确认收货失败，IP：{}，错误信息：{}",
                    clientIp,
                    e.getMessage(),
                    e
            );
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("用户确认收货失败：" + e.getMessage());
        }
    }

    /**
     * 查询订单状态枚举
     */
    @GetMapping("/status-list")
    @Operation(summary = "查询订单状态列表", description = "获取所有订单状态枚举")
    @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\"code\": 200, \"message\": \"操作成功\", \"data\": [{\"code\": 0, \"desc\": \"待付款\"}, {\"code\": 1, \"desc\": \"待发货\"}]}")))
    public HttpResponseEntity<?> getOrderStatusList(HttpServletResponse response) {
        try {
            response.setStatus(HttpResponseStatus.OK.value());
            return HttpResponseEntity.ok().body(OrderStatusConstant.OrderStatusEnum.values());
        } catch (Exception e) {
            log.error("查询订单状态列表失败，错误信息：{}", e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询订单状态列表失败：" + e.getMessage());
        }
    }
}
