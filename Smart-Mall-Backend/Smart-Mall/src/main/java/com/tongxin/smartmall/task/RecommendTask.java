package com.tongxin.smartmall.task;

import com.tongxin.smartmall.config.AsyncConfig;
import com.tongxin.smartmall.service.RecommendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * @Title: RecommendTask
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.task
 * @Date: 2026/3/6 14:00
 * @Description: 推荐系统定时任务
 */
@Slf4j
@Component
public class RecommendTask {

    @Autowired
    private RecommendService recommendService;

    /**
     * 每天凌晨2点计算商品相似度
     * 表达式含义：秒 分 时 日 月 周
     * 0 0 2 * * ? 表示每天凌晨2点执行
     */
    @Async(AsyncConfig.RECOMMEND_TASK_EXECUTOR)
    @Scheduled(cron = "0 0 2 * * ?")
    public void calculateItemSimilarityTask() {
        log.info("开始执行商品相似度计算任务...");
        try {
            recommendService.calculateItemSimilarity();
            recommendService.trainMatrixFactorizationModel();
            log.info("商品相似度计算任务执行完成");
        } catch (Exception e) {
            log.error("商品相似度计算任务执行失败", e);
        }
    }

    /**
     * 每小时更新热门商品
     * 表达式含义：秒 分 时 日 月 周
     * 0 0 * * * ? 表示每小时整点执行
     */
    @Async(AsyncConfig.RECOMMEND_TASK_EXECUTOR)
    @Scheduled(cron = "0 0 * * * ?")
    public void updateHotProductsTask() {
        log.info("开始执行热门商品更新任务...");
        try {
            recommendService.getHotProducts(20);
            log.info("热门商品更新任务执行完成");
        } catch (Exception e) {
            log.error("热门商品更新任务执行失败", e);
        }
    }
}
