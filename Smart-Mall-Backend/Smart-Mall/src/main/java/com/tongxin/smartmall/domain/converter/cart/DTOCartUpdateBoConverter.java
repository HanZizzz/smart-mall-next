package com.tongxin.smartmall.domain.converter.cart;

import com.tongxin.smartmall.domain.bo.cart.CartUpdateBo;
import com.tongxin.smartmall.domain.dto.cart.CartUpdateDTO;
import com.tongxin.smartmall.domain.dto.cart.CartComprehensiveUpdateDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOCartUpdateBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.cart
 * @Date: 2026/3/8 14:00
 * @Description: 购物车更新DTO与BO转换器
 */
@Mapper(componentModel = "spring")
public interface DTOCartUpdateBoConverter {

    /**
     * 转换器实例
     */
    DTOCartUpdateBoConverter INSTANCE = Mappers.getMapper(DTOCartUpdateBoConverter.class);

    /**
     * 将CartUpdateDTO转换为CartUpdateBo
     * @param cartUpdateDTO 购物车更新DTO
     * @return 购物车更新BO
     */
    CartUpdateBo toCartUpdateBo(CartUpdateDTO cartUpdateDTO);

    /**
     * 将CartComprehensiveUpdateDTO转换为CartUpdateBo
     * @param cartComprehensiveUpdateDTO 综合更新购物车DTO
     * @return 购物车更新BO
     */
    CartUpdateBo toCartUpdateBo(CartComprehensiveUpdateDTO cartComprehensiveUpdateDTO);

    /**
     * 将CartUpdateBo转换为CartUpdateDTO
     * @param cartUpdateBo 购物车更新BO
     * @return 购物车更新DTO
     */
    CartUpdateDTO toCartUpdateDTO(CartUpdateBo cartUpdateBo);
}
