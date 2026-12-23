package com.tongxin.smartmall.domain.converter.product;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.product.PdCategoryBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.product.PdCategoryDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

/**
 * @Title: DTOPdCategoryBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter
 * @Date: 2026/2/6 22:27
 * @Description: 添加商品分类DTO与Bo转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
		imports = LocalDateTime.class
)
public interface DTOPdCategoryBoConverter {

	DTOPdCategoryBoConverter instance = Mappers.getMapper(DTOPdCategoryBoConverter.class);

	PdCategoryBo dtoToBo(PdCategoryDTO dto);

	@Mapping(target = Field.Bo.IP, source = Field.Bo.IP)
	@Mapping(target = Field.User.CREATE_TIME, expression = Field.Bo.LOCAL_DATE_TIME_NOW)
	@Mapping(target = Field.User.UPDATE_TIME, expression = Field.Bo.LOCAL_DATE_TIME_NOW)
	PdCategoryBo dtoToBo(PdCategoryDTO dto, String ip);

	@Mapping(target = Field.Bo.IP, source = Field.Bo.IP)
	@Mapping(target = Field.Bo.ICON_PATH, source = Field.Bo.ICON_PATH)
	@Mapping(target = Field.User.CREATE_TIME, expression = Field.Bo.LOCAL_DATE_TIME_NOW)
	@Mapping(target = Field.User.UPDATE_TIME, expression = Field.Bo.LOCAL_DATE_TIME_NOW)
	PdCategoryBo dtoToBo(PdCategoryDTO dto, String ip, String iconPath);

	PdCategoryDTO boToDto(PdCategoryBo bo);
}
