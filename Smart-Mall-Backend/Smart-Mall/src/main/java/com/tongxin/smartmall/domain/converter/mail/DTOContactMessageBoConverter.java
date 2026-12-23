package com.tongxin.smartmall.domain.converter.mail;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.mail.ContactMessageBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.mail.ContactMessageDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOContactMessageBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.mail
 * @Date: 2026/4/20
 * @Description: 联系留言DTO/BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOContactMessageBoConverter {

    DTOContactMessageBoConverter instance = Mappers.getMapper(DTOContactMessageBoConverter.class);

    ContactMessageBo dtoToBo(ContactMessageDTO dto);

    @Mapping(target = Field.Bo.IP, source = Field.Bo.IP)
    ContactMessageBo dtoToBo(ContactMessageDTO dto, String ip);

    ContactMessageDTO boToDto(ContactMessageBo bo);
}
