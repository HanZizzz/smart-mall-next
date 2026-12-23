package com.tongxin.smartmall.domain.converter.merchant;

import com.tongxin.smartmall.domain.bo.merchant.MerchantOrderDetailBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.merchant.MerchantOrderDetailDTO;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOMerchantOrderDetailBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.merchant
 * @Date: 2026/4/16
 * @Description: 商家订单详情DTO转BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOMerchantOrderDetailBoConverter {
    DTOMerchantOrderDetailBoConverter instance = Mappers.getMapper(DTOMerchantOrderDetailBoConverter.class);

    MerchantOrderDetailBo dtoToBo(MerchantOrderDetailDTO dto);
}