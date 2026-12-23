package com.tongxin.smartmall.service.recommend.embedding;

import com.tongxin.smartmall.mapper.productMapper.ProductMapper;
import com.tongxin.smartmall.mapper.productMapper.ProductTagMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * REC-02：基于商品标签的轻量向量召回
 */
@Slf4j
@Service
public class ProductEmbeddingRecallService {

	private static final int EMBEDDING_DIM = 64;

	@Resource
	private ProductMapper productMapper;
	@Resource
	private ProductTagMapper productTagMapper;

	private volatile Map<Long, Map<Integer, Double>> productEmbeddings = Map.of();
	private final AtomicBoolean built = new AtomicBoolean(false);

	public void rebuildIndex() {
		List<Long> productIds = productMapper.selectAllProductIds();
		Map<Long, Map<Integer, Double>> next = new HashMap<>();
		for (Long productId : productIds) {
			Set<Long> tagIds = productTagMapper.selectTagIdsByProductId(productId);
			if (tagIds == null || tagIds.isEmpty()) {
				continue;
			}
			Map<Integer, Double> vector = new HashMap<>();
			double norm = 1.0 / Math.sqrt(tagIds.size());
			for (Long tagId : tagIds) {
				int bucket = (int) (Math.floorMod(tagId, EMBEDDING_DIM));
				vector.merge(bucket, norm, Double::sum);
			}
			next.put(productId, vector);
		}
		productEmbeddings = next;
		built.set(true);
		log.info("商品标签向量索引构建完成，商品数={}", next.size());
	}

	public Map<Long, Double> scoreForUser(Long userId, Set<Long> interacted, Set<Long> candidates) {
		ensureBuilt();
		if (interacted == null || interacted.isEmpty() || candidates == null || candidates.isEmpty()) {
			return Map.of();
		}

		Map<Integer, Double> userVector = new HashMap<>();
		int used = 0;
		for (Long productId : interacted) {
			Map<Integer, Double> itemVec = productEmbeddings.get(productId);
			if (itemVec == null || itemVec.isEmpty()) {
				continue;
			}
			for (Map.Entry<Integer, Double> entry : itemVec.entrySet()) {
				userVector.merge(entry.getKey(), entry.getValue(), Double::sum);
			}
			used++;
		}
		if (used == 0) {
			return Map.of();
		}
		for (Integer key : new HashSet<>(userVector.keySet())) {
			userVector.put(key, userVector.get(key) / used);
		}

		Map<Long, Double> scores = new HashMap<>();
		for (Long candidateId : candidates) {
			if (interacted.contains(candidateId)) {
				continue;
			}
			Map<Integer, Double> itemVec = productEmbeddings.get(candidateId);
			if (itemVec == null || itemVec.isEmpty()) {
				continue;
			}
			double sim = sparseCosine(userVector, itemVec);
			if (sim > 0) {
				scores.put(candidateId, sim);
			}
		}
		return scores;
	}

	private void ensureBuilt() {
		if (!built.get() || productEmbeddings.isEmpty()) {
			rebuildIndex();
		}
	}

	private static double sparseCosine(Map<Integer, Double> a, Map<Integer, Double> b) {
		double dot = 0;
		double normA = 0;
		double normB = 0;
		for (Double v : a.values()) {
			normA += v * v;
		}
		for (Double v : b.values()) {
			normB += v * v;
		}
		for (Map.Entry<Integer, Double> entry : a.entrySet()) {
			Double bv = b.get(entry.getKey());
			if (bv != null) {
				dot += entry.getValue() * bv;
			}
		}
		if (normA <= 0 || normB <= 0) {
			return 0;
		}
		return dot / (Math.sqrt(normA) * Math.sqrt(normB));
	}
}
