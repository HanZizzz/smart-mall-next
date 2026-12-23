package com.tongxin.smartmall.domain.converter.admin;

import com.tongxin.smartmall.domain.bo.admin.AdminUserPageBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.admin.AdminUserPageDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * @Description: 管理端用户分页查询DTO与BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface DTOAdminUserPageBoConverter {

    DTOAdminUserPageBoConverter instance = Mappers.getMapper(DTOAdminUserPageBoConverter.class);

    @Mapping(target = "ip", ignore = true)
    @Mapping(target = "currentUserId", ignore = true)
    @Mapping(target = "request", ignore = true)
    AdminUserPageBo dtoToBo(AdminUserPageDTO dto);
}
