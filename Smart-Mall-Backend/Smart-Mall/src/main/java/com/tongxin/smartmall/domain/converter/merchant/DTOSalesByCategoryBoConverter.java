package com.tongxin.smartmall.domain.converter.merchant;

import com.tongxin.smartmall.domain.bo.merchant.SalesByCategoryBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.merchant.SalesByCategoryDTO;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOSalesByCategoryBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.merchant
 * @Date: 2026/4/15
 * @Description: 分类销售占比DTO转BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOSalesByCategoryBoConverter {
    DTOSalesByCategoryBoConverter instance = Mappers.getMapper(DTOSalesByCategoryBoConverter.class);

    SalesByCategoryBo dtoToBo(SalesByCategoryDTO dto);
}
