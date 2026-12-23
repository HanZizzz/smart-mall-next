package com.tongxin.smartmall.service.recommend.mf;

import com.tongxin.smartmall.domain.vo.recommend.MfModelVo;
import lombok.experimental.UtilityClass;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * 轻量矩阵分解（SGD + L2），REC-02
 */
@UtilityClass
public class MatrixFactorizationEngine {

	public record TrainConfig(int latentDim, int epochs, double learningRate, double regularization, long seed) {
	}

	private record Sample(long userId, long itemId, double rating) {
	}

	public static MfModelVo train(Map<Long, Map<Long, Double>> ratings, TrainConfig config) {
		if (ratings == null || ratings.isEmpty()) {
			return null;
		}

		int dim = Math.max(4, config.latentDim());
		Random random = new Random(config.seed());

		Map<Long, Double> userBiases = new HashMap<>();
		Map<Long, Double> itemBiases = new HashMap<>();
		Map<Long, double[]> userFactors = new HashMap<>();
		Map<Long, double[]> itemFactors = new HashMap<>();

		List<Sample> samples = new ArrayList<>();
		double sum = 0;
		for (Map.Entry<Long, Map<Long, Double>> userEntry : ratings.entrySet()) {
			long userId = userEntry.getKey();
			userBiases.putIfAbsent(userId, 0.0);
			userFactors.putIfAbsent(userId, randomVector(random, dim, 0.1));
			for (Map.Entry<Long, Double> itemEntry : userEntry.getValue().entrySet()) {
				long itemId = itemEntry.getKey();
				double rating = itemEntry.getValue();
				itemBiases.putIfAbsent(itemId, 0.0);
				itemFactors.putIfAbsent(itemId, randomVector(random, dim, 0.1));
				samples.add(new Sample(userId, itemId, rating));
				sum += rating;
			}
		}

		if (samples.isEmpty()) {
			return null;
		}

		double globalBias = sum / samples.size();
		double lr = config.learningRate();
		double reg = config.regularization();

		for (int epoch = 0; epoch < config.epochs(); epoch++) {
			Collections.shuffle(samples, random);
			for (Sample sample : samples) {
				double pred = predictInternal(globalBias, userBiases, itemBiases, userFactors, itemFactors,
						sample.userId(), sample.itemId(), dim);
				double err = sample.rating() - pred;

				globalBias += lr * err;

				double ub = userBiases.getOrDefault(sample.userId(), 0.0);
				userBiases.put(sample.userId(), ub + lr * (err - reg * ub));

				double ib = itemBiases.getOrDefault(sample.itemId(), 0.0);
				itemBiases.put(sample.itemId(), ib + lr * (err - reg * ib));

				double[] uf = userFactors.get(sample.userId());
				double[] itemF = itemFactors.get(sample.itemId());
				for (int f = 0; f < dim; f++) {
					double puf = uf[f];
					double pif = itemF[f];
					uf[f] += lr * (err * pif - reg * puf);
					itemF[f] += lr * (err * puf - reg * pif);
				}
			}
		}

		return MfModelVo.builder()
				.latentDim(dim)
				.globalBias(globalBias)
				.userBiases(userBiases)
				.itemBiases(itemBiases)
				.userFactors(userFactors)
				.itemFactors(itemFactors)
				.trainedAt(LocalDateTime.now())
				.sampleCount(samples.size())
				.build();
	}

	public static double predict(MfModelVo model, Long userId, Long itemId) {
		if (model == null || userId == null || itemId == null) {
			return 0;
		}
		return predictInternal(model.getGlobalBias(), model.getUserBiases(), model.getItemBiases(),
				model.getUserFactors(), model.getItemFactors(), userId, itemId, model.getLatentDim());
	}

	public static Map<Long, Double> scoreCandidates(MfModelVo model, Long userId, Set<Long> candidateIds) {
		Map<Long, Double> scores = new HashMap<>();
		if (model == null || userId == null || candidateIds == null) {
			return scores;
		}
		for (Long itemId : candidateIds) {
			scores.put(itemId, predict(model, userId, itemId));
		}
		return scores;
	}

	private static double predictInternal(double globalBias,
	                                    Map<Long, Double> userBiases,
	                                    Map<Long, Double> itemBiases,
	                                    Map<Long, double[]> userFactors,
	                                    Map<Long, double[]> itemFactors,
	                                    long userId,
	                                    long itemId,
	                                    int dim) {
		double score = globalBias
				+ userBiases.getOrDefault(userId, 0.0)
				+ itemBiases.getOrDefault(itemId, 0.0);
		double[] uf = userFactors.get(userId);
		double[] itemF = itemFactors.get(itemId);
		if (uf != null && itemF != null) {
			for (int f = 0; f < dim; f++) {
				score += uf[f] * itemF[f];
			}
		}
		return score;
	}

	private static double[] randomVector(Random random, int dim, double scale) {
		double[] vector = new double[dim];
		for (int i = 0; i < dim; i++) {
			vector[i] = (random.nextDouble() - 0.5) * scale;
		}
		return vector;
	}
}
