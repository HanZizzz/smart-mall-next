package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "logistics")
@NoArgsConstructor
@AllArgsConstructor
public class Logistics {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "order_no")
	private String orderNo;

	@Column(name = "carrier_code")
	private String carrierCode;

	@Column(name = "carrier_name")
	private String carrierName;

	@Column(name = "tracking_no")
	private String trackingNo;

	private Byte status = 0;

	@Column(name = "eta_date")
	private LocalDate etaDate;

	private LocalDateTime createTime;
	private LocalDateTime updateTime;
}
