package com.tongxin.smartmall.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 推荐系统配置（REC-01～04）
 */
@Data
@Component
@ConfigurationProperties(prefix = "smart-mall.recommend")
public class RecommendCacheProperties {

	private Cache cache = new Cache();
	private Blend blend = new Blend();
	private Mf mf = new Mf();
	private Ab ab = new Ab();

	@Data
	public static class Cache {
		private boolean enabled = true;
		private int personalizedTtlMinutes = 30;
		private int hotTtlMinutes = 60;
		private String algorithmVersion = "v3";
	}

	@Data
	public static class Blend {
		private double itemCfWeight = 0.35;
		private double userCfWeight = 0.25;
		private double profileWeight = 0.15;
		private double mfWeight = 0.15;
		private double embeddingWeight = 0.10;
	}

	@Data
	public static class Mf {
		private boolean enabled = true;
		private int latentDim = 16;
		private int epochs = 25;
		private double learningRate = 0.008;
		private double regularization = 0.02;
		private long seed = 42L;
		private int modelTtlHours = 24;
		private int candidateLimit = 300;
	}

	@Data
	public static class Ab {
		private boolean enabled = true;
		/** 实验组 B 流量占比 0-100 */
		private int treatmentPercent = 50;
	}
}
