package com.tongxin.smartmall.service;

import com.tongxin.smartmall.domain.bo.merchant.MerchantDashboardSummaryBo;
import com.tongxin.smartmall.domain.bo.merchant.RecentSalesBo;
import com.tongxin.smartmall.domain.bo.merchant.SalesByCategoryBo;
import com.tongxin.smartmall.domain.bo.merchant.SalesOverviewBo;
import com.tongxin.smartmall.domain.bo.merchant.TodoCountsBo;
import com.tongxin.smartmall.domain.bo.merchant.TopSellingProductsBo;
import com.tongxin.smartmall.domain.vo.merchant.RecentSaleVo;
import com.tongxin.smartmall.domain.vo.merchant.SalesByCategoryVo;
import com.tongxin.smartmall.domain.vo.merchant.SalesOverviewVo;
import com.tongxin.smartmall.domain.vo.merchant.MerchantDashboardSummaryVo;
import com.tongxin.smartmall.domain.vo.merchant.TodoCountsVo;
import com.tongxin.smartmall.domain.vo.merchant.TopSellingProductVo;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * @Title: MerchantDashboardService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/4/15
 * @Description: 商家仪表盘服务
 */
public interface MerchantDashboardService {

    /**
     * 查询商家仪表盘概览
     */
    MerchantDashboardSummaryVo getDashboardSummary(MerchantDashboardSummaryBo bo);

    /**
     * 查询商家销售总览图表
     */
    SalesOverviewVo getSalesOverview(SalesOverviewBo bo);

    /**
     * 查询商家分类销售占比
     */
    List<SalesByCategoryVo> getSalesByCategory(SalesByCategoryBo bo);

    /**
     * 查询商家待办统计
     */
    TodoCountsVo getTodoCounts(TodoCountsBo bo);

    /**
     * 查询商家热销商品排行（分页）
     */
    IPage<TopSellingProductVo> getTopSellingProducts(TopSellingProductsBo bo);

    /**
     * 查询商家最近成交流水（分页）
     */
    IPage<RecentSaleVo> getRecentSales(RecentSalesBo bo);
}
