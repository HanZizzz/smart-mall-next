package com.tongxin.smartmall.domain.vo.chat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 会话热数据 List 元素（Redis）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatSessionMessageVo {
	private Byte senderType;
	private String content;
	private LocalDateTime createTime;
}
