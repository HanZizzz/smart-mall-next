package com.tongxin.smartmall.domain.converter.history;

import com.tongxin.smartmall.domain.bo.history.BrowsingHistoryQueryBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.history.BrowsingHistoryQueryDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOBrowsingHistoryQueryBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.history
 * @Date: 2026/4/20
 * @Description: 浏览历史查询DTO转BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOBrowsingHistoryQueryBoConverter {

    DTOBrowsingHistoryQueryBoConverter instance = Mappers.getMapper(DTOBrowsingHistoryQueryBoConverter.class);

    @Mapping(target = "userId", ignore = true)
    BrowsingHistoryQueryBo dtoToBo(BrowsingHistoryQueryDTO dto);
}
