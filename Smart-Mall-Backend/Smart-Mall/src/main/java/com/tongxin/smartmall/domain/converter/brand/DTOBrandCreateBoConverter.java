package com.tongxin.smartmall.domain.converter.brand;

import com.tongxin.smartmall.domain.bo.brand.BrandCreateBo;
import com.tongxin.smartmall.domain.dto.brand.BrandCreateDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface DTOBrandCreateBoConverter {
	DTOBrandCreateBoConverter instance = Mappers.getMapper(DTOBrandCreateBoConverter.class);
	BrandCreateBo dtoToBo(BrandCreateDTO dto);
}
