package com.tongxin.smartmall.service.chat;

import com.tongxin.smartmall.domain.vo.chat.ChatReplyVo;

/**
 * WebSocket 流式推送回调（在独立线程中调用，需线程安全发送 WS 帧）
 */
public interface ChatStreamEmitter {

	void onDelta(String chunk);

	void onDone(ChatReplyVo reply);

	void onError(String message);
}
