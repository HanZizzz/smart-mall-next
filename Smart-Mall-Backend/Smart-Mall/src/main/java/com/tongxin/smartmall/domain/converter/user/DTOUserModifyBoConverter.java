package com.tongxin.smartmall.domain.converter.user;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.user.UserModifyBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.user.UserModifyDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

/**
 * @Title: DTOUserModifyBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.user
 * @Date: 2026/3/7 10:10
 * @Description: 用户修改个人信息DTO与BO转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
		imports = LocalDateTime.class
)
public interface DTOUserModifyBoConverter {

	DTOUserModifyBoConverter instance = Mappers.getMapper(DTOUserModifyBoConverter.class);

	/**
	 * DTO转BO（忽略空值，只复制非null字段）
	 * 注意：avatar字段在DTO中是MultipartFile，在BO中是String路径，需要手动处理
	 */
	@Mapping(target = Field.Bo.USER_ID, ignore = true)
	@Mapping(target = Field.Bo.REQUEST, ignore = true)
	@Mapping(target = Field.Bo.IP, ignore = true)
	@Mapping(target = Field.Bo.UPDATE_TIME, ignore = true)
	@Mapping(target = Field.User.AVATAR, ignore = true)
	UserModifyBo dtoToBo(UserModifyDTO dto);

	/**
	 * DTO转BO（带额外参数）
	 * 注意：avatar字段在DTO中是MultipartFile，在BO中是String路径，需要手动处理
	 * avatarFile字段需要在转换后手动从DTO的avatar设置
	 */
	@Mapping(target = Field.Bo.USER_ID, source = Field.Bo.USER_ID)
	@Mapping(target = Field.Bo.REQUEST, source = Field.Bo.REQUEST)
	@Mapping(target = Field.Bo.IP, source = Field.Bo.IP)
	@Mapping(target = Field.Bo.UPDATE_TIME, source = Field.Bo.UPDATE_TIME)
	@Mapping(target = Field.User.AVATAR, ignore = true)
	@Mapping(target = "avatarFile", ignore = true)
	UserModifyBo dtoToBo(UserModifyDTO dto, Long userId, HttpServletRequest request, String ip, LocalDateTime updateTime);

	/**
	 * BO转DTO
	 * 注意：avatar字段在BO中是String路径，在DTO中是MultipartFile，需要手动处理
	 */
	@Mapping(target = "avatar", ignore = true)
	UserModifyDTO boToDto(UserModifyBo bo);
}
