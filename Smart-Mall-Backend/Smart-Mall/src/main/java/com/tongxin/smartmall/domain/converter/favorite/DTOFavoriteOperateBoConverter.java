package com.tongxin.smartmall.domain.converter.favorite;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.favorite.FavoriteOperateBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.favorite.FavoriteOperateDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOFavoriteOperateBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.favorite
 * @Date: 2026/4/20 20:30
 * @Description: 收藏操作DTO与BO转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOFavoriteOperateBoConverter {

	DTOFavoriteOperateBoConverter instance = Mappers.getMapper(DTOFavoriteOperateBoConverter.class);

	/**
	 * DTO转BO
	 */
	FavoriteOperateBo dtoToBo(FavoriteOperateDTO dto);

	/**
	 * DTO转BO（附带IP）
	 */
	@Mapping(target = Field.Bo.IP, source = Field.Bo.IP)
	FavoriteOperateBo dtoToBo(FavoriteOperateDTO dto, String ip);

	/**
	 * BO转DTO
	 */
	FavoriteOperateDTO boToDto(FavoriteOperateBo bo);
}
