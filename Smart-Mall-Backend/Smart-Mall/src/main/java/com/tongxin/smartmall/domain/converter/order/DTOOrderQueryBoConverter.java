package com.tongxin.smartmall.domain.converter.order;

import com.tongxin.smartmall.domain.bo.order.OrderQueryBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.order.OrderQueryDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOOrderQueryBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.order
 * @Date: 2026/3/10 15:30
 * @Description: 订单查询DTO与BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOOrderQueryBoConverter {

    DTOOrderQueryBoConverter instance = Mappers.getMapper(DTOOrderQueryBoConverter.class);

    /**
     * DTO转BO
     * 忽略userId字段，从会话中获取
     */
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "pageNum", source = "pageNum")
    @Mapping(target = "pageSize", source = "pageSize")
    OrderQueryBo dtoToBo(OrderQueryDTO dto);
}
