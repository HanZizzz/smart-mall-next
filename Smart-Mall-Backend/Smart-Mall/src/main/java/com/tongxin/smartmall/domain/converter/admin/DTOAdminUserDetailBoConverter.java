package com.tongxin.smartmall.domain.converter.admin;

import com.tongxin.smartmall.domain.bo.admin.AdminUserDetailBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.admin.AdminUserDetailDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * @Description: 管理端用户详情DTO与BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface DTOAdminUserDetailBoConverter {

    DTOAdminUserDetailBoConverter instance = Mappers.getMapper(DTOAdminUserDetailBoConverter.class);

    @Mapping(target = "ip", ignore = true)
    @Mapping(target = "currentUserId", ignore = true)
    @Mapping(target = "request", ignore = true)
    AdminUserDetailBo dtoToBo(AdminUserDetailDTO dto);
}
