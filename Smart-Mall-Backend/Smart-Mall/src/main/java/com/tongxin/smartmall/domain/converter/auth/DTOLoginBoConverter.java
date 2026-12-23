package com.tongxin.smartmall.domain.converter.auth;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.auth.LoginBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.auth.LoginDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

/**
 * @Title: DTOLoginBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter
 * @Date: 2026/2/3 16:26
 * @Description: dto登录bo转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
		imports = LocalDateTime.class
)
public interface DTOLoginBoConverter {
	DTOLoginBoConverter instance = Mappers.getMapper(DTOLoginBoConverter.class);

	LoginBo dtoToBo(LoginDTO dto);

	@Mapping(target = Field.Bo.IP, source = Field.Bo.IP)
	@Mapping(target = Field.Bo.LOGIN_TIME, source = Field.Bo.LOGIN_TIME)
	LoginBo dtoToBo(LoginDTO dto, String ip, LocalDateTime loginTime);

	LoginDTO boToDto(LoginBo bo);
}
