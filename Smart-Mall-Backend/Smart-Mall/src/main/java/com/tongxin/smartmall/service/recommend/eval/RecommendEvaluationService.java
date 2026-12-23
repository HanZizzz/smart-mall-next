package com.tongxin.smartmall.service.recommend.eval;

import com.tongxin.smartmall.domain.entity.UserItemInteraction;
import com.tongxin.smartmall.domain.vo.recommend.RecommendAbStatsVo;
import com.tongxin.smartmall.domain.vo.recommend.RecommendEvaluationReportVo;
import com.tongxin.smartmall.mapper.recommend.RecommendExposureLogRepository;
import com.tongxin.smartmall.mapper.recommend.UserItemInteractionRepository;
import com.tongxin.smartmall.service.RecommendService;
import com.tongxin.smartmall.service.recommend.ab.RecommendAbExperimentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * REC-04：离线 hold-out 评估 + 在线 A/B 曝光统计
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendEvaluationService {

	private static final int MIN_INTERACTIONS = 3;

	private final UserItemInteractionRepository interactionRepository;
	private final RecommendService recommendService;
	private final RecommendExposureLogRepository exposureLogRepository;
	private final RecommendAbExperimentService abExperimentService;

	public RecommendEvaluationReportVo evaluateOffline(int maxUsers, int topK) {
		int k = Math.max(1, topK);
		int limit = Math.max(1, maxUsers);

		Map<Long, List<UserItemInteraction>> byUser = interactionRepository.findAllValidInteractions().stream()
				.filter(i -> i.getUser() != null && i.getProduct() != null)
				.collect(Collectors.groupingBy(i -> i.getUser().getId()));

		List<Long> eligibleUsers = byUser.entrySet().stream()
				.filter(e -> e.getValue().size() >= MIN_INTERACTIONS)
				.sorted(Comparator.comparingInt((Map.Entry<Long, List<UserItemInteraction>> e) -> e.getValue().size()).reversed())
				.limit(limit)
				.map(Map.Entry::getKey)
				.toList();

		EvalAccumulator control = new EvalAccumulator("A/BLENDED");
		EvalAccumulator treatment = new EvalAccumulator("B/BLENDED_MF");

		for (Long userId : eligibleUsers) {
			List<UserItemInteraction> interactions = byUser.get(userId);
			UserItemInteraction holdout = interactions.stream()
					.max(Comparator.comparingInt(i -> i.getInteractionScore() == null ? 0 : i.getInteractionScore()))
					.orElse(null);
			if (holdout == null) {
				continue;
			}
			Long holdoutProductId = holdout.getProduct().getId();
			Set<Long> trainInteracted = interactions.stream()
					.map(i -> i.getProduct().getId())
					.filter(id -> !id.equals(holdoutProductId))
					.collect(Collectors.toSet());

			List<Long> controlRank = recommendService.rankForEvaluation(userId, k, trainInteracted, false);
			List<Long> treatmentRank = recommendService.rankForEvaluation(userId, k, trainInteracted, true);

			control.add(holdoutProductId, controlRank, k);
			treatment.add(holdoutProductId, treatmentRank, k);
		}

		int evaluated = eligibleUsers.size();
		RecommendEvaluationReportVo report = RecommendEvaluationReportVo.builder()
				.evaluatedUsers(evaluated)
				.topK(k)
				.control(control.toMetric())
				.treatment(treatment.toMetric())
				.summary(buildSummary(control, treatment, evaluated, k))
				.notes(List.of(
						"离线 hold-out：每个用户留 1 个最高分交互商品作测试集",
						"对照组不含 MF/向量；实验组含 MF/向量增强",
						"样本不足时指标仅供参考"))
				.build();
		log.info("离线评估完成：users={} topK={} controlHit={} treatmentHit={}",
				evaluated, k, control.toMetric().getHitRate(), treatment.toMetric().getHitRate());
		return report;
	}

	public RecommendAbStatsVo getAbStats(int windowDays) {
		int days = Math.max(1, windowDays);
		LocalDateTime since = LocalDateTime.now().minusDays(days);
		List<Object[]> rows = exposureLogRepository.countByVariantSince(since);

		Map<String, Long> counts = new HashMap<>();
		for (Object[] row : rows) {
			counts.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
		}

		List<RecommendAbStatsVo.VariantStatVo> variants = new ArrayList<>();
		for (String variant : List.of(RecommendAbExperimentService.VARIANT_CONTROL,
				RecommendAbExperimentService.VARIANT_TREATMENT)) {
			variants.add(RecommendAbStatsVo.VariantStatVo.builder()
					.variant(variant)
					.exposureCount(counts.getOrDefault(variant, 0L))
					.description(abExperimentService.variantDescription(variant))
					.build());
		}

		return RecommendAbStatsVo.builder()
				.windowDays(days)
				.variants(variants)
				.build();
	}

	private static String buildSummary(EvalAccumulator control, EvalAccumulator treatment, int users, int k) {
		if (users == 0) {
			return "无足够行为数据进行离线评估（每用户至少 " + MIN_INTERACTIONS + " 条交互）";
		}
		double delta = treatment.toMetric().getHitRate() - control.toMetric().getHitRate();
		String winner = delta > 0.01 ? "实验组(B)更优" : (delta < -0.01 ? "对照组(A)更优" : "两组接近");
		return String.format("评估用户 %d 人，Top-%d：HitRate 对照 %.2f%% vs 实验 %.2f%%，%s",
				users, k,
				control.toMetric().getHitRate() * 100,
				treatment.toMetric().getHitRate() * 100,
				winner);
	}

	private static final class EvalAccumulator {
		private final String label;
		private int total;
		private int hits;
		private double precisionSum;
		private double recallSum;

		private EvalAccumulator(String label) {
			this.label = label;
		}

		private void add(Long holdoutProductId, List<Long> ranked, int k) {
			total++;
			int rankIndex = ranked.indexOf(holdoutProductId);
			if (rankIndex >= 0 && rankIndex < k) {
				hits++;
				precisionSum += 1.0 / k;
				recallSum += 1.0;
			}
		}

		private RecommendEvaluationReportVo.MetricVo toMetric() {
			if (total == 0) {
				return RecommendEvaluationReportVo.MetricVo.builder()
						.label(label)
						.hitRate(0)
						.precisionAtK(0)
						.recallAtK(0)
						.build();
			}
			return RecommendEvaluationReportVo.MetricVo.builder()
					.label(label)
					.hitRate((double) hits / total)
					.precisionAtK(precisionSum / total)
					.recallAtK(recallSum / total)
					.build();
		}
	}
}
