package com.tongxin.smartmall.service.chat;

import com.tongxin.smartmall.domain.bo.chat.ChatSendBo;
import com.tongxin.smartmall.domain.vo.chat.ChatMessageItemVo;
import com.tongxin.smartmall.domain.vo.chat.ChatReplyVo;
import com.tongxin.smartmall.domain.vo.chat.ChatSessionVo;

import java.util.List;

public interface ChatService {

	ChatReplyVo sendMessage(ChatSendBo bo);

	List<ChatSessionVo> listMySessions(Long userId);

	List<ChatMessageItemVo> listMessages(Long chatId, Long userId);

	void closeSession(Long chatId, Long userId);
}
