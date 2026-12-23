package com.tongxin.smartmall.domain.converter.auth;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.auth.PreRegisterBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: BoUserConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter
 * @Date: 2026/1/31 20:11
 * @Description: 业务预注册类与实体用户类转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING, // 生成Spring Bean，可@Autowired注入
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE // 忽略null值，避免覆盖非空字段
)
public interface BoUserConverter {
	// 实例
	BoUserConverter INSTANCE = Mappers
			.getMapper(BoUserConverter.class);

	// 正向转换：PreRegisterBo -> User
	@Mapping(target = Field.User.ID, ignore = true) // User的id是自增主键，入库前忽略赋值
	@Mapping(target = Field.User.AVATAR, ignore = true) // 默认null
	@Mapping(target = Field.User.LAST_LOGIN_TIME, ignore = true) // 默认null
	User boToUser(PreRegisterBo bo);

	// 反向转换：User -> PreRegisterBo
	PreRegisterBo userToBo(User user);
}
