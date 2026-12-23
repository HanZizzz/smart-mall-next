package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: Carousel
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/1/26 14:40
 * @Description: 轮播图表
 */
@Data
@Entity
@Table(name = "carousel")
@NoArgsConstructor
@AllArgsConstructor
public class Carousel {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String title;
	private String imageUrl;
	private String jumpUrl;
	private Integer sort = 0;
	private Byte status = 1;
	private LocalDateTime startTime;
	private LocalDateTime endTime;
	private String remark;

	private LocalDateTime createTime;
	private LocalDateTime updateTime;
}
