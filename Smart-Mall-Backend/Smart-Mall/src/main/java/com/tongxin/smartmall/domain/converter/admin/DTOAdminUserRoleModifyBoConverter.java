package com.tongxin.smartmall.domain.converter.admin;

import com.tongxin.smartmall.domain.bo.admin.AdminUserRoleModifyBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.admin.AdminUserRoleModifyDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * @Description: 管理端用户角色修改DTO与BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface DTOAdminUserRoleModifyBoConverter {

    DTOAdminUserRoleModifyBoConverter instance = Mappers.getMapper(DTOAdminUserRoleModifyBoConverter.class);

    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "ip", ignore = true)
    @Mapping(target = "currentUserId", ignore = true)
    @Mapping(target = "request", ignore = true)
    AdminUserRoleModifyBo dtoToBo(AdminUserRoleModifyDTO dto);
}
