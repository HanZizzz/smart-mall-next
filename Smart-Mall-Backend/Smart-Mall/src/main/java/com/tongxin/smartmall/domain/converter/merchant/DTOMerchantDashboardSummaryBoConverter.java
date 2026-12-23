package com.tongxin.smartmall.domain.converter.merchant;

import com.tongxin.smartmall.domain.bo.merchant.MerchantDashboardSummaryBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.merchant.MerchantDashboardSummaryDTO;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOMerchantDashboardSummaryBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.merchant
 * @Date: 2026/4/15
 * @Description: 商家仪表盘概览DTO转BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOMerchantDashboardSummaryBoConverter {
    DTOMerchantDashboardSummaryBoConverter instance = Mappers.getMapper(DTOMerchantDashboardSummaryBoConverter.class);

    MerchantDashboardSummaryBo dtoToBo(MerchantDashboardSummaryDTO dto);
}
