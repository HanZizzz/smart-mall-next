package com.tongxin.smartmall.service.recommend.ab;

import com.tongxin.smartmall.config.RecommendCacheProperties;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecommendAbExperimentServiceTest {

	@Test
	void assignVariant_stableForSameUser() {
		RecommendCacheProperties properties = new RecommendCacheProperties();
		properties.getAb().setEnabled(true);
		properties.getAb().setTreatmentPercent(50);
		RecommendAbExperimentService service = new RecommendAbExperimentService(properties);

		String v1 = service.assignVariant(10001L);
		String v2 = service.assignVariant(10001L);
		assertEquals(v1, v2);
	}

	@Test
	void useMfEnhancement_onlyForTreatmentWhenAbEnabled() {
		RecommendCacheProperties properties = new RecommendCacheProperties();
		properties.getAb().setEnabled(true);
		properties.getMf().setEnabled(true);
		RecommendAbExperimentService service = new RecommendAbExperimentService(properties);

		assertFalse(service.useMfEnhancement(RecommendAbExperimentService.VARIANT_CONTROL));
		assertTrue(service.useMfEnhancement(RecommendAbExperimentService.VARIANT_TREATMENT));
	}
}
