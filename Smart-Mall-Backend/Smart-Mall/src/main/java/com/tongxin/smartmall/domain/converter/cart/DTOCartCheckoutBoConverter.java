package com.tongxin.smartmall.domain.converter.cart;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.cart.CartCheckoutBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.cart.CartCheckoutDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOCartCheckoutBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.cart
 * @Date: 2026/3/8 15:30
 * @Description: 购物车结算DTO与BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOCartCheckoutBoConverter {

    DTOCartCheckoutBoConverter instance = Mappers.getMapper(DTOCartCheckoutBoConverter.class);

    /**
     * DTO转BO
     */
    CartCheckoutBo dtoToBo(CartCheckoutDTO dto);

    /**
     * DTO转BO（带用户ID和IP地址）
     */
    @Mapping(target = Field.Bo.USER_ID, source = Field.Bo.USER_ID)
    @Mapping(target = Field.Bo.IP, source = Field.Bo.IP)
    CartCheckoutBo dtoToBo(CartCheckoutDTO dto, Long userId, String ip);

    /**
     * BO转DTO
     */
    CartCheckoutDTO boToDto(CartCheckoutBo bo);
}
