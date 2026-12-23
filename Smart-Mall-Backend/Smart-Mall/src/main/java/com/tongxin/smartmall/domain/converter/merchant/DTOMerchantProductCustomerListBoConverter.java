package com.tongxin.smartmall.domain.converter.merchant;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.merchant.MerchantProductCustomerListBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.merchant.MerchantProductCustomerListDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOMerchantProductCustomerListBoConverter {
	DTOMerchantProductCustomerListBoConverter instance =
			Mappers.getMapper(DTOMerchantProductCustomerListBoConverter.class);

	@Mapping(target = Field.Bo.IP, ignore = true)
	@Mapping(target = Field.Bo.USER_ID, ignore = true)
	MerchantProductCustomerListBo dtoToBo(MerchantProductCustomerListDTO dto, String ip);

	MerchantProductCustomerListBo dtoToBo(MerchantProductCustomerListDTO dto);
}
