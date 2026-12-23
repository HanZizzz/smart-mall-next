package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: Role
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/1/26 14:27
 * @Description: 角色表
 */
@Data
@Entity
@Table(name = "role")
@NoArgsConstructor
@AllArgsConstructor
public class Role {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String roleName;

	@Column(nullable = false, unique = true)
	private String roleCode;

	private String description;
	private LocalDateTime createTime;
	private LocalDateTime updateTime;
}
