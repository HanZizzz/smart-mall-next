package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: ChatMessage
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/1/26 15:26
 * @Description: 对话记录表
 */
@Data
@Entity
@Table(name = "chat_message")
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "chat_id", nullable = false)
	private Chat chat;

	private Byte senderType; // 0:用户 1:AI 2:人工
	private Long senderId;   // 用户ID/客服ID，AI填0
	private Byte msgType;    // 0:文本 1:图片 2:文件
	@Column(columnDefinition = "TEXT")
	private String content;
	private String attachment;
	private Byte readStatus = 0; // 0:未读 1:已读

	private LocalDateTime createTime;
}
