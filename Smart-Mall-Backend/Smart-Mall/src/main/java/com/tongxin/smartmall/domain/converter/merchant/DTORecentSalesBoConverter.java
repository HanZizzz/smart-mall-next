package com.tongxin.smartmall.domain.converter.merchant;

import com.tongxin.smartmall.domain.bo.merchant.RecentSalesBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.merchant.RecentSalesDTO;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTORecentSalesBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.merchant
 * @Date: 2026/4/16
 * @Description: 最近成交DTO转BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTORecentSalesBoConverter {
    DTORecentSalesBoConverter instance = Mappers.getMapper(DTORecentSalesBoConverter.class);

    RecentSalesBo dtoToBo(RecentSalesDTO dto);
}
