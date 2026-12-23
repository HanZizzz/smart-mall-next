package com.tongxin.smartmall.domain.bo.chat;

import lombok.Data;

/**
 * 发送客服消息 BO（userId 由 Controller 从 Token 写入）
 */
@Data
public class ChatSendBo {
	private Long chatId;
	private Long userId;
	private String content;
	private Long productId;
	private String orderNo;
}
