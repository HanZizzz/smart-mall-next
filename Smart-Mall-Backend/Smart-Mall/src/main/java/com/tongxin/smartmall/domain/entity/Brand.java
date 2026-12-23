package com.tongxin.smartmall.domain.entity;

import com.tongxin.smartmall.common.constants.BrandConstant;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "brand")
@NoArgsConstructor
@AllArgsConstructor
public class Brand {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "brand_code", nullable = false, length = 50)
	private String brandCode;

	@Column(nullable = false, length = 100)
	private String name;

	private String logo;
	private String description;

	@Column(nullable = false)
	private Integer sort = 0;

	@Column(nullable = false)
	private Byte status = BrandConstant.ENABLED;

	@Column(name = "create_time")
	private LocalDateTime createTime;

	@Column(name = "update_time")
	private LocalDateTime updateTime;

	@PrePersist
	public void prePersist() {
		LocalDateTime now = LocalDateTime.now();
		this.createTime = now;
		this.updateTime = now;
	}

	@PreUpdate
	public void preUpdate() {
		this.updateTime = LocalDateTime.now();
	}
}
