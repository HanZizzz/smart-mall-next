package com.tongxin.smartmall.domain.converter.product;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.product.PdHotCategoryBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.product.PdHotCategoryDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOPdHotCategoryBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.product
 * @Date: 2026/4/20
 * @Description: 热门商品分类DTO/BO转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOPdHotCategoryBoConverter {

	DTOPdHotCategoryBoConverter instance = Mappers.getMapper(DTOPdHotCategoryBoConverter.class);

	PdHotCategoryBo dtoToBo(PdHotCategoryDTO dto);

	@Mapping(target = Field.Bo.IP, source = Field.Bo.IP)
	PdHotCategoryBo dtoToBo(PdHotCategoryDTO dto, String ip);

	PdHotCategoryDTO boToDto(PdHotCategoryBo bo);
}
