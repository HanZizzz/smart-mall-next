package com.tongxin.smartmall.domain.converter.auth;

import com.tongxin.smartmall.common.constants.AuthConstant;
import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.auth.PreRegisterBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.auth.PreRegisterDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

/**
 * @Title: DTOPreRegisterBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.converter
 * @Date: 2026/1/31 19:48
 * @Description: 预注册bo与dto转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,// 生成Spring Bean，可@Autowired注入
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,// 转换时忽略null值，避免覆盖目标对象非空字段
		imports = LocalDateTime.class // 导入LocalDateTime，方便表达式使用
)
public interface DTOPreRegisterBoConverter {

	// 非Spring环境备用实例
	DTOPreRegisterBoConverter INSTANCE = Mappers
			.getMapper(DTOPreRegisterBoConverter.class);

	// 正向转换：DTO -> BO
	@Mapping(target = Field.Bo.ROLE_CODES, source = Field.Bo.ROLE_CODES) // 显式指定映射
	PreRegisterBo dtoToBo(PreRegisterDTO dto);

	// DTO转BO并手动传入部分独有字段（简化业务层代码）
	@Mapping(target = Field.Bo.CODE, source = Field.Bo.CODE)
	@Mapping(target = Field.Bo.IP, source = Field.Bo.IP)
	@Mapping(target = Field.User.CREATE_TIME, expression = Field.Bo.LOCAL_DATE_TIME_NOW)
	@Mapping(target = Field.User.UPDATE_TIME, expression = Field.Bo.LOCAL_DATE_TIME_NOW)
	@Mapping(target = Field.User.STATUS, constant = AuthConstant.State.ENABLE) // 固定赋值为1（启用）
	PreRegisterBo dtoToBo(PreRegisterDTO dto, String code, String ip);

	// 反向转换：BO -> DTO
	// 其中：BO的多余字段（code/status/ip/createTime/updateTime）会自动忽略，只映射DTO有的字段
	PreRegisterDTO boToDto(PreRegisterBo bo);
}
