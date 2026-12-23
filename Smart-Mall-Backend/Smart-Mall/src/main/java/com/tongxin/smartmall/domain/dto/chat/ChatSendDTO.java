package com.tongxin.smartmall.domain.dto.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChatSendDTO {
	private Long chatId;
	@NotBlank(message = "消息内容不能为空")
	@Size(max = 4000, message = "消息过长")
	private String content;
	private Long productId;
	private String orderNo;
}
