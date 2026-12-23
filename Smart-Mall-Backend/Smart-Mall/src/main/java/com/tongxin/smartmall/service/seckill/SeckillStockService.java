package com.tongxin.smartmall.service.seckill;

import com.tongxin.smartmall.domain.entity.Activity;
import com.tongxin.smartmall.utils.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeckillStockService {

	private static final DefaultRedisScript<Long> DEDUCT_SCRIPT = new DefaultRedisScript<>("""
			local stock = redis.call('GET', KEYS[1])
			if not stock then return -1 end
			stock = tonumber(stock)
			local qty = tonumber(ARGV[1])
			if stock < qty then return 0 end
			redis.call('DECRBY', KEYS[1], qty)
			return 1
			""", Long.class);

	private final RedisUtil redisUtil;

	public void warmStock(Activity activity) {
		if (activity == null || activity.getId() == null) {
			return;
		}
		int limit = activity.getStockLimit() != null ? activity.getStockLimit() : 0;
		if (limit <= 0) {
			return;
		}
		int sold = activity.getSoldCount() != null ? activity.getSoldCount() : 0;
		int remain = Math.max(limit - sold, 0);
		redisUtil.set(RedisUtil.RedisType.BUSINESS, stockKeys(activity.getId()), remain, 24, TimeUnit.HOURS);
		log.debug("秒杀库存预热 activityId={} remain={}", activity.getId(), remain);
	}

	public boolean tryDeduct(Long activityId, int quantity) {
		String key = redisUtil.buildKey(stockKeys(activityId));
		Long result = redisUtil.redisTemplate(RedisUtil.RedisType.BUSINESS)
				.execute(DEDUCT_SCRIPT, Collections.singletonList(key), quantity);
		if (result != null && result == -1L) {
			Activity stub = new Activity();
			stub.setId(activityId);
			return false;
		}
		return result != null && result == 1L;
	}

	public void restore(Long activityId, int quantity) {
		if (quantity <= 0) {
			return;
		}
		String[] keys = stockKeys(activityId);
		if (Boolean.TRUE.equals(redisUtil.hasKey(RedisUtil.RedisType.BUSINESS, keys))) {
			redisUtil.increment(RedisUtil.RedisType.BUSINESS, keys, quantity);
		}
	}

	public int getRemain(Long activityId) {
		Object val = redisUtil.get(RedisUtil.RedisType.BUSINESS, stockKeys(activityId));
		if (val == null) {
			return -1;
		}
		return Integer.parseInt(val.toString());
	}

	public boolean tryAcquireUserLimit(Long activityId, Long userId, int maxPerUser) {
		String[] keys = {"seckill", "limit", String.valueOf(activityId), String.valueOf(userId)};
		Object existing = redisUtil.get(RedisUtil.RedisType.BUSINESS, keys);
		if (existing == null) {
			redisUtil.set(RedisUtil.RedisType.BUSINESS, keys, 1, 2, TimeUnit.HOURS);
			return true;
		}
		int current = Integer.parseInt(existing.toString());
		if (current >= maxPerUser) {
			return false;
		}
		redisUtil.increment(RedisUtil.RedisType.BUSINESS, keys, 1);
		return true;
	}

	private String[] stockKeys(Long activityId) {
		return new String[]{"seckill", "stock", String.valueOf(activityId)};
	}
}
