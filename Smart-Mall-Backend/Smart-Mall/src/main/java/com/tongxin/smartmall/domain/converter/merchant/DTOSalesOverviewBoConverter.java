package com.tongxin.smartmall.domain.converter.merchant;

import com.tongxin.smartmall.domain.bo.merchant.SalesOverviewBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.merchant.SalesOverviewDTO;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOSalesOverviewBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.merchant
 * @Date: 2026/4/15
 * @Description: 销售总览DTO转BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOSalesOverviewBoConverter {
    DTOSalesOverviewBoConverter instance = Mappers.getMapper(DTOSalesOverviewBoConverter.class);

    SalesOverviewBo dtoToBo(SalesOverviewDTO dto);
}
