package com.tongxin.smartmall.domain.vo.chat;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ChatSessionVo {
	private Long id;
	private String topic;
	private Byte status;
	private LocalDateTime startedTime;
	private LocalDateTime updateTime;
}
