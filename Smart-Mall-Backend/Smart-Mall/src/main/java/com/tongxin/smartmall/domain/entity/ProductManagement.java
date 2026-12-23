package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: ProductManagement
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/2/4 19:56
 * @Description: 商品管理表
 */
@Data
@Entity
@Table(name = "product_management",
		uniqueConstraints = {@UniqueConstraint(columnNames = {"user_id", "product_id"})})
@NoArgsConstructor
@AllArgsConstructor
public class ProductManagement {
	/**
	 * 主键ID
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/**
	 * 关联用户ID（谁可以管理）
	 */
	@Column(name = "user_id", nullable = false)
	private Long userId;

	/**
	 * 关联商品ID（管理哪个商品）
	 */
	@Column(name = "product_id", nullable = false)
	private Long productId;

	/**
	 * 管理权限类型：1=全权限 2=仅编辑 3=仅查看 4=仅上下架
	 */
	@Column(name = "management_type", nullable = false)
	private Byte managementType;

	/**
	 * 权限状态：0=禁用 1=启用
	 */
	@Column(name = "status", nullable = false)
	private Byte status;

	/**
	 * 创建人ID（记录谁分配的权限）
	 */
	@Column(name = "create_by")
	private Long createBy;

	/**
	 * 权限创建时间（自动填充）
	 */
	@Column(name = "create_time", nullable = false)
	private LocalDateTime createTime;

	/**
	 * 权限更新时间（自动填充）
	 */
	@Column(name = "update_time", nullable = false)
	private LocalDateTime updateTime;

	/**
	 * 备注（如：临时分配、运营专属）
	 */
	@Column(name = "remark", length = 255)
	private String remark;

}
