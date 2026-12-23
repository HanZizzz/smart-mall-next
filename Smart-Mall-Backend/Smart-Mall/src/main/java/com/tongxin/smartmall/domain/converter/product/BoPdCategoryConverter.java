package com.tongxin.smartmall.domain.converter.product;

import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: BoPdCategoryConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter
 * @Date: 2026/2/6 22:47
 * @Description: 商品分类业务类与实体类转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface BoPdCategoryConverter {

	BoPdCategoryConverter instance = Mappers.getMapper(BoPdCategoryConverter.class);



}
