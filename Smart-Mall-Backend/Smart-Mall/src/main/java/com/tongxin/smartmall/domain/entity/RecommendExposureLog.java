package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "recommend_exposure_log")
@NoArgsConstructor
@AllArgsConstructor
public class RecommendExposureLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(nullable = false, length = 16)
	private String variant;

	@Column(nullable = false, length = 32)
	private String algorithm;

	@Column(name = "product_ids", nullable = false, columnDefinition = "TEXT")
	private String productIds;

	@Column(name = "created_time", nullable = false)
	private LocalDateTime createdTime;
}
