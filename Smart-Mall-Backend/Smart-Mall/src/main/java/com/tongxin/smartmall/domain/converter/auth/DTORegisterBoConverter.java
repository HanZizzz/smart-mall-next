package com.tongxin.smartmall.domain.converter.auth;


import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.auth.RegisterBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.auth.RegisterDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Title: DTORegisterBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter
 * @Date: 2026/2/1 14:21
 * @Description: 注册dto与bo转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
		imports = LocalDateTime.class
)
public interface DTORegisterBoConverter {
	// 实例
	DTORegisterBoConverter instance = Mappers
			.getMapper(DTORegisterBoConverter.class);

	// 正向转换：DTO -> Bo
	RegisterBo dtoToBo(RegisterDTO registerDTO);

	// target：指定转换后生成的目标对象中的字段名
	// source：入参对象的字段或者方法的直接入参
	@Mapping(target = Field.Bo.IP, source = Field.Bo.IP)
	@Mapping(target = Field.Bo.ROLE_CODES, source = Field.Bo.ROLE_CODES)
	@Mapping(target = Field.User.CREATE_TIME, expression = Field.Bo.LOCAL_DATE_TIME_NOW)
	@Mapping(target = Field.User.UPDATE_TIME, expression = Field.Bo.LOCAL_DATE_TIME_NOW)
	RegisterBo dtoToBo(RegisterDTO dto, String ip, List<String> roleCodes);

	// 反向转换：BO -> DTO
	RegisterDTO boToDto(RegisterBo bo);
}
