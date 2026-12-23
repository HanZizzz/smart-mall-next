package com.tongxin.smartmall.domain.converter.admin;

import com.tongxin.smartmall.domain.bo.admin.AdminUserStatusModifyBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.admin.AdminUserStatusModifyDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * @Description: 管理端用户状态修改DTO与BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface DTOAdminUserStatusModifyBoConverter {

    DTOAdminUserStatusModifyBoConverter instance = Mappers.getMapper(DTOAdminUserStatusModifyBoConverter.class);

    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "ip", ignore = true)
    @Mapping(target = "currentUserId", ignore = true)
    @Mapping(target = "request", ignore = true)
    AdminUserStatusModifyBo dtoToBo(AdminUserStatusModifyDTO dto);
}
