package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: UserAddress
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/1/26 14:43
 * @Description: 用户地址表
 */
@Data
@Entity
@Table(name = "user_address")
@NoArgsConstructor
@AllArgsConstructor
public class UserAddress {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	private String recipient;
	private String phone;
	private String province;
	private String city;
	private String district;
	private String detailAddress;
	private Byte asDefault; // 0:非默认 1:默认

	private LocalDateTime createTime;
	private LocalDateTime updateTime;
}
