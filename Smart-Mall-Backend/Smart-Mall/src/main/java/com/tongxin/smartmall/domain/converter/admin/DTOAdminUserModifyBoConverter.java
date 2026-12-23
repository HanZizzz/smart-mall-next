package com.tongxin.smartmall.domain.converter.admin;

import com.tongxin.smartmall.domain.bo.admin.AdminUserModifyBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.admin.AdminUserModifyDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * @Description: 管理端用户基础信息修改DTO与BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface DTOAdminUserModifyBoConverter {

    DTOAdminUserModifyBoConverter instance = Mappers.getMapper(DTOAdminUserModifyBoConverter.class);

    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "avatar", ignore = true)
    @Mapping(target = "avatarFile", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "ip", ignore = true)
    @Mapping(target = "currentUserId", ignore = true)
    @Mapping(target = "request", ignore = true)
    AdminUserModifyBo dtoToBo(AdminUserModifyDTO dto);
}
