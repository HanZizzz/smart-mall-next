package com.tongxin.smartmall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tongxin.smartmall.common.constants.OrderStatusConstant;
import com.tongxin.smartmall.domain.bo.cart.CartCheckoutBo;
import com.tongxin.smartmall.domain.bo.merchant.MerchantOrderDetailBo;
import com.tongxin.smartmall.domain.bo.order.OrderMerchantQueryBo;
import com.tongxin.smartmall.domain.bo.order.MerchantOrderListBo;
import com.tongxin.smartmall.domain.bo.order.AdminOrderListBo;
import com.tongxin.smartmall.domain.bo.order.AdminOrderExportBo;
import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.domain.entity.OrderItem;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.domain.vo.order.OrderItemVo;
import com.tongxin.smartmall.domain.vo.order.OrderMerchantQueryVo;
import com.tongxin.smartmall.domain.vo.order.MerchantOrderListVo;
import com.tongxin.smartmall.domain.vo.order.AdminOrderListVo;
import com.tongxin.smartmall.domain.vo.order.AdminOrderExportExcelVo;
import com.tongxin.smartmall.service.statemachine.StateTransitionContext;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Title: OrderService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/3/5 21:28
 * @Description: 订单服务接口
 */
public interface OrderService {

    /**
     * 从商品直接创建订单（初始状态：待付款）
     *
     * @param userId     用户ID
     * @param addressId  地址ID
     * @param orderItems 订单商品列表
     * @param remark     备注
     * @return 订单对象
     */
    OrderInfo createOrder(Long userId, Long addressId, List<com.tongxin.smartmall.domain.bo.order.OrderItemBo> orderItems, String remark);

    /**
     * 从购物车创建订单（初始状态：待付款）
     *
     * @param userId     用户ID
     * @param addressId  地址ID
     * @param cartIds    购物车商品ID列表
     * @param remark     备注
     * @return 订单对象
     */
    OrderInfo createOrderFromCart(Long userId, Long addressId, List<Long> cartIds, String remark,
                                  Long userCouponId, Long activityId, String groupNo);

    /**
     * 从购物车创建订单（初始状态：待付款）- BO版本
     *
     * @param cartCheckoutBo 购物车结算BO
     * @return 订单对象
     */
    OrderInfo createOrderFromCart(CartCheckoutBo cartCheckoutBo);

    /**
     * 支付订单（待付款 -> 待发货）
     *
     * @param orderNo    订单号
     * @param paymentMethod 支付方式
     * @param operatorId 操作人ID
     * @return 订单对象
     */
    OrderInfo payOrder(String orderNo, Integer paymentMethod, Long operatorId);

    /**
     * 支付订单（待付款 -> 待发货）- BO版本
     *
     * @param orderPayBo 支付订单BO
     * @return 订单对象
     */
    OrderInfo payOrder(com.tongxin.smartmall.domain.bo.order.OrderPayBo orderPayBo);

    /**
     * 发货订单（待发货 -> 待收货）
     *
     * @param orderNo    订单号
     * @param trackingNo 物流单号
     * @param operatorId 操作人ID（商家）
     * @return 订单对象
     */
    OrderInfo shipOrder(String orderNo, String trackingNo, Long operatorId);

    /**
     * 确认收货（待收货 -> 已完成）
     *
     * @param orderNo    订单号
     * @param operatorId 操作人ID（用户）
     * @return 订单对象
     */
    OrderInfo confirmReceipt(String orderNo, Long operatorId);

    /**
     * 取消订单
     *
     * @param orderNo    订单号
     * @param operatorId 操作人ID
     * @param reason     取消原因
     * @return 订单对象
     */
    OrderInfo cancelOrder(String orderNo, Long operatorId, String reason);

    /**
     * 申请退款
     *
     * @param orderNo     订单号
     * @param operatorId  操作人ID
     * @param refundAmount 退款金额
     * @param reason      退款原因
     * @return 订单对象
     */
    OrderInfo applyRefund(String orderNo, Long operatorId, BigDecimal refundAmount, String reason);

    /**
     * 处理退款（退款中 -> 已退款/退款失败）
     *
     * @param orderNo    订单号
     * @param operatorId 操作人ID（商家/管理员）
     * @param approved   是否同意退款
     * @return 订单对象
     */
    OrderInfo processRefund(String orderNo, Long operatorId, boolean approved);

    /**
     * 查询用户订单列表
     *
     * @param bo 订单查询BO
     * @return 订单列表
     */
    com.baomidou.mybatisplus.core.metadata.IPage<OrderInfo> getUserOrderList(com.tongxin.smartmall.domain.bo.order.OrderQueryBo bo);

    /**
     * 获取用户订单详情
     * @param orderNo 订单号
     * @param tokenSession 会话
     * @return 详情列表
     */
	List<OrderItemVo> getOrderDetails(String orderNo, TokenSessionModel tokenSession);

    /**
     * 商家查询指定商品订单（需该商品权限）
     * @param bo 商家查询业务类
     * @return 商家查询vo
     */
    OrderMerchantQueryVo merchantQuery(OrderMerchantQueryBo bo);

    /**
     * 商家查询本店铺下商品的订单列表
     * @param bo 商家订单列表BO
     * @return 商家订单列表VO
     */
    List<MerchantOrderListVo> merchantOrderList(MerchantOrderListBo bo);

    /**
     * 商家查询有权限的指定订单详情
     * @param bo 商家订单详情查询BO
     * @return 指定订单项及其关联订单信息
     */
    OrderMerchantQueryVo getMerchantOrderDetail(MerchantOrderDetailBo bo);

    /**
     * 用户确认收货
     * @param bo 用户确认收货BO
     */
    void userConfirmReceipt(com.tongxin.smartmall.domain.bo.order.UserConfirmReceiptBo bo);

    /**
     * 管理员查看所有订单列表
     * @param bo 管理员订单列表BO
     * @return 管理员订单列表分页VO
     */
    IPage<AdminOrderListVo> adminOrderList(AdminOrderListBo bo);

    /**
     * 管理员导出订单（按条件）
     * @param bo 导出筛选BO
     * @return 导出订单列表
     */
    List<AdminOrderListVo> exportAdminOrderList(AdminOrderExportBo bo);

    /**
     * 管理员导出订单Excel数据（按条件）
     * @param bo 导出筛选BO
     * @return Excel行数据
     */
    List<AdminOrderExportExcelVo> exportAdminOrderExcelList(AdminOrderExportBo bo);
}
