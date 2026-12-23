package com.tongxin.smartmall.domain.converter.order;

import com.tongxin.smartmall.domain.bo.order.OrderCreateFromCartBo;
import com.tongxin.smartmall.domain.dto.order.OrderCreateFromCartDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOOrderCreateFromCartBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.order
 * @Date: 2026/3/5 21:35
 * @Description: 从购物车创建订单DTO到BO的转换器
 */
@Mapper
public interface DTOOrderCreateFromCartBoConverter {

    DTOOrderCreateFromCartBoConverter instance = Mappers.getMapper(DTOOrderCreateFromCartBoConverter.class);

    OrderCreateFromCartBo dtoToBo(OrderCreateFromCartDTO dto, String ip);

    OrderCreateFromCartBo dtoToBo(OrderCreateFromCartDTO dto);
}
