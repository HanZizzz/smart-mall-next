package com.tongxin.smartmall.domain.converter.product;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.product.PdCategoryListBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.product.PdCategoryListDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

/**
 * @Title: DTOPdCategoryListBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter
 * @Date: 2026/2/6 17:21
 * @Description: 商品分类dto与bo转化器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
		imports = LocalDateTime.class
)
public interface DTOPdCategoryListBoConverter {

	DTOPdCategoryListBoConverter instance = Mappers.getMapper(DTOPdCategoryListBoConverter.class);

	PdCategoryListBo dtoToBo(PdCategoryListDTO dto);

	@Mapping(target = Field.Bo.IP, source = Field.Bo.IP)
	PdCategoryListBo dtoToBo(PdCategoryListDTO dto, String ip);

	PdCategoryListDTO boToDto(PdCategoryListBo bo);
}
