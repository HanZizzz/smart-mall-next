package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "logistics_trace")
@NoArgsConstructor
@AllArgsConstructor
public class LogisticsTrace {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "logistics_id")
	private Long logisticsId;

	@Column(name = "trace_time")
	private LocalDateTime traceTime;

	private String location;
	private String description;
	private LocalDateTime createTime;
}
