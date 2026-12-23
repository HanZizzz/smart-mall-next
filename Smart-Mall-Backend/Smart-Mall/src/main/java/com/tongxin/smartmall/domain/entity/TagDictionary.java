package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: TagDictionary
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/1/26 15:30
 * @Description: 标签字典表
 */
@Data
@Entity
@Table(name = "tag_dictionary")
@NoArgsConstructor
@AllArgsConstructor
public class TagDictionary {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String tagType;   // "user" or "item"
	private String tagCode;
	private String tagName;
	private Byte tagLevel = 1;
	private Long parentTagId = 0L;
	private Byte status = 1;

	private LocalDateTime createTime;
	private LocalDateTime updateTime;
}
