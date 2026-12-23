package com.tongxin.smartmall.domain.converter.order;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.order.UserConfirmReceiptBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.order.UserConfirmReceiptDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOUserConfirmReceiptConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.order
 * @Date: 2026/4/10 17:20
 * @Description: 用户确认收货转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOUserConfirmReceiptConverter {

	DTOUserConfirmReceiptConverter instance =
			Mappers.getMapper(DTOUserConfirmReceiptConverter.class);


	@Mapping(target = Field.Bo.USER_ID, ignore = true)
	@Mapping(target = Field.Bo.IP, ignore = true)
	UserConfirmReceiptBo dtoToBo(UserConfirmReceiptDTO dto);
}
