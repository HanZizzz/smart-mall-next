package com.tongxin.smartmall.domain.converter.order;

import com.tongxin.smartmall.domain.bo.order.OrderCreateFromProductBo;
import com.tongxin.smartmall.domain.bo.order.OrderItemBo;
import com.tongxin.smartmall.domain.dto.order.OrderCreateFromProductDTO;
import com.tongxin.smartmall.domain.dto.order.OrderItemDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Title: DTOOrderCreateFromProductBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.order
 * @Date: 2026/3/5 21:35
 * @Description: 从商品直接创建订单DTO到BO的转换器
 */
@Mapper
public interface DTOOrderCreateFromProductBoConverter {

    DTOOrderCreateFromProductBoConverter instance = Mappers.getMapper(DTOOrderCreateFromProductBoConverter.class);

    OrderCreateFromProductBo dtoToBo(OrderCreateFromProductDTO dto, String ip);

    OrderCreateFromProductBo dtoToBo(OrderCreateFromProductDTO dto);

    OrderItemBo dtoToBo(OrderItemDTO dto);

    List<OrderItemBo> dtoToBoList(List<OrderItemDTO> dtos);
}
