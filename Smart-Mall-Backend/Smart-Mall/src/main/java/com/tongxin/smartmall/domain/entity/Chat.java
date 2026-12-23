package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: Chat
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/1/26 15:25
 * @Description: 客服对话表
 */
@Data
@Entity
@Table(name = "chat")
@NoArgsConstructor
@AllArgsConstructor
public class Chat {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	private Long staffId; // 客服ID，AI时为 null
	private String topic;
	private Byte status = 1; // 0-4

	private LocalDateTime startedTime;
	private LocalDateTime endedTime;
	private LocalDateTime updateTime;
}
