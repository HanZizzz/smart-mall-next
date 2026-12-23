package com.tongxin.smartmall.domain.converter.merchant;

import com.tongxin.smartmall.domain.bo.merchant.MerchantProductDetailBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.merchant.MerchantProductDetailDTO;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOMerchantProductDetailBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.merchant
 * @Date: 2026/4/16
 * @Description: 商家商品详情DTO转BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOMerchantProductDetailBoConverter {
    DTOMerchantProductDetailBoConverter instance = Mappers.getMapper(DTOMerchantProductDetailBoConverter.class);

    MerchantProductDetailBo dtoToBo(MerchantProductDetailDTO dto);
}