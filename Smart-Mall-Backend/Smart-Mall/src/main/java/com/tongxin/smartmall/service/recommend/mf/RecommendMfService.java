package com.tongxin.smartmall.service.recommend.mf;

import com.tongxin.smartmall.config.RecommendCacheProperties;
import com.tongxin.smartmall.domain.vo.recommend.MfModelVo;
import com.tongxin.smartmall.utils.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * REC-02：矩阵分解模型训练、缓存与打分
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendMfService {

	private static final String MF_KEY_SCENE = "mf";
	private static final String MF_KEY_MODEL = "model";

	private final RedisUtil redisUtil;
	private final RecommendCacheProperties properties;

	private final AtomicReference<MfModelVo> memoryModel = new AtomicReference<>();

	public void trainAndStore(Map<Long, Map<Long, Double>> ratings) {
		if (ratings == null || ratings.isEmpty()) {
			log.warn("矩阵分解训练跳过：评分矩阵为空");
			return;
		}

		RecommendCacheProperties.Mf mf = properties.getMf();
		MfModelVo model = MatrixFactorizationEngine.train(ratings,
				new MatrixFactorizationEngine.TrainConfig(
						mf.getLatentDim(),
						mf.getEpochs(),
						mf.getLearningRate(),
						mf.getRegularization(),
						mf.getSeed()));
		if (model == null) {
			return;
		}

		model.setVersion(properties.getCache().getAlgorithmVersion());
		memoryModel.set(model);
		String[] keys = mfKeyParts();
		redisUtil.set(RedisUtil.RedisType.BUSINESS, keys, model, mf.getModelTtlHours(), TimeUnit.HOURS);
		log.info("矩阵分解训练完成：样本={}，维度={}，版本={}",
				model.getSampleCount(), model.getLatentDim(), model.getVersion());
	}

	public boolean isReady() {
		return getModel().isPresent();
	}

	public Optional<MfModelVo> getModel() {
		MfModelVo local = memoryModel.get();
		if (local != null) {
			return Optional.of(local);
		}
		Object cached = redisUtil.get(RedisUtil.RedisType.BUSINESS, mfKeyParts());
		if (cached instanceof MfModelVo model) {
			memoryModel.set(model);
			return Optional.of(model);
		}
		return Optional.empty();
	}

	public Map<Long, Double> scoreUser(Long userId, Set<Long> candidateIds) {
		Optional<MfModelVo> model = getModel();
		if (model.isEmpty() || userId == null || candidateIds == null || candidateIds.isEmpty()) {
			return Map.of();
		}
		return MatrixFactorizationEngine.scoreCandidates(model.get(), userId, candidateIds);
	}

	private String[] mfKeyParts() {
		return new String[]{"recommend", MF_KEY_SCENE, properties.getCache().getAlgorithmVersion(), MF_KEY_MODEL};
	}
}
