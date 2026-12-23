package com.tongxin.smartmall.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tongxin.smartmall.common.constants.BizErrorCodes;
import com.tongxin.smartmall.common.constants.OrderStatusConstant;
import com.tongxin.smartmall.common.constants.ServiceExMessages;
import com.tongxin.smartmall.domain.bo.merchant.MerchantDashboardSummaryBo;
import com.tongxin.smartmall.domain.bo.merchant.MerchantProductListBo;
import com.tongxin.smartmall.domain.bo.merchant.RecentSalesBo;
import com.tongxin.smartmall.domain.bo.merchant.SalesByCategoryBo;
import com.tongxin.smartmall.domain.bo.merchant.SalesOverviewBo;
import com.tongxin.smartmall.domain.bo.merchant.TodoCountsBo;
import com.tongxin.smartmall.domain.bo.merchant.TopSellingProductsBo;
import com.tongxin.smartmall.domain.converter.merchant.OrderInfoMapMerchantProductCustomerVoConverter;
import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.domain.vo.merchant.MerchantDashboardSummaryVo;
import com.tongxin.smartmall.domain.vo.merchant.RecentSaleVo;
import com.tongxin.smartmall.domain.vo.merchant.MerchantTodoOrderVo;
import com.tongxin.smartmall.domain.vo.merchant.SalesByCategoryVo;
import com.tongxin.smartmall.domain.vo.merchant.SalesOverviewVo;
import com.tongxin.smartmall.domain.vo.merchant.TodoCountsVo;
import com.tongxin.smartmall.domain.vo.merchant.TopSellingProductVo;
import com.tongxin.smartmall.domain.vo.product.ProductAdminVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.mapper.orderMapper.OrderInfoMapper;
import com.tongxin.smartmall.service.MerchantDashboardService;
import com.tongxin.smartmall.service.ProductManagementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;

/**
 * @Title: MerchantDashboardServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/4/15
 * @Description: 商家仪表盘服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantDashboardServiceImpl implements MerchantDashboardService {

    private final ProductManagementService productManagementService;
    private final OrderInfoMapper orderInfoMapper;

    @Override
    public MerchantDashboardSummaryVo getDashboardSummary(MerchantDashboardSummaryBo bo) {
        if (bo == null || bo.getUserId() == null) {
            throw new BusinessException(
                    BizErrorCodes.PARAM_ERROR,
                    ServiceExMessages.PARAM_ERROR
            );
        }

        PeriodWindow window = resolvePeriodWindow(bo.getPeriod());
        List<Long> manageableProductIds = productManagementService.getManageableProductIds(bo.getUserId());
        if (manageableProductIds.isEmpty()) {
            return new MerchantDashboardSummaryVo();
        }

        List<OrderInfo> merchantOrders = loadMerchantCompletedOrders(manageableProductIds);
        List<OrderInfo> currentOrders = filterOrdersByWindow(merchantOrders, window.currentStart, window.currentEnd);
        List<OrderInfo> previousOrders = filterOrdersByWindow(merchantOrders, window.previousStart, window.previousEnd);

        List<ProductAdminVo> productList = loadAllManageableProducts(bo.getUserId(), manageableProductIds.size());
        long currentProductCount = productList.size();
        long previousProductCount = productList.stream()
                .filter(product -> product.getCreateTime() != null && !product.getCreateTime().isAfter(window.currentStart))
                .count();

        MerchantDashboardSummaryVo summaryVo = new MerchantDashboardSummaryVo();
        summaryVo.setTotalSales(sumOrderAmounts(currentOrders));
        summaryVo.setTotalOrders((long) currentOrders.size());
        summaryVo.setTotalCustomers(countDistinctCustomers(currentOrders));
        summaryVo.setTotalProducts(currentProductCount);
        summaryVo.setSalesChangeRate(calculateChangeRate(summaryVo.getTotalSales(), sumOrderAmounts(previousOrders)));
        summaryVo.setOrdersChangeRate(calculateChangeRate(summaryVo.getTotalOrders(), (long) previousOrders.size()));
        summaryVo.setCustomersChangeRate(calculateChangeRate(summaryVo.getTotalCustomers(), countDistinctCustomers(previousOrders)));
        summaryVo.setProductsChangeRate(calculateChangeRate(currentProductCount, previousProductCount));
        return summaryVo;
    }

    @Override
    public SalesOverviewVo getSalesOverview(SalesOverviewBo bo) {
        if (bo == null || bo.getUserId() == null) {
            throw new BusinessException(
                    BizErrorCodes.PARAM_ERROR,
                    ServiceExMessages.PARAM_ERROR
            );
        }

        OverviewWindow window = resolveOverviewWindow(bo.getPeriod());
        String groupBy = normalizeGroupBy(bo.getGroupBy(), window.period);

        List<Long> manageableProductIds = productManagementService.getManageableProductIds(bo.getUserId());
        if (manageableProductIds.isEmpty()) {
            return new SalesOverviewVo();
        }

        List<OrderInfo> merchantOrders = loadMerchantCompletedOrders(manageableProductIds);
        List<OrderInfo> currentOrders = filterOrdersByWindow(merchantOrders, window.currentStart, window.currentEnd);

        List<TimeBucket> buckets = buildTimeBuckets(window.currentStart, window.currentEnd, groupBy);
        Map<String, BigDecimal> salesMap = new LinkedHashMap<>();
        Map<String, Long> ordersMap = new LinkedHashMap<>();
        for (TimeBucket bucket : buckets) {
            salesMap.put(bucket.label, BigDecimal.ZERO);
            ordersMap.put(bucket.label, 0L);
        }

        for (OrderInfo order : currentOrders) {
            LocalDateTime orderTime = resolveOrderTime(order);
            if (orderTime == null) {
                continue;
            }
            TimeBucket bucket = locateBucket(orderTime, buckets);
            if (bucket == null) {
                continue;
            }
            BigDecimal amount = order.getActualAmount() != null ? order.getActualAmount() : order.getTotalAmount();
            if (amount != null) {
                salesMap.put(bucket.label, salesMap.get(bucket.label).add(amount));
            }
            ordersMap.put(bucket.label, ordersMap.get(bucket.label) + 1);
        }

        List<BigDecimal> salesSeries = salesMap.values().stream().toList();
        List<Long> ordersSeries = ordersMap.values().stream().toList();

        SalesOverviewVo vo = new SalesOverviewVo();
        vo.setCategories(buckets.stream().map(bucket -> bucket.label).toList());
        vo.setSalesSeries(salesSeries);
        vo.setOrdersSeries(ordersSeries);
        vo.setSalesYAxisMax(calculateSalesYAxisMax(salesSeries));
        vo.setOrdersYAxisMax(calculateOrdersYAxisMax(ordersSeries));
        return vo;
    }

    @Override
    public List<SalesByCategoryVo> getSalesByCategory(SalesByCategoryBo bo) {
        if (bo == null || bo.getUserId() == null) {
            throw new BusinessException(
                    BizErrorCodes.PARAM_ERROR,
                    ServiceExMessages.PARAM_ERROR
            );
        }

        OverviewWindow window = resolveOverviewWindow(bo.getPeriod());
        List<Long> manageableProductIds = productManagementService.getManageableProductIds(bo.getUserId());
        if (manageableProductIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<OrderInfo> merchantOrders = loadMerchantCompletedOrders(manageableProductIds);
        List<OrderInfo> currentOrders = filterOrdersByWindow(merchantOrders, window.currentStart, window.currentEnd);
        if (currentOrders.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> currentOrderIds = currentOrders.stream()
                .map(OrderInfo::getId)
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet());
        if (currentOrderIds.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, String> productCategoryNameMap = loadAllManageableProducts(bo.getUserId(), manageableProductIds.size())
                .stream()
                .collect(java.util.stream.Collectors.toMap(
                        ProductAdminVo::getId,
                        product -> product.getCategoryName() == null ? "未分类" : product.getCategoryName(),
                        (a, b) -> a
                ));

        List<Map<String, Object>> orderItemMaps = orderInfoMapper.findOrderItemsByProductIdsWithOrderId(manageableProductIds);
        if (orderItemMaps == null || orderItemMaps.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, BigDecimal> categorySalesMap = new HashMap<>();
        Map<String, Set<Long>> categoryOrderSetMap = new HashMap<>();

        for (Map<String, Object> orderItemMap : orderItemMaps) {
            Long orderId = OrderInfoMapMerchantProductCustomerVoConverter.instance.toOrderId(orderItemMap);
            if (orderId == null || !currentOrderIds.contains(orderId)) {
                continue;
            }

            Long productId = toLong(orderItemMap.get("product_id"));
            String categoryName = productCategoryNameMap.getOrDefault(productId, "未分类");
            BigDecimal subtotal = OrderInfoMapMerchantProductCustomerVoConverter.instance.toBigDecimal(orderItemMap.get("subtotal"));

            categorySalesMap.merge(categoryName, subtotal, BigDecimal::add);
            categoryOrderSetMap.computeIfAbsent(categoryName, key -> new HashSet<>()).add(orderId);
        }

        BigDecimal totalSales = categorySalesMap.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalSales.compareTo(BigDecimal.ZERO) <= 0) {
            return Collections.emptyList();
        }

        return categorySalesMap.entrySet().stream()
                .map(entry -> {
                    SalesByCategoryVo vo = new SalesByCategoryVo();
                    vo.setCategoryName(entry.getKey());
                    vo.setSalesAmount(entry.getValue());
                    vo.setOrderCount((long) categoryOrderSetMap.getOrDefault(entry.getKey(), Collections.emptySet()).size());
                    vo.setProportion(entry.getValue()
                            .multiply(BigDecimal.valueOf(100))
                            .divide(totalSales, 2, RoundingMode.HALF_UP));
                    return vo;
                })
                .sorted((a, b) -> b.getSalesAmount().compareTo(a.getSalesAmount()))
                .toList();
    }

    private Long toLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        try {
            return value == null ? null : Long.parseLong(value.toString());
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public IPage<TopSellingProductVo> getTopSellingProducts(TopSellingProductsBo bo) {
        if (bo == null || bo.getUserId() == null) {
            throw new BusinessException(
                    BizErrorCodes.PARAM_ERROR,
                    ServiceExMessages.PARAM_ERROR
            );
        }

        int pageNum = bo.getPageNum() == null || bo.getPageNum() < 1 ? 1 : bo.getPageNum();
        int pageSize = bo.getPageSize() == null || bo.getPageSize() < 1 ? 10 : bo.getPageSize();

        OverviewWindow window = resolveOverviewWindow(bo.getPeriod());
        List<Long> manageableProductIds = productManagementService.getManageableProductIds(bo.getUserId());
        if (manageableProductIds.isEmpty()) {
            return new Page<>(pageNum, pageSize, 0);
        }

        List<OrderInfo> merchantOrders = loadMerchantCompletedOrders(manageableProductIds);
        List<OrderInfo> currentOrders = filterOrdersByWindow(merchantOrders, window.currentStart, window.currentEnd);
        if (currentOrders.isEmpty()) {
            return new Page<>(pageNum, pageSize, 0);
        }

        Set<Long> currentOrderIds = currentOrders.stream()
                .map(OrderInfo::getId)
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet());
        if (currentOrderIds.isEmpty()) {
            return new Page<>(pageNum, pageSize, 0);
        }

        Map<Long, String> productNameMap = loadAllManageableProducts(bo.getUserId(), manageableProductIds.size())
                .stream()
                .collect(java.util.stream.Collectors.toMap(
                        ProductAdminVo::getId,
                        product -> product.getName() == null ? "未知商品" : product.getName(),
                        (a, b) -> a
                ));

        List<Map<String, Object>> orderItemMaps = orderInfoMapper.findOrderItemsByProductIdsWithOrderId(manageableProductIds);
        if (orderItemMaps == null || orderItemMaps.isEmpty()) {
            return new Page<>(pageNum, pageSize, 0);
        }

        Map<Long, TopSellingStat> statMap = new HashMap<>();
        for (Map<String, Object> orderItemMap : orderItemMaps) {
            Long orderId = OrderInfoMapMerchantProductCustomerVoConverter.instance.toOrderId(orderItemMap);
            if (orderId == null || !currentOrderIds.contains(orderId)) {
                continue;
            }

            Long productId = toLong(orderItemMap.get("product_id"));
            if (productId == null) {
                continue;
            }

            TopSellingStat stat = statMap.computeIfAbsent(productId, key -> new TopSellingStat());
            stat.productId = productId;
            stat.productName = productNameMap.getOrDefault(productId, "未知商品");

            Long quantity = toLong(orderItemMap.get("quantity"));
            if (quantity != null) {
                stat.salesVolume += quantity;
            }

            BigDecimal subtotal = OrderInfoMapMerchantProductCustomerVoConverter.instance.toBigDecimal(orderItemMap.get("subtotal"));
            stat.revenue = stat.revenue.add(subtotal);
            stat.orderIds.add(orderId);
        }

        List<TopSellingProductVo> allRecords = statMap.values().stream()
                .map(stat -> {
                    TopSellingProductVo vo = new TopSellingProductVo();
                    vo.setProductId(stat.productId);
                    vo.setProductName(stat.productName);
                    vo.setSalesVolume(stat.salesVolume);
                    vo.setRevenue(stat.revenue);
                    vo.setOrders((long) stat.orderIds.size());
                    return vo;
                })
                .sorted((a, b) -> {
                    int bySales = Long.compare(b.getSalesVolume(), a.getSalesVolume());
                    if (bySales != 0) {
                        return bySales;
                    }
                    return b.getRevenue().compareTo(a.getRevenue());
                })
                .toList();

        long total = allRecords.size();
        int fromIndex = Math.max((pageNum - 1) * pageSize, 0);
        int toIndex = Math.min(fromIndex + pageSize, allRecords.size());
        List<TopSellingProductVo> pageRecords = fromIndex >= allRecords.size()
                ? Collections.emptyList()
                : allRecords.subList(fromIndex, toIndex);

        IPage<TopSellingProductVo> page = new Page<>(pageNum, pageSize, total);
        page.setRecords(new ArrayList<>(pageRecords));
        return page;
    }

    @Override
    public IPage<RecentSaleVo> getRecentSales(RecentSalesBo bo) {
        if (bo == null || bo.getUserId() == null) {
            throw new BusinessException(
                    BizErrorCodes.PARAM_ERROR,
                    ServiceExMessages.PARAM_ERROR
            );
        }

        int pageNum = bo.getPageNum() == null || bo.getPageNum() < 1 ? 1 : bo.getPageNum();
        int pageSize = bo.getPageSize() == null || bo.getPageSize() < 1 ? 10 : bo.getPageSize();

        OverviewWindow window = resolveOverviewWindow(bo.getPeriod());
        List<Long> manageableProductIds = productManagementService.getManageableProductIds(bo.getUserId());
        if (manageableProductIds.isEmpty()) {
            return new Page<>(pageNum, pageSize, 0);
        }

        List<OrderInfo> merchantOrders = loadMerchantCompletedOrders(manageableProductIds);
        List<OrderInfo> currentOrders = filterOrdersByWindow(merchantOrders, window.currentStart, window.currentEnd);
        if (currentOrders.isEmpty()) {
            return new Page<>(pageNum, pageSize, 0);
        }

        Set<Long> currentOrderIds = currentOrders.stream()
                .map(OrderInfo::getId)
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet());
        if (currentOrderIds.isEmpty()) {
            return new Page<>(pageNum, pageSize, 0);
        }

        Map<Long, String> productNameMap = loadAllManageableProducts(bo.getUserId(), manageableProductIds.size())
                .stream()
                .collect(java.util.stream.Collectors.toMap(
                        ProductAdminVo::getId,
                        product -> product.getName() == null ? "未知商品" : product.getName(),
                        (a, b) -> a
                ));

        Map<Long, Set<String>> orderProductNameMap = new HashMap<>();
        List<Map<String, Object>> orderItemMaps = orderInfoMapper.findOrderItemsByProductIdsWithOrderId(manageableProductIds);
        if (orderItemMaps != null && !orderItemMaps.isEmpty()) {
            for (Map<String, Object> orderItemMap : orderItemMaps) {
                Long orderId = OrderInfoMapMerchantProductCustomerVoConverter.instance.toOrderId(orderItemMap);
                if (orderId == null || !currentOrderIds.contains(orderId)) {
                    continue;
                }
                Long productId = toLong(orderItemMap.get("product_id"));
                String productName = orderItemMap.get("product_name") == null
                        ? productNameMap.getOrDefault(productId, "未知商品")
                        : orderItemMap.get("product_name").toString();
                orderProductNameMap
                        .computeIfAbsent(orderId, key -> new java.util.LinkedHashSet<>())
                        .add(productName);
            }
        }

        List<RecentSaleVo> allRecords = currentOrders.stream()
                .sorted((a, b) -> {
                    LocalDateTime at = resolveOrderTime(a);
                    LocalDateTime bt = resolveOrderTime(b);
                    if (at == null && bt == null) {
                        return 0;
                    }
                    if (at == null) {
                        return 1;
                    }
                    if (bt == null) {
                        return -1;
                    }
                    return bt.compareTo(at);
                })
                .map(order -> {
                    RecentSaleVo vo = new RecentSaleVo();
                    vo.setOrderNo(order.getOrderNo());
                    vo.setAmount(order.getActualAmount() != null ? order.getActualAmount() : order.getTotalAmount());
                    vo.setStatus(resolveOrderStatusDesc(order.getOrderStatus()));
                    vo.setTime(resolveOrderTime(order));

                    Set<String> productNames = orderProductNameMap.getOrDefault(order.getId(), Collections.emptySet());
                    if (productNames.isEmpty()) {
                        vo.setProductName("未知商品");
                    } else {
                        vo.setProductName(String.join("、", productNames));
                    }
                    return vo;
                })
                .toList();

        long total = allRecords.size();
        int fromIndex = Math.max((pageNum - 1) * pageSize, 0);
        int toIndex = Math.min(fromIndex + pageSize, allRecords.size());
        List<RecentSaleVo> pageRecords = fromIndex >= allRecords.size()
                ? Collections.emptyList()
                : allRecords.subList(fromIndex, toIndex);

        IPage<RecentSaleVo> page = new Page<>(pageNum, pageSize, total);
        page.setRecords(new ArrayList<>(pageRecords));
        return page;
    }

    private String resolveOrderStatusDesc(Byte orderStatus) {
        if (orderStatus == null) {
            return "未知状态";
        }
        try {
            return OrderStatusConstant.OrderStatusEnum.getByCode(orderStatus.intValue()).getDesc();
        } catch (Exception e) {
            return "未知状态";
        }
    }

        @Override
        public TodoCountsVo getTodoCounts(TodoCountsBo bo) {
        if (bo == null || bo.getUserId() == null) {
            throw new BusinessException(
                BizErrorCodes.PARAM_ERROR,
                ServiceExMessages.PARAM_ERROR
            );
        }

        int pageNum = bo.getPageNum() == null || bo.getPageNum() < 1 ? 1 : bo.getPageNum();
        int pageSize = bo.getPageSize() == null || bo.getPageSize() < 1 ? 10 : bo.getPageSize();
        int lowStockThreshold = bo.getLowStockThreshold() == null || bo.getLowStockThreshold() < 0
            ? 10 : bo.getLowStockThreshold();

        List<Long> manageableProductIds = productManagementService.getManageableProductIds(bo.getUserId());
        if (manageableProductIds.isEmpty()) {
            TodoCountsVo emptyVo = new TodoCountsVo();
            emptyVo.setTodoOrderPage(new Page<>(pageNum, pageSize, 0));
            return emptyVo;
        }

        List<OrderInfo> merchantOrders = loadMerchantOrders(manageableProductIds);
        byte pendingShipmentStatus = OrderStatusConstant.OrderStatusEnum.PENDING_DELIVERY.getCode().byteValue();
        byte refundingStatus = OrderStatusConstant.OrderStatusEnum.REFUNDING.getCode().byteValue();

        long pendingShipmentCount = merchantOrders.stream()
            .filter(order -> order.getOrderStatus() != null && order.getOrderStatus().equals(pendingShipmentStatus))
            .count();

        long refundingCount = merchantOrders.stream()
            .filter(order -> order.getOrderStatus() != null && order.getOrderStatus().equals(refundingStatus))
            .count();

        LocalDateTime todayStart = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        long todayNewOrderCount = merchantOrders.stream()
            .filter(order -> isInWindow(order.getCreateTime(), todayStart, todayEnd))
            .count();

        List<ProductAdminVo> productList = loadAllManageableProducts(bo.getUserId(), manageableProductIds.size());
        long lowStockCount = productList.stream()
            .filter(product -> product.getStock() != null && product.getStock() <= lowStockThreshold)
            .count();

        List<MerchantTodoOrderVo> todoOrders = merchantOrders.stream()
            .filter(order -> order.getOrderStatus() != null
                && (order.getOrderStatus().equals(pendingShipmentStatus)
                || order.getOrderStatus().equals(refundingStatus)))
            .sorted(Comparator.comparing(OrderInfo::getCreateTime,
                Comparator.nullsLast(LocalDateTime::compareTo)).reversed())
            .map(this::toMerchantTodoOrderVo)
            .toList();

        long total = todoOrders.size();
        int fromIndex = Math.max((pageNum - 1) * pageSize, 0);
        int toIndex = Math.min(fromIndex + pageSize, todoOrders.size());
        List<MerchantTodoOrderVo> pageRecords = fromIndex >= todoOrders.size()
            ? Collections.emptyList()
            : todoOrders.subList(fromIndex, toIndex);

        IPage<MerchantTodoOrderVo> todoPage = new Page<>(pageNum, pageSize, total);
        todoPage.setRecords(pageRecords);

        TodoCountsVo vo = new TodoCountsVo();
        vo.setPendingShipmentCount(pendingShipmentCount);
        vo.setRefundingCount(refundingCount);
        vo.setLowStockCount(lowStockCount);
        vo.setTodayNewOrderCount(todayNewOrderCount);
        vo.setTodoOrderPage(todoPage);
        return vo;
        }

        private MerchantTodoOrderVo toMerchantTodoOrderVo(OrderInfo order) {
        MerchantTodoOrderVo vo = new MerchantTodoOrderVo();
        vo.setOrderNo(order.getOrderNo());
        vo.setOrderStatus(order.getOrderStatus());
        vo.setAmount(order.getActualAmount() != null ? order.getActualAmount() : order.getTotalAmount());
        vo.setCreateTime(order.getCreateTime());
        vo.setShippingName(order.getShippingName());
        vo.setShippingPhone(order.getShippingPhone());
        return vo;
        }

    private List<OrderInfo> loadMerchantCompletedOrders(List<Long> manageableProductIds) {
        List<OrderInfo> orderInfos = loadMerchantOrders(manageableProductIds);
        if (orderInfos.isEmpty()) {
            return Collections.emptyList();
        }

        byte completedStatus = OrderStatusConstant.OrderStatusEnum.COMPLETED.getCode().byteValue();
        return orderInfos.stream()
                .filter(order -> order.getOrderStatus() != null && order.getOrderStatus().equals(completedStatus))
                .toList();
    }

    private List<OrderInfo> loadMerchantOrders(List<Long> manageableProductIds) {
        List<Map<String, Object>> orderItemMaps = orderInfoMapper.findOrderItemsByProductIdsWithOrderId(manageableProductIds);
        if (orderItemMaps == null || orderItemMaps.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> orderIds = orderItemMaps.stream()
                .map(OrderInfoMapMerchantProductCustomerVoConverter.instance::toOrderId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (orderIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<OrderInfo> orderInfos = orderInfoMapper.findOrderInfosByIds(orderIds);
        if (orderInfos == null || orderInfos.isEmpty()) {
            return Collections.emptyList();
        }

        return orderInfos;
    }

    private List<OrderInfo> filterOrdersByWindow(List<OrderInfo> orders, LocalDateTime start, LocalDateTime end) {
        if (orders == null || orders.isEmpty()) {
            return Collections.emptyList();
        }
        return orders.stream()
                .filter(order -> isInWindow(resolveOrderTime(order), start, end))
                .toList();
    }

    private LocalDateTime resolveOrderTime(OrderInfo order) {
        if (order == null) {
            return null;
        }
        if (order.getCompletedTime() != null) {
            return order.getCompletedTime();
        }
        if (order.getPaidTime() != null) {
            return order.getPaidTime();
        }
        return order.getCreateTime();
    }

    private boolean isInWindow(LocalDateTime value, LocalDateTime start, LocalDateTime end) {
        return value != null
                && start != null
                && end != null
                && !value.isBefore(start)
                && value.isBefore(end);
    }

    private BigDecimal sumOrderAmounts(List<OrderInfo> orders) {
        if (orders == null || orders.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (OrderInfo order : orders) {
            BigDecimal amount = order.getActualAmount() != null ? order.getActualAmount() : order.getTotalAmount();
            if (amount != null) {
                total = total.add(amount);
            }
        }
        return total;
    }

    private long countDistinctCustomers(List<OrderInfo> orders) {
        if (orders == null || orders.isEmpty()) {
            return 0L;
        }
        return orders.stream()
                .map(OrderInfo::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .count();
    }

    private BigDecimal calculateChangeRate(BigDecimal current, BigDecimal previous) {
        if (current == null) {
            current = BigDecimal.ZERO;
        }
        if (previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return current.compareTo(BigDecimal.ZERO) == 0
                    ? BigDecimal.ZERO
                    : BigDecimal.valueOf(100L).setScale(2, RoundingMode.HALF_UP);
        }
        return current.subtract(previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(previous, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateChangeRate(long current, long previous) {
        return calculateChangeRate(BigDecimal.valueOf(current), BigDecimal.valueOf(previous));
    }

    private OverviewWindow resolveOverviewWindow(String period) {
        String normalized = period == null ? "month" : period.trim().toLowerCase(Locale.ROOT);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime currentStart;
        LocalDateTime previousStart;

        switch (normalized) {
            case "week" -> {
                currentStart = now.minusWeeks(1);
                previousStart = now.minusWeeks(2);
            }
            case "year" -> {
                currentStart = now.minusYears(1);
                previousStart = now.minusYears(2);
            }
            case "month" -> {
                currentStart = now.minusMonths(1);
                previousStart = now.minusMonths(2);
            }
            default -> {
                currentStart = now.minusMonths(1);
                previousStart = now.minusMonths(2);
                normalized = "month";
            }
        }

        OverviewWindow window = new OverviewWindow();
        window.period = normalized;
        window.currentStart = currentStart;
        window.currentEnd = now;
        window.previousStart = previousStart;
        window.previousEnd = currentStart;
        return window;
    }

    private PeriodWindow resolvePeriodWindow(String period) {
        String normalized = period == null ? "month" : period.trim().toLowerCase(Locale.ROOT);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime currentStart;
        LocalDateTime previousStart;

        switch (normalized) {
            case "day" -> {
                currentStart = now.minusDays(1);
                previousStart = now.minusDays(2);
            }
            case "week" -> {
                currentStart = now.minusDays(7);
                previousStart = now.minusDays(14);
            }
            case "month" -> {
                currentStart = now.minusDays(30);
                previousStart = now.minusDays(60);
            }
            default -> {
                currentStart = now.minusDays(30);
                previousStart = now.minusDays(60);
            }
        }

        PeriodWindow window = new PeriodWindow();
        window.currentStart = currentStart;
        window.currentEnd = now;
        window.previousStart = previousStart;
        window.previousEnd = currentStart;
        return window;
    }

    private List<ProductAdminVo> loadAllManageableProducts(Long userId, int totalSize) {
        MerchantProductListBo bo = new MerchantProductListBo();
        bo.setUserId(userId);
        bo.setPageNum(1);
        bo.setPageSize(Math.max(totalSize, 1));
        IPage<ProductAdminVo> page = productManagementService.pageManageableProductList(bo);
        if (page == null || page.getRecords() == null) {
            return Collections.emptyList();
        }
        return page.getRecords();
    }

    private BigDecimal calculateSalesYAxisMax(List<BigDecimal> salesSeries) {
        if (salesSeries == null || salesSeries.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal max = salesSeries.stream().filter(Objects::nonNull).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        if (max.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return max.multiply(BigDecimal.valueOf(1.2)).setScale(0, RoundingMode.CEILING);
    }

    private Long calculateOrdersYAxisMax(List<Long> ordersSeries) {
        if (ordersSeries == null || ordersSeries.isEmpty()) {
            return 0L;
        }
        Long max = ordersSeries.stream().filter(Objects::nonNull).max(Long::compareTo).orElse(0L);
        if (max <= 0L) {
            return 0L;
        }
        return (long) Math.ceil(max * 1.2D);
    }

    private String normalizeGroupBy(String groupBy, String period) {
        String normalized = groupBy == null ? "week" : groupBy.trim().toLowerCase(Locale.ROOT);
        if ("day".equals(normalized) || "week".equals(normalized) || "month".equals(normalized)) {
            return normalized;
        }
        return switch (period) {
            case "week" -> "day";
            case "year" -> "month";
            default -> "week";
        };
    }

    private List<TimeBucket> buildTimeBuckets(LocalDateTime start, LocalDateTime end, String groupBy) {
        if (start == null || end == null || !start.isBefore(end)) {
            return Collections.emptyList();
        }

        List<TimeBucket> buckets = new java.util.ArrayList<>();
        LocalDateTime cursor = alignStart(start, groupBy);
        while (cursor.isBefore(end)) {
            LocalDateTime next = nextBucketStart(cursor, groupBy);
            if (next.isAfter(end)) {
                next = end;
            }
            String label = buildBucketLabel(cursor, groupBy, buckets.size() + 1);
            buckets.add(new TimeBucket(label, cursor, next));
            cursor = next;
        }
        return buckets;
    }

    private LocalDateTime alignStart(LocalDateTime start, String groupBy) {
        return switch (groupBy) {
            case "day" -> start.toLocalDate().atStartOfDay();
            case "month" -> start.withDayOfMonth(1).toLocalDate().atStartOfDay();
            default -> start.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();
        };
    }

    private LocalDateTime nextBucketStart(LocalDateTime cursor, String groupBy) {
        return switch (groupBy) {
            case "day" -> cursor.plusDays(1);
            case "month" -> cursor.plusMonths(1).withDayOfMonth(1).toLocalDate().atStartOfDay();
            default -> cursor.plusWeeks(1);
        };
    }

    private String buildBucketLabel(LocalDateTime cursor, String groupBy, int index) {
        return switch (groupBy) {
            case "day" -> cursor.toLocalDate().toString();
            case "month" -> cursor.getMonth().toString().substring(0, 1) + cursor.getMonth().toString().substring(1).toLowerCase(Locale.ROOT);
            default -> "Week " + index;
        };
    }

    private TimeBucket locateBucket(LocalDateTime orderTime, List<TimeBucket> buckets) {
        for (TimeBucket bucket : buckets) {
            if (!orderTime.isBefore(bucket.start) && orderTime.isBefore(bucket.end)) {
                return bucket;
            }
        }
        return null;
    }

    private static class PeriodWindow {
        private LocalDateTime currentStart;
        private LocalDateTime currentEnd;
        private LocalDateTime previousStart;
        private LocalDateTime previousEnd;
    }

    private static class OverviewWindow {
        private String period;
        private LocalDateTime currentStart;
        private LocalDateTime currentEnd;
        private LocalDateTime previousStart;
        private LocalDateTime previousEnd;
    }

    private static class TimeBucket {
        private final String label;
        private final LocalDateTime start;
        private final LocalDateTime end;

        private TimeBucket(String label, LocalDateTime start, LocalDateTime end) {
            this.label = label;
            this.start = start;
            this.end = end;
        }
    }

    private static class TopSellingStat {
        private Long productId;
        private String productName;
        private long salesVolume = 0L;
        private BigDecimal revenue = BigDecimal.ZERO;
        private final Set<Long> orderIds = new HashSet<>();
    }
}
