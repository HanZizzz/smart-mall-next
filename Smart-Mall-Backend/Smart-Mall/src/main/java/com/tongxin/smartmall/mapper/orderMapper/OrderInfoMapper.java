package com.tongxin.smartmall.mapper.orderMapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.domain.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @Title: OrderInfoMapper
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.orderMapper
 * @Date: 2026/3/6 13:48
 * @Description: 订单信息Mapper
 */
@Mapper
public interface OrderInfoMapper extends BaseMapper<OrderInfo> {

	/**
	 * 根据订单号查询订单信息
	 * @param orderNo 订单号
	 * @return 订单信息
	 */
	@Select("select * from order_info where order_no = #{orderNo}")
	OrderInfo findByOrderNo(@Param("orderNo") String orderNo);

	/**
	 * 查询用户最近订单
	 */
	@Select("SELECT * FROM order_info WHERE user_id = #{userId} AND order_status = 1 ORDER BY create_time DESC LIMIT 10")
	List<OrderInfo> selectRecentOrdersByUserId(@Param("userId") Long userId);

	/**
	 * 根据用户ID查询最近的订单（带数量限制）
	 * @param userId 用户ID
	 * @param limit 数量限制
	 * @return 订单信息列表
	 */
	@Select("SELECT * FROM order_info WHERE user_id = #{userId} AND order_status = 1 ORDER BY create_time DESC LIMIT #{limit}")
	List<OrderInfo> selectRecentOrdersByUserIdWithLimit(@Param("userId") Long userId, @Param("limit") int limit);

	/**
	 * 查询用户总消费金额
	 */
	@Select("SELECT COALESCE(SUM(total_amount), 0) FROM order_info WHERE user_id = #{userId} AND order_status = 1")
	BigDecimal selectTotalConsumptionByUserId(@Param("userId") Long userId);

	/**
	 * 查询用户订单数量
	 */
	@Select("SELECT COUNT(*) FROM order_info WHERE user_id = #{userId} AND order_status = 1")
	Integer selectOrderCountByUserId(@Param("userId") Long userId);

	/**
	 * 商家查询指定订单信息
	 *
	 */

	/**
	 * 查询商家可管理的商品ID列表
	 */
	@Select("SELECT product_id FROM product_management WHERE user_id = #{merchantId} AND status = 1")
	List<Long> findProductIdsByMerchantId(@Param("merchantId") Long merchantId);

	/**
     * 根据商品ID列表查询订单商品（含订单信息，避免延迟加载）
     * @param productIds 商品ID列表
     * @return 订单商品列表
     */
    @Select({"<script>",
        "SELECT oii.*, oii.order_id, oii.product_id FROM order_item oii WHERE oii.product_id IN",
        "<foreach item='item' collection='productIds' open='(' separator=',' close=')'>",
        "#{item}",
        "</foreach>",
        "</script>"})
    List<Map<String, Object>> findOrderItemsByProductIdsWithOrderId(List<Long> productIds);

	/**
	 * 根据商品ID列表查询订单ID列表（直接查询数据库，避免延迟加载）
	 * @param productIds 商品ID列表
	 * @return 订单ID列表
	 */
	@Select({"<script>",
		"SELECT DISTINCT order_id FROM order_item WHERE product_id IN (",
		"<foreach item='item' collection='productIds' separator=','>",
		"#{item}",
		"</foreach>",
		")",
		"</script>"})
	List<Long> findOrderIdsByProductIds(@Param("productIds") List<Long> productIds);

	/**
	 * 根据订单ID列表查询订单信息
	 * @param orderIds 订单ID列表
	 * @return 订单信息列表
	 */
	@Select({"<script>",
		"SELECT * FROM order_info WHERE id IN (",
		"<foreach item='item' collection='orderIds' separator=','>",
		"#{item}",
		"</foreach>",
		")",
		"</script>"})
	List<OrderInfo> findOrderInfosByIds(@Param("orderIds") List<Long> orderIds);

	/**
	 * 查询所有订单信息（管理员使用）
	 * @return 所有订单信息列表
	 */
	@Select("SELECT * FROM order_info ORDER BY create_time DESC")
	List<OrderInfo> findAllOrderInfos();

	/**
	 * 查询分类销量占比原始数据（按分类聚合）
	 */
	@Select("SELECT pc.id AS categoryId, " +
			"COALESCE(pc.name, '未分类') AS categoryName, " +
			"COALESCE(SUM(oi.quantity), 0) AS countValue, " +
			"COALESCE(SUM(oi.subtotal), 0) AS amountValue " +
			"FROM order_item oi " +
			"JOIN order_info o ON oi.order_id = o.id " +
			"LEFT JOIN product p ON oi.product_id = p.id " +
			"LEFT JOIN product_categories pc ON p.category_id = pc.id " +
			"WHERE o.payment_status = 1 " +
			"AND o.order_status NOT IN (5, 6, 7) " +
			"AND IFNULL(o.paid_time, o.create_time) BETWEEN #{startTime} AND #{endTime} " +
			"GROUP BY pc.id, pc.name")
	List<Map<String, Object>> selectCategorySalesRatioRaw(@Param("startTime") LocalDateTime startTime,
													  @Param("endTime") LocalDateTime endTime);

}
