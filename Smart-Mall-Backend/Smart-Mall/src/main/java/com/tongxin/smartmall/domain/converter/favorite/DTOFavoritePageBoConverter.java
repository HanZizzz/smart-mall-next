package com.tongxin.smartmall.domain.converter.favorite;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.favorite.FavoritePageBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.favorite.FavoritePageDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOFavoritePageBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.favorite
 * @Date: 2026/4/20 20:30
 * @Description: 收藏分页DTO与BO转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOFavoritePageBoConverter {

	DTOFavoritePageBoConverter instance = Mappers.getMapper(DTOFavoritePageBoConverter.class);

	/**
	 * DTO转BO
	 */
	FavoritePageBo dtoToBo(FavoritePageDTO dto);

	/**
	 * DTO转BO（附带IP）
	 */
	@Mapping(target = Field.Bo.IP, source = Field.Bo.IP)
	FavoritePageBo dtoToBo(FavoritePageDTO dto, String ip);

	/**
	 * BO转DTO
	 */
	FavoritePageDTO boToDto(FavoritePageBo bo);
}
