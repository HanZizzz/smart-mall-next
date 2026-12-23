package com.tongxin.smartmall.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @Title: RedisUtil
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils
 * @Date: 2026/1/24 16:59
 * @Description: Redis操作
 */
@Component
public class RedisUtil {

	@Autowired
	@Qualifier("defaultRedisTemplate")
	private RedisTemplate<String, Object> defaultRedisTemplate;

	@Autowired
	@Qualifier("userRedisTemplate")
	private RedisTemplate<String, Object> userRedisTemplate;

	@Autowired
	@Qualifier("captchaRedisTemplate")
	private RedisTemplate<String, Object> captchaRedisTemplate;

	@Autowired
	@Qualifier("configRedisTemplate")
	private RedisTemplate<String, Object> configRedisTemplate;

	@Autowired
	@Qualifier("logRedisTemplate")
	private RedisTemplate<String, Object> logRedisTemplate;

	@Autowired
	@Qualifier("businessRedisTemplate")
	private RedisTemplate<String, Object> businessRedisTemplate;

	@Autowired
	@Qualifier("authRedisTemplate")
	private RedisTemplate<String, Object> authRedisTemplate;

	@Autowired
	@Qualifier("chatRedisTemplate")
	private RedisTemplate<String, Object> chatRedisTemplate;

	// 分隔符，用于构建多层key结构
	public static final String KEY_SEPARATOR = ":";

	/**
	 * 根据类型获取对应的RedisTemplate
	 * @param redisType Redis类型枚举
	 * @return RedisTemplate
	 */
	private RedisTemplate<String, Object> getRedisTemplate(RedisType redisType) {
		return switch (redisType) {
			case USER -> userRedisTemplate;
			case CAPTCHA -> captchaRedisTemplate;
			case CONFIG -> configRedisTemplate;
			case LOG -> logRedisTemplate;
			case BUSINESS -> businessRedisTemplate;
			case AUTH -> authRedisTemplate;
			case CHAT -> chatRedisTemplate;
			default -> defaultRedisTemplate;
		};
	}

	/**
	 * 构建多层key
	 * @param keys key数组，按层级顺序排列
	 * @return 构建后的key字符串
	 */
	public static String buildKey(String... keys) {
		if (keys == null || keys.length == 0) {
			throw new IllegalArgumentException("Key数组不能为空");
		}
		return String.join(KEY_SEPARATOR, keys);
	}

	// ============================ String ============================ //

	/**
	 * 设置String类型的值
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param value 值
	 */
	public void set(RedisType redisType, String[] keys, Object value) {
		getRedisTemplate(redisType).opsForValue().set(buildKey(keys), value);
	}

	/**
	 * 设置String类型的值，并指定过期时间
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param value 值
	 * @param timeout 过期时间
	 * @param timeUnit 时间单位
	 */
	public void set(RedisType redisType, String[] keys, Object value, long timeout, TimeUnit timeUnit) {
		getRedisTemplate(redisType).opsForValue().set(buildKey(keys), value, timeout, timeUnit);
	}

	/**
	 * 获取String类型的值
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @return 值
	 */
	public Object get(RedisType redisType, String[] keys) {
		return getRedisTemplate(redisType).opsForValue().get(buildKey(keys));
	}

	/**
	 * 删除指定的key
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @return 是否删除成功
	 */
	public Boolean delete(RedisType redisType, String[] keys) {
		return getRedisTemplate(redisType).delete(buildKey(keys));
	}

	/**
	 * 批量删除指定的key
	 * @param redisType Redis类型
	 * @param keyPatterns key模式数组
	 * @return 删除的key数量
	 */
	public Long deletePattern(RedisType redisType, String... keyPatterns) {
		long count = 0;
		RedisTemplate<String, Object> template = getRedisTemplate(redisType);
		for (String pattern : keyPatterns) {
			Set<String> keys = template.keys(pattern);
			if (keys != null && !keys.isEmpty()) {
				count += template.delete(keys);
			}
		}
		return count;
	}

	/**
	 * 设置key的过期时间
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param timeout 过期时间
	 * @param timeUnit 时间单位
	 * @return 是否设置成功
	 */
	public Boolean expire(RedisType redisType, String[] keys, long timeout, TimeUnit timeUnit) {
		return getRedisTemplate(redisType).expire(buildKey(keys), timeout, timeUnit);
	}

	/**
	 * 获取key的过期时间
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @return 过期时间（秒），如果返回-1表示永不过期
	 */
	public Long getExpire(RedisType redisType, String[] keys) {
		return getRedisTemplate(redisType).getExpire(buildKey(keys), TimeUnit.SECONDS);
	}

	/**
	 * 判断key是否存在
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @return 是否存在
	 */
	public Boolean hasKey(RedisType redisType, String[] keys) {
		return getRedisTemplate(redisType).hasKey(buildKey(keys));
	}

	public Boolean setIfAbsent(RedisType redisType, String[] keys, Object value, long timeout, TimeUnit timeUnit) {
		return getRedisTemplate(redisType).opsForValue().setIfAbsent(buildKey(keys), value, timeout, timeUnit);
	}

	public Long increment(RedisType redisType, String[] keys, long delta) {
		return getRedisTemplate(redisType).opsForValue().increment(buildKey(keys), delta);
	}

	public RedisTemplate<String, Object> redisTemplate(RedisType redisType) {
		return getRedisTemplate(redisType);
	}

	// ============================ Hash ============================ //

	/**
	 * 设置Hash类型的值
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param hashKey hash键
	 * @param value 值
	 */
	public void hSet(RedisType redisType, String[] keys, String hashKey, Object value) {
		getRedisTemplate(redisType).opsForHash().put(buildKey(keys), hashKey, value);
	}

	/**
	 * 批量设置Hash类型的值
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param map 值映射
	 */
	public void hSetAll(RedisType redisType, String[] keys, Map<String, Object> map) {
		getRedisTemplate(redisType).opsForHash().putAll(buildKey(keys), map);
	}

	/**
	 * 获取Hash类型的值
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param hashKey hash键
	 * @return 值
	 */
	public Object hGet(RedisType redisType, String[] keys, String hashKey) {
		return getRedisTemplate(redisType).opsForHash().get(buildKey(keys), hashKey);
	}

	/**
	 * 获取Hash类型的所有值
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @return 值映射
	 */
	public Map<Object, Object> hGetAll(RedisType redisType, String[] keys) {
		return getRedisTemplate(redisType).opsForHash().entries(buildKey(keys));
	}

	/**
	 * 获取Hash类型的所有键
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @return 键集合
	 */
	public Set<Object> hKeys(RedisType redisType, String[] keys) {
		return getRedisTemplate(redisType).opsForHash().keys(buildKey(keys));
	}

	/**
	 * 获取Hash类型的所有值
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @return 值列表
	 */
	public List<Object> hValues(RedisType redisType, String[] keys) {
		return getRedisTemplate(redisType).opsForHash().values(buildKey(keys));
	}

	/**
	 * 删除Hash类型的指定键
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param hashKeys hash键数组
	 * @return 删除的数量
	 */
	public Long hDelete(RedisType redisType, String[] keys, Object... hashKeys) {
		return getRedisTemplate(redisType).opsForHash().delete(buildKey(keys), hashKeys);
	}

	/**
	 * 判断Hash类型中是否存在指定的键
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param hashKey hash键
	 * @return 是否存在
	 */
	public Boolean hHasKey(RedisType redisType, String[] keys, String hashKey) {
		return getRedisTemplate(redisType).opsForHash().hasKey(buildKey(keys), hashKey);
	}

	// ============================ List ============================ //

	/**
	 * 从List左侧添加元素
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param value 值
	 * @return List的长度
	 */
	public Long lLeftPush(RedisType redisType, String[] keys, Object value) {
		return getRedisTemplate(redisType).opsForList().leftPush(buildKey(keys), value);
	}

	/**
	 * 从List左侧批量添加元素
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param values 值集合
	 * @return List的长度
	 */
	public Long lLeftPushAll(RedisType redisType, String[] keys, Collection<Object> values) {
		return getRedisTemplate(redisType).opsForList().leftPushAll(buildKey(keys), values);
	}

	/**
	 * 从List右侧添加元素
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param value 值
	 * @return List的长度
	 */
	public Long lRightPush(RedisType redisType, String[] keys, Object value) {
		return getRedisTemplate(redisType).opsForList().rightPush(buildKey(keys), value);
	}

	/**
	 * 从List右侧批量添加元素
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param values 值集合
	 * @return List的长度
	 */
	public Long lRightPushAll(RedisType redisType, String[] keys, Collection<Object> values) {
		return getRedisTemplate(redisType).opsForList().rightPushAll(buildKey(keys), values);
	}

	/**
	 * 获取List指定范围内的元素
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param start 开始索引（包含）
	 * @param end 结束索引（包含）
	 * @return 元素列表
	 */
	public List<Object> lRange(RedisType redisType, String[] keys, long start, long end) {
		return getRedisTemplate(redisType).opsForList().range(buildKey(keys), start, end);
	}

	/**
	 * 获取List的长度
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @return List的长度
	 */
	public Long lSize(RedisType redisType, String[] keys) {
		return getRedisTemplate(redisType).opsForList().size(buildKey(keys));
	}

	/**
	 * 获取List指定索引位置的元素
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param index 索引
	 * @return 元素
	 */
	public Object lIndex(RedisType redisType, String[] keys, long index) {
		return getRedisTemplate(redisType).opsForList().index(buildKey(keys), index);
	}

	/**
	 * 删除List中指定数量的元素
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param count 删除数量
	 * @param value 值
	 * @return 删除的数量
	 */
	public Long lRemove(RedisType redisType, String[] keys, long count, Object value) {
		return getRedisTemplate(redisType).opsForList().remove(buildKey(keys), count, value);
	}

	// ============================ Set ============================ //

	/**
	 * 向Set中添加元素
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param values 值数组
	 * @return 添加的元素数量
	 */
	public Long sAdd(RedisType redisType, String[] keys, Object... values) {
		return getRedisTemplate(redisType).opsForSet().add(buildKey(keys), values);
	}

	/**
	 * 获取Set中的所有元素
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @return 元素集合
	 */
	public Set<Object> sMembers(RedisType redisType, String[] keys) {
		return getRedisTemplate(redisType).opsForSet().members(buildKey(keys));
	}

	/**
	 * 判断Set中是否包含指定元素
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param value 值
	 * @return 是否包含
	 */
	public Boolean sIsMember(RedisType redisType, String[] keys, Object value) {
		return getRedisTemplate(redisType).opsForSet().isMember(buildKey(keys), value);
	}

	/**
	 * 获取Set的大小
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @return Set的大小
	 */
	public Long sSize(RedisType redisType, String[] keys) {
		return getRedisTemplate(redisType).opsForSet().size(buildKey(keys));
	}

	/**
	 * 从Set中删除指定元素
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param values 值数组
	 * @return 删除的元素数量
	 */
	public Long sRemove(RedisType redisType, String[] keys, Object... values) {
		return getRedisTemplate(redisType).opsForSet().remove(buildKey(keys), values);
	}

	// ============================ ZSet ============================ //

	/**
	 * 向ZSet中添加元素
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param value 值
	 * @param score 分数
	 * @return 是否添加成功
	 */
	public Boolean zAdd(RedisType redisType, String[] keys, Object value, double score) {
		return getRedisTemplate(redisType).opsForZSet().add(buildKey(keys), value, score);
	}

	/**
	 * 获取ZSet中指定范围内的元素（按分数升序）
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param start 开始索引
	 * @param end 结束索引
	 * @return 元素集合
	 */
	public Set<Object> zRange(RedisType redisType, String[] keys, long start, long end) {
		return getRedisTemplate(redisType).opsForZSet().range(buildKey(keys), start, end);
	}

	/**
	 * 获取ZSet中指定分数范围内的元素（按分数升序）
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param min 最小分数
	 * @param max 最大分数
	 * @return 元素集合
	 */
	public Set<Object> zRangeByScore(RedisType redisType, String[] keys, double min, double max) {
		return getRedisTemplate(redisType).opsForZSet().rangeByScore(buildKey(keys), min, max);
	}

	/**
	 * 获取ZSet中指定元素的分数
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param value 值
	 * @return 分数
	 */
	public Double zScore(RedisType redisType, String[] keys, Object value) {
		return getRedisTemplate(redisType).opsForZSet().score(buildKey(keys), value);
	}

	/**
	 * 获取ZSet的大小
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @return ZSet的大小
	 */
	public Long zSize(RedisType redisType, String[] keys) {
		return getRedisTemplate(redisType).opsForZSet().size(buildKey(keys));
	}

	/**
	 * 从ZSet中删除指定元素
	 * @param redisType Redis类型
	 * @param keys key数组
	 * @param values 值数组
	 * @return 删除的元素数量
	 */
	public Long zRemove(RedisType redisType, String[] keys, Object... values) {
		return getRedisTemplate(redisType).opsForZSet().remove(buildKey(keys), values);
	}

	/**
	 * Redis类型枚举，用于切换不同的数据库
	 */
	public enum RedisType {
		DEFAULT,    // 默认数据库
		USER,       // 用户相关数据
		CAPTCHA,    // 验证码数据
		CONFIG,     // 系统配置
		LOG,        // 日志数据
		BUSINESS,   // 业务数据
        AUTH,       // 认证数据
		CHAT        // AI 客服缓存（FAQ / AI 回复 / 会话热数据）
	}
}
