package com.tongxin.smartmall.domain.converter.order;

import com.tongxin.smartmall.domain.bo.order.OrderPayBo;
import com.tongxin.smartmall.domain.dto.order.OrderPayDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOOrderPayBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.order
 * @Date: 2026/3/5
 * @Description: 支付订单DTO到BO的转换器
 */
@Mapper
public interface DTOOrderPayBoConverter {

    DTOOrderPayBoConverter instance = Mappers.getMapper(DTOOrderPayBoConverter.class);

    OrderPayBo dtoToBo(OrderPayDTO dto, String ip);

    OrderPayBo dtoToBo(OrderPayDTO dto);
}
