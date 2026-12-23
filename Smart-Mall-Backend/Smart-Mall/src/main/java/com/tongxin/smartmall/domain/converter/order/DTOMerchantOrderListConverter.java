package com.tongxin.smartmall.domain.converter.order;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.order.MerchantOrderListBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.order.MerchantOrderListDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOMerchantOrderListConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.order
 * @Date: 2026/4/9 9:25
 * @Description: 商家查询订单列表转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOMerchantOrderListConverter {

	DTOMerchantOrderListConverter instance = Mappers
			.getMapper(DTOMerchantOrderListConverter.class);

	/**
	 * DTO转BO
	 * 忽略userId字段，从会话中获取
	 */
	@Mapping(target = Field.OrderItem.PRODUCT_ID, ignore = true)
	@Mapping(target = Field.Bo.ORDER_ITEM_ID, ignore = true)
	MerchantOrderListBo dtoToBo(MerchantOrderListDTO dto);
}
