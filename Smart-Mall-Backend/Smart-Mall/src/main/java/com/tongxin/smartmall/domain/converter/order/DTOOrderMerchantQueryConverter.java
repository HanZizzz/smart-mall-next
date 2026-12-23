package com.tongxin.smartmall.domain.converter.order;

import com.tongxin.smartmall.common.constants.BizConstant;
import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.order.OrderMerchantQueryBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.order.OrderMerchantQueryDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOOrderMerchantQueryConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.order
 * @Date: 2026/3/30 10:44
 * @Description: 商家查询订单转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOOrderMerchantQueryConverter {

	DTOOrderMerchantQueryConverter instance = Mappers.getMapper(DTOOrderMerchantQueryConverter.class);

	/**
	 * DTO转BO
	 * 忽略userId字段，从会话中获取
	 */
	@Mapping(target = Field.Bo.IP, ignore = true)
	@Mapping(target = Field.Bo.MERCHANT_ID, ignore = true)
	OrderMerchantQueryBo dtoToBo(OrderMerchantQueryDTO dto);

}
