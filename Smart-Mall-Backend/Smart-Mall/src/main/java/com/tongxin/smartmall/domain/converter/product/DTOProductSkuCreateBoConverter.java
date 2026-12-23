package com.tongxin.smartmall.domain.converter.product;

import com.tongxin.smartmall.domain.bo.product.ProductSkuCreateBo;
import com.tongxin.smartmall.domain.dto.product.ProductSkuCreateDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface DTOProductSkuCreateBoConverter {

	DTOProductSkuCreateBoConverter instance = Mappers.getMapper(DTOProductSkuCreateBoConverter.class);

	ProductSkuCreateBo dtoToBo(ProductSkuCreateDTO dto);
}
