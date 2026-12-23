package com.tongxin.smartmall.config;

import com.tongxin.smartmall.service.seckill.SeckillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SeckillScheduledJobs {

	private final SeckillService seckillService;

	/** 释放 15 分钟未支付的秒杀占位 */
	@Scheduled(fixedDelayString = "${smart-mall.seckill.release-interval-ms:60000}")
	public void releaseExpiredSeckillOrders() {
		seckillService.releaseExpiredOrders();
	}

	/** 活动开始前预热 Redis 库存 */
	@Scheduled(fixedDelayString = "${smart-mall.seckill.warm-interval-ms:300000}")
	public void warmSeckillStock() {
		seckillService.warmUpcomingActivities();
	}
}
