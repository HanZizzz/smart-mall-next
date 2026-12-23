package com.tongxin.smartmall.domain.vo.chat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * FAQ 缓存值（Redis JSON）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FaqCacheVo {
	private String question;
	private String answer;
	private String faqCode;
}
