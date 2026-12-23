package com.tongxin.smartmall.domain.vo.chat;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ChatMessageItemVo {
	private Long id;
	private Byte senderType;
	private String content;
	private LocalDateTime createTime;
}
