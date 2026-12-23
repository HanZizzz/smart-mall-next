package com.tongxin.smartmall.domain.converter.product;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.product.ProductViewDetailBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.product.PdViewDetailDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOProductViewDetailBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.product
 * @Date: 2026/3/9 10:00
 * @Description: 商品详情查看DTO与BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        nullValuePropertyMappingStrategy = org.mapstruct.NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOProductViewDetailBoConverter {

    DTOProductViewDetailBoConverter INSTANCE = Mappers.getMapper(DTOProductViewDetailBoConverter.class);

    /**
     * DTO转BO
     */
    @Mapping(target = Field.Bo.IP, ignore = true)
    @Mapping(target = Field.Bo.USER_ID, ignore = true)
    ProductViewDetailBo dtoToBo(PdViewDetailDTO dto);

}