package com.tongxin.smartmall.service.recommend.eval;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tongxin.smartmall.domain.entity.RecommendExposureLog;
import com.tongxin.smartmall.mapper.recommend.RecommendExposureLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * REC-04：推荐曝光异步落库
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendExposureService {

	private final RecommendExposureLogRepository exposureLogRepository;
	private final ObjectMapper objectMapper;

	@Async
	public void logExposureAsync(Long userId, String variant, String algorithm, List<Long> productIds) {
		if (userId == null || productIds == null || productIds.isEmpty()) {
			return;
		}
		try {
			RecommendExposureLog logEntity = new RecommendExposureLog();
			logEntity.setUserId(userId);
			logEntity.setVariant(variant);
			logEntity.setAlgorithm(algorithm);
			logEntity.setProductIds(objectMapper.writeValueAsString(productIds));
			logEntity.setCreatedTime(LocalDateTime.now());
			exposureLogRepository.save(logEntity);
		} catch (JsonProcessingException e) {
			log.warn("推荐曝光日志序列化失败 userId={}", userId, e);
		}
	}
}
