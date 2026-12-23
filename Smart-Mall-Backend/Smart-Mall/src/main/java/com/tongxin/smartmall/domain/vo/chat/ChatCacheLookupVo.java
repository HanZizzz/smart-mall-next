package com.tongxin.smartmall.domain.vo.chat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatCacheLookupVo {
	private ChatCacheHitType hitType;
	private String reply;
	private FaqCacheVo faq;
}
