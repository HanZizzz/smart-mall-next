package com.tongxin.smartmall.domain.converter.product;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.product.PdCategoryModifyBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.product.PdCategoryModifyDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

/**
 * @Title: DTOPdCategoryModifyBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.product
 * @Date: 2026/2/8 15:36
 * @Description: 商品分类修改转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
		imports = LocalDateTime.class
)
public interface DTOPdCategoryModifyBoConverter {

	DTOPdCategoryModifyBoConverter instance = Mappers.getMapper(DTOPdCategoryModifyBoConverter.class);


	PdCategoryModifyBo dtoToBo(PdCategoryModifyDTO dto);

	@Mapping(target = Field.Bo.IP, source = Field.Bo.IP)
	@Mapping(target = Field.User.UPDATE_TIME, expression = Field.Bo.LOCAL_DATE_TIME_NOW)
	PdCategoryModifyBo dtoToBo(PdCategoryModifyDTO dto, String ip, LocalDateTime updateTime);

	PdCategoryModifyDTO boToDto(PdCategoryModifyBo bo);
}
