package com.tongxin.smartmall.utils.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.lettuce.core.api.StatefulConnection;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettucePoolingClientConfiguration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

/**
 * @Title: RedisConfig
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils.config
 * @Date: 2026/1/24 19:46
 * @Description: Redis配置类
 */
@Configuration
public class RedisConfig {
	@Value("${spring.data.redis.host}")
	private String host;

	@Value("${spring.data.redis.port}")
	private int port;

	@Value("${spring.data.redis.password}")
	private String password;

	@Value("${spring.data.redis.timeout}")
	private Duration timeout;

	// Redis连接池配置
	@Value("${spring.data.redis.lettuce.pool.max-active}")
	private int maxActive;

	@Value("${spring.data.redis.lettuce.pool.max-wait}")
	private Duration maxWait;

	@Value("${spring.data.redis.lettuce.pool.max-idle}")
	private int maxIdle;

	@Value("${spring.data.redis.lettuce.pool.min-idle}")
	private int minIdle;

	// Redis数据库索引配置
	@Value("${redis.databases.user}")
	private int userDatabase;

	@Value("${redis.databases.captcha}")
	private int captchaDatabase;

	@Value("${redis.databases.config}")
	private int configDatabase;

	@Value("${redis.databases.log}")
	private int logDatabase;

	@Value("${redis.databases.business}")
	private int businessDatabase;

	@Value("${redis.databases.auth}")
	private int authDatabase;

	@Value("${redis.databases.chat}")
	private int chatDatabase;

	/**
	 * 创建默认的Redis连接工厂
	 * @return RedisConnectionFactory
	 */
	@Bean
	public RedisConnectionFactory redisConnectionFactory() {
		return createConnectionFactoryWithDatabase(0);
	}

	/**
	 * 创建默认的RedisTemplate（使用0号数据库）
	 * @param redisConnectionFactory Redis连接工厂
	 * @return RedisTemplate
	 */
	@Bean
	public RedisTemplate<String, Object> defaultRedisTemplate(RedisConnectionFactory redisConnectionFactory) {
		return createRedisTemplate(redisConnectionFactory, 0);
	}

	/**
	 * 创建用户数据专用的RedisTemplate（使用1号数据库）
	 * @return RedisTemplate
	 */
	@Bean
	public RedisTemplate<String, Object> userRedisTemplate() {
		LettuceConnectionFactory factory = createConnectionFactoryWithDatabase(userDatabase);
		return createRedisTemplate(factory, userDatabase);
	}

	/**
	 * 创建验证码专用的RedisTemplate（使用2号数据库）
	 * @return RedisTemplate
	 */
	@Bean
	public RedisTemplate<String, Object> captchaRedisTemplate() {
		LettuceConnectionFactory factory = createConnectionFactoryWithDatabase(captchaDatabase);
		return createRedisTemplate(factory, captchaDatabase);
	}

	/**
	 * 创建系统配置专用的RedisTemplate（使用3号数据库）
	 * @return RedisTemplate
	 */
	@Bean
	public RedisTemplate<String, Object> configRedisTemplate() {
		LettuceConnectionFactory factory = createConnectionFactoryWithDatabase(configDatabase);
		return createRedisTemplate(factory, configDatabase);
	}

	/**
	 * 创建日志数据专用的RedisTemplate（使用4号数据库）
	 * @return RedisTemplate
	 */
	@Bean
	public RedisTemplate<String, Object> logRedisTemplate() {
		LettuceConnectionFactory factory = createConnectionFactoryWithDatabase(logDatabase);
		return createRedisTemplate(factory, logDatabase);
	}

	/**
	 * 创建业务数据专用的RedisTemplate（使用5号数据库）
	 * @return RedisTemplate
	 */
	@Bean
	public RedisTemplate<String, Object> businessRedisTemplate() {
		LettuceConnectionFactory factory = createConnectionFactoryWithDatabase(businessDatabase);
		return createRedisTemplate(factory, businessDatabase);
	}

	/**
	 * 创建认证数据专用的RedisTemplate（使用5号数据库）
	 * @return RedisTemplate
	 */
	@Bean
	public RedisTemplate<String, Object> authRedisTemplate() {
		LettuceConnectionFactory factory = createConnectionFactoryWithDatabase(authDatabase);
		return createRedisTemplate(factory, authDatabase);
	}

	/**
	 * AI 客服缓存专用 RedisTemplate
	 */
	@Bean
	public RedisTemplate<String, Object> chatRedisTemplate() {
		LettuceConnectionFactory factory = createConnectionFactoryWithDatabase(chatDatabase);
		return createRedisTemplate(factory, chatDatabase);
	}

	/**
	 * 创建指定数据库的Redis连接工厂
	 * @param database 数据库索引
	 * @return LettuceConnectionFactory
	 */
	private LettuceConnectionFactory createConnectionFactoryWithDatabase(int database) {
		// 配置Redis服务器连接
		RedisStandaloneConfiguration standaloneConfig = new RedisStandaloneConfiguration();
		standaloneConfig.setHostName(host);
		standaloneConfig.setPort(port);
		if (!password.isEmpty()) {
			standaloneConfig.setPassword(password);
		}
		standaloneConfig.setDatabase(database);

		// 配置连接池
		GenericObjectPoolConfig<StatefulConnection<?, ?>> poolConfig = new GenericObjectPoolConfig<>();
		poolConfig.setMaxTotal(maxActive);
		poolConfig.setMaxWait(maxWait);
		poolConfig.setMaxIdle(maxIdle);
		poolConfig.setMinIdle(minIdle);

		// 配置客户端
		LettuceClientConfiguration clientConfig = LettucePoolingClientConfiguration.builder()
				.commandTimeout(timeout)
				.shutdownTimeout(Duration.ZERO)
				.poolConfig(poolConfig)
				.build();

		// 创建连接工厂
		LettuceConnectionFactory factory = new LettuceConnectionFactory(standaloneConfig, clientConfig);
		factory.afterPropertiesSet();
		return factory;
	}

	/**
	 * 创建RedisTemplate并配置序列化器
	 * @param connectionFactory Redis连接工厂
	 * @param database 数据库索引
	 * @return RedisTemplate
	 */
	private RedisTemplate<String, Object> createRedisTemplate(RedisConnectionFactory connectionFactory, int database) {
		RedisTemplate<String, Object> template = new RedisTemplate<>();
		template.setConnectionFactory(connectionFactory);

		GenericJackson2JsonRedisSerializer jsonSerializer = createJsonRedisSerializer();

		// 使用StringRedisSerializer来序列化和反序列化redis的key值
		template.setKeySerializer(new StringRedisSerializer());
		template.setValueSerializer(jsonSerializer);

		// Hash的key也采用StringRedisSerializer的序列化方式
		template.setHashKeySerializer(new StringRedisSerializer());
		template.setHashValueSerializer(jsonSerializer);

		template.afterPropertiesSet();
		return template;
	}

	/**
	 * Redis JSON 序列化：支持 LocalDateTime 等 Java 8 时间类型，并保留类型信息以便反序列化 VO。
	 */
	private GenericJackson2JsonRedisSerializer createJsonRedisSerializer() {
		ObjectMapper mapper = new ObjectMapper();
		mapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
		mapper.activateDefaultTyping(
				LaissezFaireSubTypeValidator.instance,
				ObjectMapper.DefaultTyping.NON_FINAL,
				JsonTypeInfo.As.PROPERTY
		);
		mapper.registerModule(new JavaTimeModule());
		mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
		return new GenericJackson2JsonRedisSerializer(mapper);
	}
}
