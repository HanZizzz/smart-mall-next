package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.common.constants.BizConstant;
import com.tongxin.smartmall.domain.bo.cart.CartAddBo;
import com.tongxin.smartmall.domain.bo.cart.CartUpdateBo;
import com.tongxin.smartmall.domain.bo.cart.CartCheckoutBo;
import com.tongxin.smartmall.domain.converter.cart.DTOCartAddBoConverter;
import com.tongxin.smartmall.domain.converter.cart.DTOCartCheckoutBoConverter;
import com.tongxin.smartmall.domain.converter.cart.DTOCartUpdateBoConverter;
import com.tongxin.smartmall.domain.dto.cart.CartAddDTO;
import com.tongxin.smartmall.domain.dto.cart.CartRemoveDTO;
import com.tongxin.smartmall.domain.dto.cart.CartComprehensiveUpdateDTO;
import com.tongxin.smartmall.domain.dto.cart.CartCheckoutDTO;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.domain.vo.cart.CartVo;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.OrderService;
import com.tongxin.smartmall.service.cartService.CartService;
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
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Title: CartController
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.controller
 * @Date: 2026/3/8 14:00
 * @Description: 购物车控制器
 */
@Slf4j
@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
@Tag(name = "购物车控制器", description = "处理购物车操作")
public class CartController {

    private final CartService cartService;
    private final OrderService orderService;
    private final TokenWhitelistService tokenWhitelistService;
    private final DTOCartAddBoConverter dtoCartAddBoConverter;
    private final DTOCartUpdateBoConverter dtoCartUpdateBoConverter;
    private final DTOCartCheckoutBoConverter dtoCartCheckoutBoConverter;

    /**
     * 添加商品到购物车方法
     * @param request http请求
     * @param response http响应
     * @param cartAddDTO 购物车添加DTO
     * @return 添加结果
     */
    @Operation(
            summary = "添加商品到购物车接口",
            description = "用户添加商品进购物车，支持指定商品、SKU和数量",
            parameters = {
                    @Parameter(
                            name = "Authorization",
                            in = ParameterIn.HEADER,
                            required = true,
                            description = "登录时获取的JWT Token（格式：Bearer {token}）",
                            example = "Bearer eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwiaWF0IjoxNzcwMjA5MDQwLCJleHAiOjE3NzA4MTM4NDB9"
                    )
            },
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "购物车添加信息",
                    required = true,
                    content = @Content(
                            mediaType = BizConstant.MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = CartAddDTO.class)
                    )
            ),
            responses = {
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.OK,
                            description = "添加成功",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "添加成功响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "添加成功示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": "操作成功",
                                                      "statusCode": "OK",
                                                      "statusCodeValue": 200
                                                    }
                                                    """
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.BAD_REQUEST,
                            description = "添加失败（如商品不存在、参数错误、Token无效）",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "添加失败响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "添加失败示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": {
                                                        "code": "CART.ADD.FAIL",
                                                        "message": "添加商品到购物车失败",
                                                        "timestamp": 1770210322045
                                                      },
                                                      "statusCode": "BAD_REQUEST",
                                                      "statusCodeValue": 400
                                                    }
                                                    """
                                    )
                            )
                    )
            }
    )
    @PostMapping("/add")
    public HttpResponseEntity<?> addToCart(HttpServletRequest request,
                                          HttpServletResponse response,
                                          @Validated @RequestBody CartAddDTO cartAddDTO) {
        // 设置响应编码
        response.setCharacterEncoding(CharEncoding.UTF_8);
        // 获取客户端IP
        String clientIp = IpUtil.getRealIp(request);
        // 获取请求方法和URL
        String requestMethod = request.getMethod();
        String requestUrl = request.getRequestURI();

        log.info("添加商品到购物车 | 请求方法：{} | 请求URL：{} | 客户端IP：{} | 商品ID：{} | SKU规格：{} | 数量：{}",
                requestMethod, requestUrl, clientIp, cartAddDTO.getProductId(), cartAddDTO.getProductSku(), cartAddDTO.getQuantity());

        try {
            // 从请求头中提取Token
            String token = ExtractTokenUtil.extractToken(request);
            if (token == null) {
                log.warn("添加商品到购物车失败，未获取到Token，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("未获取到登录凭证");
            }

            // 从Token中获取会话信息
            TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
            if (session == null || session.getUserId() == null) {
                log.warn("添加商品到购物车失败，Token无效或已过期，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
            }

            // 构建BO对象
            CartAddBo cartAddBo = dtoCartAddBoConverter.dtoToBo(cartAddDTO, clientIp);
            cartAddBo.setUserId(session.getUserId()); // 使用Token中的用户ID

            // 调用Service执行添加
            cartService.addToCart(cartAddBo);

            // 设置响应状态码并返回成功结果
            response.setStatus(HttpResponseStatus.OK.value());
            log.info("添加商品到购物车成功 | 用户ID：{} | 商品ID：{} | SKU规格：{} | 数量：{} | IP：{}",
                    session.getUserId(), cartAddDTO.getProductId(), cartAddDTO.getProductSku(), cartAddDTO.getQuantity(), clientIp);
            return HttpResponseEntity.ok("操作成功");

        } catch (BusinessException e) {
            // 业务异常，记录日志并抛出给全局异常处理器
            log.error("添加商品到购物车失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage());
            throw e;
        } catch (Exception e) {
            // 系统异常，记录日志并返回400错误
            log.error("添加商品到购物车失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("添加商品到购物车失败：" + e.getMessage());
        }
    }

    /**
     * 从购物车移除商品方法
     * @param request http请求
     * @param response http响应
     * @param cartRemoveDTO 购物车ID列表
     * @return 移除结果
     */
    @Operation(
            summary = "从购物车移除商品接口",
            description = "用户从购物车移除指定商品",
            parameters = {
                    @Parameter(
                            name = "Authorization",
                            in = ParameterIn.HEADER,
                            required = true,
                            description = "登录时获取的JWT Token（格式：Bearer {token}）",
                            example = "Bearer eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwiaWF0IjoxNzcwMjA5MDQwLCJleHAiOjE3NzA4MTM4NDB9"
                    ),
                    @Parameter(
                            name = "cartIds",
                            in = ParameterIn.QUERY,
                            required = true,
                            description = "购物车ID列表，多个ID用逗号分隔",
                            example = "1,2,3"
                    )
            },
            responses = {
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.OK,
                            description = "移除成功",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "移除成功响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "移除成功示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": "操作成功",
                                                      "statusCode": "OK",
                                                      "statusCodeValue": 200
                                                    }
                                                    """
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.BAD_REQUEST,
                            description = "移除失败（如购物车ID不存在）",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "移除失败响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "移除失败示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": {
                                                        "code": "CART.REMOVE.FAIL",
                                                        "message": "从购物车移除商品失败",
                                                        "timestamp": 1770210322045
                                                      },
                                                      "statusCode": "BAD_REQUEST",
                                                      "statusCodeValue": 400
                                                    }
                                                    """
                                    )
                            )
                    )
            }
    )
    @DeleteMapping("/remove")
    public HttpResponseEntity<?> removeFromCart(HttpServletRequest request,
                                                HttpServletResponse response,
                                                @RequestBody CartRemoveDTO cartRemoveDTO) {
        // 设置响应编码
        response.setCharacterEncoding(CharEncoding.UTF_8);
        // 获取客户端IP
        String clientIp = IpUtil.getRealIp(request);
        // 获取请求方法和URL
        String requestMethod = request.getMethod();
        String requestUrl = request.getRequestURI();
        List<Long> cartIds = cartRemoveDTO.getCartIds();

        log.info("从购物车移除商品 | 请求方法：{} | 请求URL：{} | 客户端IP：{} | 购物车ID列表：{}",
                requestMethod, requestUrl, clientIp, cartIds);

        try {
            // 从请求头中提取Token
            String token = ExtractTokenUtil.extractToken(request);
            if (token == null) {
                log.warn("从购物车移除商品失败，未获取到Token，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("未获取到登录凭证");
            }

            // 从Token中获取会话信息
            TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
            if (session == null || session.getUserId() == null) {
                log.warn("从购物车移除商品失败，Token无效或已过期，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
            }

            // 调用Service执行移除
            cartService.removeFromCart(session.getUserId(), cartIds);

            // 设置响应状态码并返回成功结果
            response.setStatus(HttpResponseStatus.OK.value());
            log.info("从购物车移除商品成功 | 用户ID：{} | 购物车ID列表：{} | IP：{}",
                    session.getUserId(), cartIds, clientIp);
            return HttpResponseEntity.ok("操作成功");

        } catch (BusinessException e) {
            // 业务异常，记录日志并抛出给全局异常处理器
            log.error("从购物车移除商品失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage());
            throw e;
        } catch (Exception e) {
            // 系统异常，记录日志并返回400错误
            log.error("从购物车移除商品失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("从购物车移除商品失败：" + e.getMessage());
        }
    }

    /**
     * 查询购物车列表方法（管理员专用）
     * @param request http请求
     * @param response http响应
     * @param userId 用户ID
     * @return 购物车列表
     */
    @Operation(
            summary = "查询购物车列表接口（管理员）",
            description = "管理员查询指定用户的购物车列表，需要管理员权限",
            parameters = {
                    @Parameter(
                            name = "Authorization",
                            in = ParameterIn.HEADER,
                            required = true,
                            description = "登录时获取的JWT Token（格式：Bearer {token}）",
                            example = "Bearer eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwiaWF0IjoxNzcwMjA5MDQwLCJleHAiOjE3NzA4MTM4NDB9"
                    ),
                    @Parameter(
                            name = "userId",
                            in = ParameterIn.QUERY,
                            required = true,
                            description = "要查询的用户ID",
                            example = "1"
                    )
            },
            responses = {
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.OK,
                            description = "查询成功",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_ARRAY,
                                            description = "购物车列表响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "查询成功示例",
                                            value = """
                                                    [
                                                      {
                                                        "id": 1,
                                                        "userId": 1,
                                                        "productId": 1,
                                                        "productName": "商品名称",
                                                        "productImage": "https://example.com/image.jpg",
                                                        "productSku": "颜色:红色,尺码:XL",
                                                        "price": 100.00,
                                                        "quantity": 2,
                                                        "selected": 1,
                                                        "subtotal": 200.00,
                                                        "createTime": "2026-03-08T14:00:00",
                                                        "updateTime": "2026-03-08T14:00:00"
                                                      }
                                                    ]
                                                    """
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.BAD_REQUEST,
                            description = "查询失败（如用户不存在）",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "查询失败响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "查询失败示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": {
                                                        "code": "CART.LIST.FAIL",
                                                        "message": "查询购物车列表失败",
                                                        "timestamp": 1770210322045
                                                      },
                                                      "statusCode": "BAD_REQUEST",
                                                      "statusCodeValue": 400
                                                    }
                                                    """
                                    )
                            )
                    )
            }
    )
    @GetMapping("/list")
    @PreAuthorize("@securityExpressionUtil.hasAnyAdminRole()")
    public HttpResponseEntity<?> getCartList(HttpServletRequest request,
                                           HttpServletResponse response,
                                           @RequestParam Long userId) {
        // 设置响应编码
        response.setCharacterEncoding(CharEncoding.UTF_8);
        // 获取客户端IP
        String clientIp = IpUtil.getRealIp(request);
        // 获取请求方法和URL
        String requestMethod = request.getMethod();
        String requestUrl = request.getRequestURI();

        log.info("查询购物车列表（管理员） | 请求方法：{} | 请求URL：{} | 客户端IP：{} | 用户ID：{}",
                requestMethod, requestUrl, clientIp, userId);

        try {
            // 从请求头中提取Token
            String token = ExtractTokenUtil.extractToken(request);
            if (token == null) {
                log.warn("查询购物车列表失败，未获取到Token，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("未获取到登录凭证");
            }

            // 从Token中获取会话信息
            TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
            if (session == null || session.getUserId() == null) {
                log.warn("查询购物车列表失败，Token无效或已过期，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
            }

            // 调用Service查询购物车列表
            List<CartVo> cartList = cartService.getCartList(userId);

            // 设置响应状态码并返回结果
            response.setStatus(HttpResponseStatus.OK.value());
            log.info("查询购物车列表成功 | 管理员ID：{} | 查询用户ID：{} | 购物车数量：{} | IP：{}",
                    session.getUserId(), userId, cartList.size(), clientIp);
            return HttpResponseEntity.ok().body(cartList);

        } catch (BusinessException e) {
            // 业务异常，记录日志并抛出给全局异常处理器
            log.error("查询购物车列表失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage());
            throw e;
        } catch (Exception e) {
            // 系统异常，记录日志并返回400错误
            log.error("查询购物车列表失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询购物车列表失败：" + e.getMessage());
        }
    }

    /**
     * 查询当前用户购物车列表方法
     * @param request http请求
     * @param response http响应
     * @return 购物车列表
     */
    @Operation(
            summary = "查询我的购物车列表接口",
            description = "用户查询自己的购物车列表，通过请求头中的Token（Authorization）获取用户信息",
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
                            responseCode = BizConstant.Swagger.OK,
                            description = "查询成功",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_ARRAY,
                                            description = "购物车列表响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "查询成功示例",
                                            value = """
                                                    [
                                                      {
                                                        "id": 1,
                                                        "userId": 1,
                                                        "productId": 1,
                                                        "productName": "商品名称",
                                                        "productImage": "https://example.com/image.jpg",
                                                        "productSku": "颜色:红色,尺码:XL",
                                                        "price": 100.00,
                                                        "quantity": 2,
                                                        "selected": 1,
                                                        "subtotal": 200.00,
                                                        "createTime": "2026-03-08T14:00:00",
                                                        "updateTime": "2026-03-08T14:00:00"
                                                      }
                                                    ]
                                                    """
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.BAD_REQUEST,
                            description = "查询失败（如Token无效/为空）",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "查询失败响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "查询失败示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": {
                                                        "code": "CART.MY_LIST.FAIL",
                                                        "message": "Token无效或已过期",
                                                        "timestamp": 1770210322045
                                                      },
                                                      "statusCode": "BAD_REQUEST",
                                                      "statusCodeValue": 400
                                                    }
                                                    """
                                    )
                            )
                    )
            }
    )
    @GetMapping("/my-list")
    public HttpResponseEntity<?> getMyCartList(HttpServletRequest request,
                                               HttpServletResponse response) {
        // 设置响应编码
        response.setCharacterEncoding(CharEncoding.UTF_8);
        // 获取客户端IP
        String clientIp = IpUtil.getRealIp(request);
        // 获取请求方法和URL
        String requestMethod = request.getMethod();
        String requestUrl = request.getRequestURI();

        log.info("查询我的购物车列表 | 请求方法：{} | 请求URL：{} | 客户端IP：{}",
                requestMethod, requestUrl, clientIp);

        try {
            // 从请求头中提取Token
            String token = ExtractTokenUtil.extractToken(request);
            if (token == null) {
                log.warn("查询我的购物车列表失败，未获取到Token，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("未获取到登录凭证");
            }

            // 从Token中获取会话信息
            TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
            if (session == null || session.getUserId() == null) {
                log.warn("查询我的购物车列表失败，Token无效或已过期，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
            }

            Long userId = session.getUserId();
            // 调用Service查询购物车列表
            List<CartVo> cartList = cartService.getCartList(userId);

            // 设置响应状态码并返回结果
            response.setStatus(HttpResponseStatus.OK.value());
            log.info("查询我的购物车列表成功 | 用户ID：{} | 购物车数量：{} | IP：{}",
                    userId, cartList.size(), clientIp);
            return HttpResponseEntity.ok().body(cartList);

        } catch (BusinessException e) {
            // 业务异常，记录日志并抛出给全局异常处理器
            log.error("查询我的购物车列表失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage());
            throw e;
        } catch (Exception e) {
            // 系统异常，记录日志并返回400错误
            log.error("查询我的购物车列表失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询我的购物车列表失败：" + e.getMessage());
        }
    }

    /**
     * 查询购物车已选商品方法
     * @param request http请求
     * @param response http响应
     * @return 已选商品列表
     */
    @Operation(
            summary = "查询购物车已选商品接口",
            description = "用户查询购物车中已选中的商品列表",
            parameters = {
                    @Parameter(
                            name = "userId",
                            in = ParameterIn.QUERY,
                            required = true,
                            description = "用户ID",
                            example = "1"
                    )
            },
            responses = {
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.OK,
                            description = "查询成功",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_ARRAY,
                                            description = "已选商品列表响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "查询成功示例",
                                            value = """
                                                    [
                                                      {
                                                        "id": 1,
                                                        "userId": 1,
                                                        "productId": 1,
                                                        "productName": "商品名称",
                                                        "productImage": "https://example.com/image.jpg",
                                                        "productSku": "颜色:红色,尺码:XL",
                                                        "price": 100.00,
                                                        "quantity": 2,
                                                        "selected": 1,
                                                        "subtotal": 200.00,
                                                        "createTime": "2026-03-08T14:00:00",
                                                        "updateTime": "2026-03-08T14:00:00"
                                                      }
                                                    ]
                                                    """
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.BAD_REQUEST,
                            description = "查询失败",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "查询失败响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "查询失败示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": {
                                                        "code": "CART.SELECTED.FAIL",
                                                        "message": "查询购物车已选商品失败",
                                                        "timestamp": 1770210322045
                                                      },
                                                      "statusCode": "BAD_REQUEST",
                                                      "statusCodeValue": 400
                                                    }
                                                    """
                                    )
                            )
                    )
            }
    )
    @GetMapping("/selected")
    public HttpResponseEntity<?> getSelectedCartItems(HttpServletRequest request,
                                                     HttpServletResponse response) {
        // 设置响应编码
        response.setCharacterEncoding(CharEncoding.UTF_8);
        // 获取客户端IP
        String clientIp = IpUtil.getRealIp(request);
        // 获取请求方法和URL
        String requestMethod = request.getMethod();
        String requestUrl = request.getRequestURI();

        log.info("查询购物车已选商品 | 请求方法：{} | 请求URL：{} | 客户端IP：{}",
                requestMethod, requestUrl, clientIp);

        try {
            // 从请求头中提取Token
            String token = ExtractTokenUtil.extractToken(request);
            if (token == null) {
                log.warn("查询购物车已选商品失败，未获取到Token，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("未获取到登录凭证");
            }

            // 从Token中获取会话信息
            TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
            if (session == null || session.getUserId() == null) {
                log.warn("查询购物车已选商品失败，Token无效或已过期，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
            }

            Long userId = session.getUserId();
            // 调用Service查询已选商品
            List<CartVo> selectedItems = cartService.getSelectedCartItems(userId);

            // 设置响应状态码并返回结果
            response.setStatus(HttpResponseStatus.OK.value());
            log.info("查询购物车已选商品成功 | 用户ID：{} | 已选商品数量：{} | IP：{}",
                    userId, selectedItems.size(), clientIp);
            return HttpResponseEntity.ok().body(selectedItems);

        } catch (BusinessException e) {
            // 业务异常，记录日志并抛出给全局异常处理器
            log.error("查询购物车已选商品失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage());
            throw e;
        } catch (Exception e) {
            // 系统异常，记录日志并返回400错误
            log.error("查询购物车已选商品失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("查询购物车已选商品失败：" + e.getMessage());
        }
    }

    /**
     * 综合更新购物车商品方法
     * @param request http请求
     * @param response http响应
     * @param cartComprehensiveUpdateDTO 购物车综合更新DTO
     * @return 操作结果
     */
    @Operation(
            summary = "综合更新购物车商品接口",
            description = "用户综合更新购物车中指定商品的数量、SKU和选中状态",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "购物车综合更新信息",
                    required = true,
                    content = @Content(
                            mediaType = BizConstant.MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = CartComprehensiveUpdateDTO.class)
                    )
            ),
            responses = {
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.OK,
                            description = "操作成功",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "操作成功响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "操作成功示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": "操作成功",
                                                      "statusCode": "OK",
                                                      "statusCodeValue": 200
                                                    }
                                                    """
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.BAD_REQUEST,
                            description = "操作失败（如购物车商品不存在）",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "操作失败响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "操作失败示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": {
                                                        "code": "CART.COMPREHENSIVE_UPDATE.FAIL",
                                                        "message": "综合更新购物车商品失败",
                                                        "timestamp": 1770210322045
                                                      },
                                                      "statusCode": "BAD_REQUEST",
                                                      "statusCodeValue": 400
                                                    }
                                                    """
                                    )
                            )
                    )
            }
    )
    @PutMapping("/update/comprehensive")
    public HttpResponseEntity<?> comprehensiveUpdate(
            HttpServletRequest request,
            HttpServletResponse response,
            @Validated @RequestBody CartComprehensiveUpdateDTO cartComprehensiveUpdateDTO) {
        // 设置响应编码
        response.setCharacterEncoding(CharEncoding.UTF_8);
        // 获取客户端IP
        String clientIp = IpUtil.getRealIp(request);
        // 获取请求方法和URL
        String requestMethod = request.getMethod();
        String requestUrl = request.getRequestURI();

        log.info("综合更新购物车商品 | 请求方法：{} | 请求URL：{} | 客户端IP：{} | 购物车ID：{} | 数量：{} | SKU：{} | 选中状态：{}",
                requestMethod, requestUrl, clientIp, cartComprehensiveUpdateDTO.getCartId(),
                cartComprehensiveUpdateDTO.getQuantity(), cartComprehensiveUpdateDTO.getProductSku(),
                cartComprehensiveUpdateDTO.getSelected());

        try {
            // 从请求头中提取Token
            String token = ExtractTokenUtil.extractToken(request);
            if (token == null) {
                log.warn("综合更新购物车商品失败，未获取到Token，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("未获取到登录凭证");
            }

            // 从Token中获取会话信息
            TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
            if (session == null || session.getUserId() == null) {
                log.warn("综合更新购物车商品失败，Token无效或已过期，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
            }

            // 将DTO转换为BO
            CartUpdateBo cartUpdateBo = dtoCartUpdateBoConverter.toCartUpdateBo(cartComprehensiveUpdateDTO);
            cartUpdateBo.setUserId(session.getUserId());

            // 调用Service综合更新购物车商品
            cartService.comprehensiveUpdate(cartUpdateBo);

            // 设置响应状态码并返回成功结果
            response.setStatus(HttpResponseStatus.OK.value());
            log.info("综合更新购物车商品成功 | 用户ID：{} | 购物车ID：{} | IP：{}",
                    session.getUserId(), cartComprehensiveUpdateDTO.getCartId(), clientIp);
            return HttpResponseEntity.ok("操作成功");

        } catch (BusinessException e) {
            // 业务异常，记录日志并抛出给全局异常处理器
            log.error("综合更新购物车商品失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage());
            throw e;
        } catch (Exception e) {
            // 系统异常，记录日志并返回400错误
            log.error("综合更新购物车商品失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("综合更新购物车商品失败：" + e.getMessage());
        }
    }

    /**
     * 全选/取消全选购物车商品方法
     * @param request http请求
     * @param response http响应
     * @param selected 选中状态
     * @return 操作结果
     */
    @Operation(
            summary = "全选/取消全选购物车商品接口",
            description = "用户全选或取消全选购物车中的所有商品",
            parameters = {
                    @Parameter(
                            name = "Authorization",
                            in = ParameterIn.HEADER,
                            required = true,
                            description = "登录时获取的JWT Token（格式：Bearer {token}）",
                            example = "Bearer eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwiaWF0IjoxNzcwMjA5MDQwLCJleHAiOjE3NzA4MTM4NDB9"
                    ),
                    @Parameter(
                            name = "selected",
                            in = ParameterIn.QUERY,
                            required = true,
                            description = "选中状态（true：全选，false：取消全选）",
                            example = "true"
                    )
            },
            responses = {
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.OK,
                            description = "操作成功",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "操作成功响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "操作成功示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": "操作成功",
                                                      "statusCode": "OK",
                                                      "statusCodeValue": 200
                                                    }
                                                    """
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.BAD_REQUEST,
                            description = "操作失败",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "操作失败响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "操作失败示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": {
                                                        "code": "CART.TOGGLE_ALL.FAIL",
                                                        "message": "全选/取消全选购物车商品失败",
                                                        "timestamp": 1770210322045
                                                      },
                                                      "statusCode": "BAD_REQUEST",
                                                      "statusCodeValue": 400
                                                    }
                                                    """
                                    )
                            )
                    )
            }
    )
    @PutMapping("/toggle/all")
    public HttpResponseEntity<?> toggleAllSelected(
            HttpServletRequest request,
            HttpServletResponse response,
            @RequestParam Boolean selected) {
        // 设置响应编码
        response.setCharacterEncoding(CharEncoding.UTF_8);
        // 获取客户端IP
        String clientIp = IpUtil.getRealIp(request);
        // 获取请求方法和URL
        String requestMethod = request.getMethod();
        String requestUrl = request.getRequestURI();

        log.info("全选/取消全选购物车商品 | 请求方法：{} | 请求URL：{} | 客户端IP：{} | 选中状态：{}",
                requestMethod, requestUrl, clientIp, selected);

        try {
            // 从请求头中提取Token
            String token = ExtractTokenUtil.extractToken(request);
            if (token == null) {
                log.warn("全选/取消全选购物车商品失败，未获取到Token，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("未获取到登录凭证");
            }

            // 从Token中获取会话信息
            TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
            if (session == null || session.getUserId() == null) {
                log.warn("全选/取消全选购物车商品失败，Token无效或已过期，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
            }

            Long userId = session.getUserId();
            // 调用Service全选/取消全选购物车商品
            cartService.toggleAllSelected(userId, selected);

            // 设置响应状态码并返回成功结果
            response.setStatus(HttpResponseStatus.OK.value());
            log.info("全选/取消全选购物车商品成功 | 用户ID：{} | 选中状态：{} | IP：{}",
                    userId, selected, clientIp);
            return HttpResponseEntity.ok("操作成功");

        } catch (BusinessException e) {
            // 业务异常，记录日志并抛出给全局异常处理器
            log.error("全选/取消全选购物车商品失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage());
            throw e;
        } catch (Exception e) {
            // 系统异常，记录日志并返回400错误
            log.error("全选/取消全选购物车商品失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("全选/取消全选购物车商品失败：" + e.getMessage());
        }
    }

    /**
     * 清空购物车方法
     * @param request http请求
     * @param response http响应
     * @return 清空结果
     */
    @Operation(
            summary = "清空购物车接口",
            description = "用户清空购物车中的所有商品",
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
                            responseCode = BizConstant.Swagger.OK,
                            description = "清空成功",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "清空成功响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "清空成功示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": "操作成功",
                                                      "statusCode": "OK",
                                                      "statusCodeValue": 200
                                                    }
                                                    """
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.BAD_REQUEST,
                            description = "清空失败",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "清空失败响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "清空失败示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": {
                                                        "code": "CART.CLEAR.FAIL",
                                                        "message": "清空购物车失败",
                                                        "timestamp": 1770210322045
                                                      },
                                                      "statusCode": "BAD_REQUEST",
                                                      "statusCodeValue": 400
                                                    }
                                                    """
                                    )
                            )
                    )
            }
    )
    @DeleteMapping("/clear")
    public HttpResponseEntity<?> clearCart(
            HttpServletRequest request,
            HttpServletResponse response) {
        // 设置响应编码
        response.setCharacterEncoding(CharEncoding.UTF_8);
        // 获取客户端IP
        String clientIp = IpUtil.getRealIp(request);
        // 获取请求方法和URL
        String requestMethod = request.getMethod();
        String requestUrl = request.getRequestURI();

        log.info("清空购物车 | 请求方法：{} | 请求URL：{} | 客户端IP：{}",
                requestMethod, requestUrl, clientIp);

        try {
            // 从请求头中提取Token
            String token = ExtractTokenUtil.extractToken(request);
            if (token == null) {
                log.warn("清空购物车失败，未获取到Token，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("未获取到登录凭证");
            }

            // 从Token中获取会话信息
            TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
            if (session == null || session.getUserId() == null) {
                log.warn("清空购物车失败，Token无效或已过期，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
            }

            Long userId = session.getUserId();
            // 调用Service清空购物车
            cartService.clearCart(userId);

            // 设置响应状态码并返回成功结果
            response.setStatus(HttpResponseStatus.OK.value());
            log.info("清空购物车成功 | 用户ID：{} | IP：{}",
                    userId, clientIp);
            return HttpResponseEntity.ok("操作成功");

        } catch (BusinessException e) {
            // 业务异常，记录日志并抛出给全局异常处理器
            log.error("清空购物车失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage());
            throw e;
        } catch (Exception e) {
            // 系统异常，记录日志并返回400错误
            log.error("清空购物车失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("清空购物车失败：" + e.getMessage());
        }
    }

    /**
     * 获取购物车总金额方法
     * @param request http请求
     * @param response http响应
     * @return 购物车总金额
     */
    @Operation(
            summary = "获取购物车总金额接口",
            description = "用户获取购物车总金额",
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
                            responseCode = BizConstant.Swagger.OK,
                            description = "获取成功",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_NUMBER,
                                            description = "购物车总金额"
                                    ),
                                    examples = @ExampleObject(
                                            name = "获取成功示例",
                                            value = "300.00"
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.BAD_REQUEST,
                            description = "获取失败（如Token无效/为空）",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "获取失败响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "获取失败示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": {
                                                        "code": "CART.TOTAL.AMOUNT.FAIL",
                                                        "message": "Token无效或已过期",
                                                        "timestamp": 1770210322045
                                                      },
                                                      "statusCode": "BAD_REQUEST",
                                                      "statusCodeValue": 400
                                                    }
                                                    """
                                    )
                            )
                    )
            }
    )
    @GetMapping("/total-amount")
    public HttpResponseEntity<?> getCartTotalAmount(
            HttpServletRequest request,
            HttpServletResponse response) {
        // 设置响应编码
        response.setCharacterEncoding(CharEncoding.UTF_8);
        // 获取客户端IP
        String clientIp = IpUtil.getRealIp(request);
        // 获取请求方法和URL
        String requestMethod = request.getMethod();
        String requestUrl = request.getRequestURI();

        log.info("获取购物车总金额 | 请求方法：{} | 请求URL：{} | 客户端IP：{}",
                requestMethod, requestUrl, clientIp);

        try {
            // 从请求头中提取Token
            String token = ExtractTokenUtil.extractToken(request);
            if (token == null) {
                log.warn("获取购物车总金额失败，未获取到Token，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("未获取到登录凭证");
            }

            // 从Token中获取会话信息
            TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
            if (session == null || session.getUserId() == null) {
                log.warn("获取购物车总金额失败，Token无效或已过期，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
            }

            Long userId = session.getUserId();
            // 调用Service获取购物车总金额
            java.math.BigDecimal totalAmount = cartService.getCartTotalAmount(userId);

            // 设置响应状态码并返回成功结果
            response.setStatus(HttpResponseStatus.OK.value());
            log.info("获取购物车总金额成功 | 用户ID：{} | 总金额：{} | IP：{}",
                    userId, totalAmount, clientIp);
            return HttpResponseEntity.ok(totalAmount);

        } catch (BusinessException e) {
            // 业务异常，记录日志并抛出给全局异常处理器
            log.error("获取购物车总金额失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage());
            throw e;
        } catch (Exception e) {
            // 系统异常，记录日志并返回400错误
            log.error("获取购物车总金额失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("获取购物车总金额失败：" + e.getMessage());
        }
    }

    /**
     * 获取购物车已选商品总金额方法
     * @param request http请求
     * @param response http响应
     * @return 已选商品总金额
     */
    @Operation(
            summary = "获取购物车已选商品总金额接口",
            description = "用户获取购物车已选商品总金额",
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
                            responseCode = BizConstant.Swagger.OK,
                            description = "获取成功",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_NUMBER,
                                            description = "已选商品总金额"
                                    ),
                                    examples = @ExampleObject(
                                            name = "获取成功示例",
                                            value = "200.00"
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.BAD_REQUEST,
                            description = "获取失败（如Token无效/为空）",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "获取失败响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "获取失败示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": {
                                                        "code": "CART.SELECTED.TOTAL.AMOUNT.FAIL",
                                                        "message": "Token无效或已过期",
                                                        "timestamp": 1770210322045
                                                      },
                                                      "statusCode": "BAD_REQUEST",
                                                      "statusCodeValue": 400
                                                    }
                                                    """
                                    )
                            )
                    )
            }
    )
    @GetMapping("/selected/total-amount")
    public HttpResponseEntity<?> getSelectedCartTotalAmount(
            HttpServletRequest request,
            HttpServletResponse response) {
        // 设置响应编码
        response.setCharacterEncoding(CharEncoding.UTF_8);
        // 获取客户端IP
        String clientIp = IpUtil.getRealIp(request);
        // 获取请求方法和URL
        String requestMethod = request.getMethod();
        String requestUrl = request.getRequestURI();

        log.info("获取购物车已选商品总金额 | 请求方法：{} | 请求URL：{} | 客户端IP：{}",
                requestMethod, requestUrl, clientIp);

        try {
            // 从请求头中提取Token
            String token = ExtractTokenUtil.extractToken(request);
            if (token == null) {
                log.warn("获取购物车已选商品总金额失败，未获取到Token，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("未获取到登录凭证");
            }

            // 从Token中获取会话信息
            TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
            if (session == null || session.getUserId() == null) {
                log.warn("获取购物车已选商品总金额失败，Token无效或已过期，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
            }

            Long userId = session.getUserId();
            // 调用Service获取购物车已选商品总金额
            BigDecimal totalAmount = cartService.getSelectedCartTotalAmount(userId);

            // 设置响应状态码并返回成功结果
            response.setStatus(HttpResponseStatus.OK.value());
            log.info("获取购物车已选商品总金额成功 | 用户ID：{} | 总金额：{} | IP：{}",
                    userId, totalAmount, clientIp);
            return HttpResponseEntity.ok(totalAmount);

        } catch (BusinessException e) {
            // 业务异常，记录日志并抛出给全局异常处理器
            log.error("获取购物车已选商品总金额失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage());
            throw e;
        } catch (Exception e) {
            // 系统异常，记录日志并返回400错误
            log.error("获取购物车已选商品总金额失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("获取购物车已选商品总金额失败：" + e.getMessage());
        }
    }

    /**
     * 从购物车结算方法
     * @param request http请求
     * @param response http响应
     * @param cartCheckoutDTO 购物车结算DTO
     * @return 订单ID
     */
    @Operation(
            summary = "从购物车结算接口",
            description = "用户从购物车选择商品进行结算，创建订单",
            parameters = {
                    @Parameter(
                            name = "Authorization",
                            in = ParameterIn.HEADER,
                            required = true,
                            description = "登录时获取的JWT Token（格式：Bearer {token}）",
                            example = "Bearer eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwiaWF0IjoxNzcwMjA5MDQwLCJleHAiOjE3NzA4MTM4NDB9"
                    )
            },
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "购物车结算信息",
                    required = true,
                    content = @Content(
                            mediaType = BizConstant.MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = CartCheckoutDTO.class)
                    )
            ),
            responses = {
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.OK,
                            description = "结算成功",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "结算成功响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "结算成功示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": 1,
                                                      "statusCode": "OK",
                                                      "statusCodeValue": 200
                                                    }
                                                    """
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = BizConstant.Swagger.BAD_REQUEST,
                            description = "结算失败（如库存不足、地址不存在）",
                            content = @Content(
                                    mediaType = BizConstant.MediaType.APPLICATION_JSON,
                                    schema = @Schema(
                                            type = BizConstant.Swagger.TYPE_OBJECT,
                                            description = "结算失败响应"
                                    ),
                                    examples = @ExampleObject(
                                            name = "结算失败示例",
                                            value = """
                                                    {
                                                      "headers": {},
                                                      "body": {
                                                        "code": "CART.CHECKOUT.FAIL",
                                                        "message": "从购物车结算失败",
                                                        "timestamp": 1770210322045
                                                      },
                                                      "statusCode": "BAD_REQUEST",
                                                      "statusCodeValue": 400
                                                    }
                                                    """
                                    )
                            )
                    )
            }
    )
    @PostMapping("/checkout")
    public HttpResponseEntity<?> checkoutFromCart(
            HttpServletRequest request,
            HttpServletResponse response,
            @Validated @RequestBody CartCheckoutDTO cartCheckoutDTO) {
        // 设置响应编码
        response.setCharacterEncoding(CharEncoding.UTF_8);
        // 获取客户端IP
        String clientIp = IpUtil.getRealIp(request);
        // 获取请求方法和URL
        String requestMethod = request.getMethod();
        String requestUrl = request.getRequestURI();

        log.info("从购物车结算 | 请求方法：{} | 请求URL：{} | 客户端IP：{} | 地址ID：{} | 购物车ID列表：{} | 备注：{}", 
                requestMethod, requestUrl, clientIp, cartCheckoutDTO.getAddressId(), cartCheckoutDTO.getCartIds(), cartCheckoutDTO.getRemark());

        try {
            // 从请求头中提取Token
            String token = ExtractTokenUtil.extractToken(request);
            if (token == null) {
                log.warn("从购物车结算失败，未获取到Token，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("未获取到登录凭证");
            }

            // 从Token中获取会话信息
            TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
            if (session == null || session.getUserId() == null) {
                log.warn("从购物车结算失败，Token无效或已过期，IP：{} | 请求方法：{} | 请求URL：{}", clientIp, requestMethod, requestUrl);
                response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
                return HttpResponseEntity.badRequest().body("登录凭证无效或已过期");
            }

            Long userId = session.getUserId();

            // 将DTO转换为BO
            CartCheckoutBo cartCheckoutBo = dtoCartCheckoutBoConverter.dtoToBo(cartCheckoutDTO, userId, clientIp);

            // 调用Service创建订单
            Long orderId = orderService.createOrderFromCart(cartCheckoutBo).getId();

            // 设置响应状态码并返回成功结果
            response.setStatus(HttpResponseStatus.OK.value());
            log.info("从购物车结算成功 | 用户ID：{} | 订单ID：{} | IP：{}",
                    userId, orderId, clientIp);
            return HttpResponseEntity.ok().body(orderId);

        } catch (BusinessException e) {
            // 业务异常，记录日志并抛出给全局异常处理器
            log.error("从购物车结算失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage());
            throw e;
        } catch (Exception e) {
            // 系统异常，记录日志并返回400错误
            log.error("从购物车结算失败，IP：{} | 请求方法：{} | 请求URL：{} | 错误信息：{}",
                    clientIp, requestMethod, requestUrl, e.getMessage(), e);
            response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
            return HttpResponseEntity.badRequest().body("从购物车结算失败：" + e.getMessage());
        }
    }
}



