package com.tongxin.smartmall.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: ProductCategories
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/1/26 15:17
 * @Description: 产品分类表
 */
@Data
@Entity
@Table(name = "product_categories")
@NoArgsConstructor
@AllArgsConstructor
public class ProductCategories {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String name;

	@Column(name = "parent_id")
	@TableField(insertStrategy = FieldStrategy.ALWAYS)
	private Long parentId;

	private Byte level = 1;
	private Integer sort = 0;
	private String icon;
	private Byte status = 1;

	private LocalDateTime createTime;
	private LocalDateTime updateTime;
}
