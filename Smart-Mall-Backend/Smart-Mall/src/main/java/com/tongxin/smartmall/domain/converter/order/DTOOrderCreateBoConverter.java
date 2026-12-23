package com.tongxin.smartmall.domain.converter.order;

import com.tongxin.smartmall.domain.bo.order.OrderCreateBo;
import com.tongxin.smartmall.domain.bo.order.OrderItemBo;
import com.tongxin.smartmall.domain.dto.order.OrderCreateDTO;
import com.tongxin.smartmall.domain.dto.order.OrderItemDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Title: DTOOrderCreateBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.order
 * @Date: 2026/3/5 21:35
 * @Description: OrderCreateDTO 转 OrderCreateBo 转换器
 */
@Mapper
public interface DTOOrderCreateBoConverter {

    DTOOrderCreateBoConverter instance = Mappers.getMapper(DTOOrderCreateBoConverter.class);

    /**
     * DTO 转 BO
     *
     * @param dto OrderCreateDTO
     * @param ip 客户端IP
     * @return OrderCreateBo
     */
    OrderCreateBo dtoToBo(OrderCreateDTO dto, String ip);

    /**
     * DTO 转 BO
     *
     * @param dto OrderCreateDTO
     * @return OrderCreateBo
     */
    OrderCreateBo dtoToBo(OrderCreateDTO dto);

    /**
     * OrderItemDTO 转 OrderItemBo
     *
     * @param dto OrderItemDTO
     * @return OrderItemBo
     */
    OrderItemBo dtoToBo(OrderItemDTO dto);

    /**
     * OrderItemDTO列表 转 OrderItemBo列表
     *
     * @param dtos OrderItemDTO列表
     * @return OrderItemBo列表
     */
    List<OrderItemBo> dtoToBoList(List<OrderItemDTO> dtos);
}
