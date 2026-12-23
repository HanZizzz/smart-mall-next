package com.tongxin.smartmall.domain.converter.cart;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.cart.CartAddBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.cart.CartAddDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOCartAddBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.cart
 * @Date: 2026/3/8 14:00
 * @Description: 购物车添加DTO与BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOCartAddBoConverter {

    DTOCartAddBoConverter instance = Mappers.getMapper(DTOCartAddBoConverter.class);

    /**
     * DTO转BO
     */
    CartAddBo dtoToBo(CartAddDTO dto);

    /**
     * DTO转BO（带IP地址）
     */
    @Mapping(target = Field.Bo.IP, source = Field.Bo.IP)
    CartAddBo dtoToBo(CartAddDTO dto, String ip);

    /**
     * BO转DTO
     */
    CartAddDTO boToDto(CartAddBo bo);
}
