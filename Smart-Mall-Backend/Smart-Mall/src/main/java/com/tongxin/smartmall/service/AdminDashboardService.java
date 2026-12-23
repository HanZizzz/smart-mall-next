package com.tongxin.smartmall.service;

import com.tongxin.smartmall.domain.bo.admin.DashboardSummaryBo;
import com.tongxin.smartmall.domain.vo.admin.DashboardCategoryRatioVo;
import com.tongxin.smartmall.domain.vo.admin.DashboardSummaryVo;
import com.tongxin.smartmall.domain.bo.admin.DashboardTrendBo;
import com.tongxin.smartmall.domain.vo.admin.DashboardRevenueTrendVo;
import com.tongxin.smartmall.domain.vo.admin.DashboardTrendVo;

/**
 * @Description: 管理员大盘总览服务接口
 */
public interface AdminDashboardService {
    /**
     * 获取管理员端仪表盘大盘汇总数据
     */
    DashboardSummaryVo getDashboardSummary(DashboardSummaryBo bo);

    /**
     * 获取订单数量趋势图表数据
     */
    DashboardTrendVo getOrderTrend(DashboardTrendBo bo);

    /**
     * 获取用户增长趋势图表数据
     */
    DashboardTrendVo getUserTrend(DashboardTrendBo bo);

    /**
     * 获取营收趋势图表数据
     */
    DashboardRevenueTrendVo getRevenueTrend(DashboardTrendBo bo);

    /**
     * 获取分类销量占比图表数据
     */
    DashboardCategoryRatioVo getCategorySalesRatio(DashboardTrendBo bo);
}
