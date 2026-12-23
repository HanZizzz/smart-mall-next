package com.tongxin.smartmall.service.recommend.mf;

import com.tongxin.smartmall.domain.vo.recommend.MfModelVo;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatrixFactorizationEngineTest {

	@Test
	void train_predictsKnownRatingsReasonablyWell() {
		Map<Long, Map<Long, Double>> ratings = Map.of(
				1L, Map.of(101L, 5.0, 102L, 3.0),
				2L, Map.of(101L, 4.0, 103L, 5.0),
				3L, Map.of(102L, 4.0, 103L, 2.0, 104L, 5.0)
		);

		MfModelVo model = MatrixFactorizationEngine.train(ratings,
				new MatrixFactorizationEngine.TrainConfig(8, 40, 0.01, 0.01, 1L));
		assertNotNull(model);

		double pred = MatrixFactorizationEngine.predict(model, 1L, 101L);
		assertTrue(pred > 2.0, "predicted score should be positive for known pair");
	}
}
