package com.tongxin.smartmall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.mapper.orderMapper.OrderInfoMapper;
import com.tongxin.smartmall.mapper.orderMapper.OrderInfoRepository;
import com.tongxin.smartmall.domain.bo.admin.DashboardSummaryBo;
import com.tongxin.smartmall.domain.vo.admin.DashboardCategoryRatioItemVo;
import com.tongxin.smartmall.domain.vo.admin.DashboardCategoryRatioVo;
import com.tongxin.smartmall.domain.vo.admin.DashboardSummaryVo;
import com.tongxin.smartmall.domain.bo.admin.DashboardTrendBo;
import com.tongxin.smartmall.domain.vo.admin.DashboardRevenueTrendVo;
import com.tongxin.smartmall.domain.vo.admin.DashboardTrendVo;
import com.tongxin.smartmall.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @Description: 管理员大盘总览服务实现类
 */
@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private static final byte PAYMENT_STATUS_PAID = 1;

    private final OrderInfoRepository orderInfoRepository;
    private final OrderInfoMapper orderInfoMapper;

    @Override
    public DashboardSummaryVo getDashboardSummary(DashboardSummaryBo bo) {
        DashboardSummaryVo vo = new DashboardSummaryVo();
        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        // 1. 订单统计
        // 简单总数：JPA
        long totalOrders = orderInfoRepository.count();
        vo.setTotalOrders(totalOrders);
        // 今日订单：MyBatis-Plus (带时间范围条件)
        long todayOrders = orderInfoMapper.selectCount(new LambdaQueryWrapper<OrderInfo>()
                .between(OrderInfo::getCreateTime, startOfDay, endOfDay));
        vo.setTodayNewOrders(todayOrders);

        // 2. 用户统计（基于 order_info 的下单用户去重）
        List<OrderInfo> allOrdersWithUser = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
            .select(OrderInfo::getUserId)
            .isNotNull(OrderInfo::getUserId));
        Set<Long> totalUserSet = new HashSet<>();
        for (OrderInfo order : allOrdersWithUser) {
            totalUserSet.add(order.getUserId());
        }
        vo.setTotalUsers((long) totalUserSet.size());

        List<OrderInfo> todayOrdersWithUser = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
            .select(OrderInfo::getUserId)
            .isNotNull(OrderInfo::getUserId)
            .between(OrderInfo::getCreateTime, startOfDay, endOfDay));
        Set<Long> todayUserSet = new HashSet<>();
        for (OrderInfo order : todayOrdersWithUser) {
            todayUserSet.add(order.getUserId());
        }
        vo.setTodayNewUsers((long) todayUserSet.size());

        // 3. 营收统计（按已支付订单汇总 actual_amount）
        List<OrderInfo> allPaidOrders = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
            .eq(OrderInfo::getPaymentStatus, 1));
        BigDecimal totalRevenue = allPaidOrders.stream()
                .map(OrderInfo::getActualAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTotalRevenue(totalRevenue);

        List<OrderInfo> todayPaidOrders = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
            .eq(OrderInfo::getPaymentStatus, 1)
                .between(OrderInfo::getCreateTime, startOfDay, endOfDay));
        BigDecimal todayRevenue = todayPaidOrders.stream()
                .map(OrderInfo::getActualAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTodayRevenue(todayRevenue);

        // 4. 通知/待办（均来自 order_info 实时统计）
        long totalNotifications = orderInfoMapper.selectCount(new LambdaQueryWrapper<OrderInfo>()
            .eq(OrderInfo::getPaymentStatus, 2));
        long pendingOrders = orderInfoMapper.selectCount(new LambdaQueryWrapper<OrderInfo>()
            .in(OrderInfo::getOrderStatus, 1, 2, 6));
        vo.setTotalNotifications(totalNotifications);
        vo.setPendingTasks(pendingOrders);

        return vo;
    }

    @Override
    public DashboardTrendVo getOrderTrend(DashboardTrendBo bo) {
        int days = (bo.getDays() != null && bo.getDays() > 0) ? bo.getDays() : 7;
        
        // 确定开始与结束时间
        LocalDate endDate = bo.getEndDate() != null ? bo.getEndDate() : LocalDate.now();
        LocalDate startDate = bo.getStartDate() != null ? bo.getStartDate() : endDate.minusDays(days - 1);

        LocalDateTime startDateTime = LocalDateTime.of(startDate, LocalTime.MIN);
        LocalDateTime endDateTime = LocalDateTime.of(endDate, LocalTime.MAX);

        // 从数据库查询指定区间内的订单创建时间
        List<OrderInfo> orders = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                .select(OrderInfo::getCreateTime)
                .between(OrderInfo::getCreateTime, startDateTime, endDateTime));

        Map<LocalDate, Long> dateCountMap = new HashMap<>();
        for (OrderInfo order : orders) {
            if (order.getCreateTime() == null) {
                continue;
            }
            LocalDate date = order.getCreateTime().toLocalDate();
            dateCountMap.put(date, dateCountMap.getOrDefault(date, 0L) + 1);
        }
        
        List<String> dates = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        // 按时间游标补齐日期，缺失日期返回 0
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            dates.add(date.format(formatter));
            values.add(dateCountMap.getOrDefault(date, 0L));
        }

        DashboardTrendVo vo = new DashboardTrendVo();
        vo.setDates(dates);
        vo.setValues(values);
        return vo;
    }

    @Override
    public DashboardTrendVo getUserTrend(DashboardTrendBo bo) {
        int days = (bo.getDays() != null && bo.getDays() > 0) ? bo.getDays() : 7;
        
        // 确定开始与结束时间
        LocalDate endDate = bo.getEndDate() != null ? bo.getEndDate() : LocalDate.now();
        LocalDate startDate = bo.getStartDate() != null ? bo.getStartDate() : endDate.minusDays(days - 1);

        LocalDateTime endDateTime = LocalDateTime.of(endDate, LocalTime.MAX);

        // 读取截止结束日期前的订单，计算每个用户的首次下单日期
        List<OrderInfo> orders = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                .select(OrderInfo::getUserId, OrderInfo::getCreateTime)
                .isNotNull(OrderInfo::getUserId)
                .le(OrderInfo::getCreateTime, endDateTime));

        Map<Long, LocalDate> firstOrderDateByUser = new HashMap<>();
        for (OrderInfo order : orders) {
            if (order.getUserId() == null || order.getCreateTime() == null) {
                continue;
            }
            LocalDate orderDate = order.getCreateTime().toLocalDate();
            LocalDate firstDate = firstOrderDateByUser.get(order.getUserId());
            if (firstDate == null || orderDate.isBefore(firstDate)) {
                firstOrderDateByUser.put(order.getUserId(), orderDate);
            }
        }

        Map<LocalDate, Long> growthByDate = new HashMap<>();
        for (LocalDate firstDate : firstOrderDateByUser.values()) {
            if (firstDate.isBefore(startDate) || firstDate.isAfter(endDate)) {
                continue;
            }
            growthByDate.put(firstDate, growthByDate.getOrDefault(firstDate, 0L) + 1);
        }
        
        List<String> dates = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        // 按时间游标补齐日期，缺失日期返回 0
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            dates.add(date.format(formatter));
            values.add(growthByDate.getOrDefault(date, 0L));
        }

        DashboardTrendVo vo = new DashboardTrendVo();
        vo.setDates(dates);
        vo.setValues(values);
        return vo;
    }

    @Override
    public DashboardRevenueTrendVo getRevenueTrend(DashboardTrendBo bo) {
        int days = (bo.getDays() != null && bo.getDays() > 0) ? bo.getDays() : 7;
        String granularity = "week".equalsIgnoreCase(bo.getGranularity()) ? "week" : "day";

        LocalDate endDate = bo.getEndDate() != null ? bo.getEndDate() : LocalDate.now();
        LocalDate startDate = bo.getStartDate() != null ? bo.getStartDate() : endDate.minusDays(days - 1);

        LocalDateTime startDateTime = LocalDateTime.of(startDate, LocalTime.MIN);
        LocalDateTime endDateTime = LocalDateTime.of(endDate, LocalTime.MAX);

        List<OrderInfo> currentOrders = queryPaidOrdersByEffectiveTime(startDateTime, endDateTime);
        Map<LocalDate, BigDecimal> revenueByBucket = new HashMap<>();
        for (OrderInfo order : currentOrders) {
            LocalDate effectiveDate = getEffectiveRevenueDate(order);
            if (effectiveDate == null || effectiveDate.isBefore(startDate) || effectiveDate.isAfter(endDate)) {
                continue;
            }
            LocalDate bucket = normalizeBucketDate(effectiveDate, granularity);
            BigDecimal amount = order.getActualAmount() == null ? BigDecimal.ZERO : order.getActualAmount();
            revenueByBucket.put(bucket, revenueByBucket.getOrDefault(bucket, BigDecimal.ZERO).add(amount));
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        List<String> dates = new ArrayList<>();
        List<BigDecimal> values = new ArrayList<>();
        BigDecimal totalRevenue = BigDecimal.ZERO;

        LocalDate cursor = normalizeBucketDate(startDate, granularity);
        LocalDate endBucket = normalizeBucketDate(endDate, granularity);
        while (!cursor.isAfter(endBucket)) {
            dates.add(cursor.format(formatter));
            BigDecimal value = revenueByBucket.getOrDefault(cursor, BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
            values.add(value);
            totalRevenue = totalRevenue.add(value);
            cursor = "week".equals(granularity) ? cursor.plusWeeks(1) : cursor.plusDays(1);
        }

        long periodDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        LocalDate previousEndDate = startDate.minusDays(1);
        LocalDate previousStartDate = previousEndDate.minusDays(periodDays - 1);

        BigDecimal previousRevenue = sumRevenue(queryPaidOrdersByEffectiveTime(
                LocalDateTime.of(previousStartDate, LocalTime.MIN),
                LocalDateTime.of(previousEndDate, LocalTime.MAX)
        ));

        BigDecimal compareRate;
        if (BigDecimal.ZERO.compareTo(previousRevenue) == 0) {
            compareRate = BigDecimal.ZERO;
        } else {
            compareRate = totalRevenue.subtract(previousRevenue)
                    .multiply(new BigDecimal("100"))
                    .divide(previousRevenue, 2, RoundingMode.HALF_UP);
        }

        DashboardRevenueTrendVo vo = new DashboardRevenueTrendVo();
        vo.setDates(dates);
        vo.setValues(values);
        vo.setTotalRevenue(totalRevenue.setScale(2, RoundingMode.HALF_UP));
        vo.setCompareRate(compareRate);
        return vo;
    }

    @Override
    public DashboardCategoryRatioVo getCategorySalesRatio(DashboardTrendBo bo) {
        int days = (bo.getDays() != null && bo.getDays() > 0) ? bo.getDays() : 7;
        String mode = "amount".equalsIgnoreCase(bo.getMode()) ? "amount" : "count";

        LocalDate endDate = bo.getEndDate() != null ? bo.getEndDate() : LocalDate.now();
        LocalDate startDate = bo.getStartDate() != null ? bo.getStartDate() : endDate.minusDays(days - 1);

        LocalDateTime startDateTime = LocalDateTime.of(startDate, LocalTime.MIN);
        LocalDateTime endDateTime = LocalDateTime.of(endDate, LocalTime.MAX);

        List<Map<String, Object>> rawRows = orderInfoMapper.selectCategorySalesRatioRaw(startDateTime, endDateTime);

        List<DashboardCategoryRatioItemVo> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Map<String, Object> row : rawRows) {
            BigDecimal countValue = toBigDecimal(row.get("countValue"));
            BigDecimal amountValue = toBigDecimal(row.get("amountValue"));
            BigDecimal value = "amount".equals(mode) ? amountValue : countValue;

            DashboardCategoryRatioItemVo item = new DashboardCategoryRatioItemVo();
            item.setCategoryId(toLong(row.get("categoryId")));
            Object categoryName = row.get("categoryName");
            item.setCategoryName(categoryName == null ? "未分类" : String.valueOf(categoryName));
            item.setValue(value.setScale(2, RoundingMode.HALF_UP));
            items.add(item);
            total = total.add(value);
        }

        for (DashboardCategoryRatioItemVo item : items) {
            if (BigDecimal.ZERO.compareTo(total) == 0) {
                item.setRatio(BigDecimal.ZERO);
            } else {
                item.setRatio(item.getValue()
                        .multiply(new BigDecimal("100"))
                        .divide(total, 2, RoundingMode.HALF_UP));
            }
        }

        items.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        DashboardCategoryRatioVo vo = new DashboardCategoryRatioVo();
        vo.setItems(items);
        vo.setTotal(total.setScale(2, RoundingMode.HALF_UP));
        return vo;
    }

    private List<OrderInfo> queryPaidOrdersByEffectiveTime(LocalDateTime start, LocalDateTime end) {
        return orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                .select(OrderInfo::getCreateTime, OrderInfo::getPaidTime, OrderInfo::getActualAmount)
                .eq(OrderInfo::getPaymentStatus, PAYMENT_STATUS_PAID)
                .and(wrapper -> wrapper
                        .between(OrderInfo::getPaidTime, start, end)
                        .or(inner -> inner
                                .isNull(OrderInfo::getPaidTime)
                                .between(OrderInfo::getCreateTime, start, end))));
    }

    private LocalDate getEffectiveRevenueDate(OrderInfo order) {
        if (order.getPaidTime() != null) {
            return order.getPaidTime().toLocalDate();
        }
        return order.getCreateTime() == null ? null : order.getCreateTime().toLocalDate();
    }

    private LocalDate normalizeBucketDate(LocalDate date, String granularity) {
        if ("week".equals(granularity)) {
            return date.minusDays(date.getDayOfWeek().getValue() - 1L);
        }
        return date;
    }

    private BigDecimal sumRevenue(List<OrderInfo> orders) {
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderInfo order : orders) {
            if (order.getActualAmount() != null) {
                sum = sum.add(order.getActualAmount());
            }
        }
        return sum;
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        return new BigDecimal(String.valueOf(value));
    }

    private Long toLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(String.valueOf(value));
    }
}
