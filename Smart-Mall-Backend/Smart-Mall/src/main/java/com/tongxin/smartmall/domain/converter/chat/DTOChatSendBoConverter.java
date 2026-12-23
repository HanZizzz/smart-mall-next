package com.tongxin.smartmall.domain.converter.chat;

import com.tongxin.smartmall.domain.bo.chat.ChatSendBo;
import com.tongxin.smartmall.domain.dto.chat.ChatSendDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface DTOChatSendBoConverter {

	DTOChatSendBoConverter instance = Mappers.getMapper(DTOChatSendBoConverter.class);

	@Mapping(target = "userId", source = "userId")
	ChatSendBo dtoToBo(ChatSendDTO dto, Long userId);
}
