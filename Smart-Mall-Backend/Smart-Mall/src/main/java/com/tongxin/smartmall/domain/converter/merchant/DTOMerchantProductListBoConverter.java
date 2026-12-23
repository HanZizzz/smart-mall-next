package com.tongxin.smartmall.domain.converter.merchant;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.merchant.MerchantProductListBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.merchant.MerchantProductListDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOMerchantProductListBoConverter {
	DTOMerchantProductListBoConverter instance =
			Mappers.getMapper(DTOMerchantProductListBoConverter.class);

	@Mapping(target = Field.Bo.IP, ignore = true)
	MerchantProductListBo dtoToBo(MerchantProductListDTO dto, String ip);

	MerchantProductListBo dtoToBo(MerchantProductListDTO dto);
}
