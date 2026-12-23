package com.tongxin.smartmall.domain.converter.order;

import com.tongxin.smartmall.domain.bo.order.AdminOrderExportBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.order.AdminOrderExportDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOAdminOrderExportConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.order
 * @Date: 2026/4/20
 * @Description: 管理员订单导出DTO与BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOAdminOrderExportConverter {

    DTOAdminOrderExportConverter instance = Mappers.getMapper(DTOAdminOrderExportConverter.class);

    @Mapping(target = "ip", ignore = true)
    AdminOrderExportBo dtoToBo(AdminOrderExportDTO dto);
}
