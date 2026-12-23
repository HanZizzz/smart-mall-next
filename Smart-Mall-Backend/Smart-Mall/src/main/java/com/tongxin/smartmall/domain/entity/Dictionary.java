package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: Dictionary
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/1/26 14:28
 * @Description: 字典表
 */
@Data
@Entity
@Table(name = "dictionary")
@NoArgsConstructor
@AllArgsConstructor
public class Dictionary {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String dictType;
	private String dictCode;
	private String dictName;
	private Integer sort = 0;
	private Byte status = 1;
	private String remark;

	private LocalDateTime createTime;
	private LocalDateTime updateTime;
}
