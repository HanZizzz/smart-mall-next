package com.tongxin.smartmall.domain.converter.product;

import com.tongxin.smartmall.domain.bo.product.PdTagViewAdminBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.product.PdTagViewAdminDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOPdTagAdminProductBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.product
 * @Date: 2026/3/11 08:40
 * @Description: PdTagViewAdminDTO 转 PdTagViewAdminBo 转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOPdTagAdminProductBoConverter {

    DTOPdTagAdminProductBoConverter INSTANCE = Mappers.getMapper(DTOPdTagAdminProductBoConverter.class);

    /**
     * DTO 转 BO
     * @param dto PdTagViewAdminDTO
     * @return PdTagViewAdminBo
     */
    @Mapping(target = "ip", ignore = true)
    PdTagViewAdminBo dtoToBo(PdTagViewAdminDTO dto);
}