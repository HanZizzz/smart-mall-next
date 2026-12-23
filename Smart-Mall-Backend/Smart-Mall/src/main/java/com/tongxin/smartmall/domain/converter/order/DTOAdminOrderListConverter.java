package com.tongxin.smartmall.domain.converter.order;

import com.tongxin.smartmall.domain.bo.order.AdminOrderListBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.order.AdminOrderListDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOAdminOrderListConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.order
 * @Date: 2026/4/9 9:25
 * @Description: 管理员订单列表查询DTO与BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOAdminOrderListConverter {

    DTOAdminOrderListConverter instance = Mappers.getMapper(DTOAdminOrderListConverter.class);

    /**
     * DTO转BO
     */
    @Mapping(target = "ip", ignore = true)
    AdminOrderListBo dtoToBo(AdminOrderListDTO dto);
}