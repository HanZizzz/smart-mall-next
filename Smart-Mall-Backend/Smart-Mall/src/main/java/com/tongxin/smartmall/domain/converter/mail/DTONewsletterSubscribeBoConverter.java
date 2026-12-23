package com.tongxin.smartmall.domain.converter.mail;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.mail.NewsletterSubscribeBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.mail.NewsletterSubscribeDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTONewsletterSubscribeBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.mail
 * @Date: 2026/4/20
 * @Description: 邮件订阅DTO/BO转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTONewsletterSubscribeBoConverter {

	DTONewsletterSubscribeBoConverter instance = Mappers.getMapper(DTONewsletterSubscribeBoConverter.class);

	NewsletterSubscribeBo dtoToBo(NewsletterSubscribeDTO dto);

	@Mapping(target = Field.Bo.IP, source = Field.Bo.IP)
	NewsletterSubscribeBo dtoToBo(NewsletterSubscribeDTO dto, String ip);

	NewsletterSubscribeDTO boToDto(NewsletterSubscribeBo bo);
}
