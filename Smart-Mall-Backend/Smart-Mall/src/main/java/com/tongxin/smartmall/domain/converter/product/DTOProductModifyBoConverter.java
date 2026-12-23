package com.tongxin.smartmall.domain.converter.product;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.product.ProductModifyBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.product.ProductModifyDTO;
import com.tongxin.smartmall.domain.entity.Product;
import com.tongxin.smartmall.domain.vo.product.ProductUserVo;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOProductModifyBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.product
 * @Date: 2026/2/10 19:22
 * @Description: 商品修改dto类与bo类转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		unmappedTargetPolicy = ReportingPolicy.ERROR,
		nullValuePropertyMappingStrategy = org.mapstruct.NullValuePropertyMappingStrategy.IGNORE,
		nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS// 检查嵌套对象是否为null，避免空指针
)
public interface DTOProductModifyBoConverter {

	DTOProductModifyBoConverter instance = Mappers.getMapper(DTOProductModifyBoConverter.class);

	/**
	 * DTO转BO（忽略空值，只复制非null字段）
	 */
	@Mapping(target = Field.Bo.MAIN_IMAGE_URL, ignore = true)
	@Mapping(target = Field.Bo.IMAGES_URL, ignore = true)
	@Mapping(target = Field.Bo.CURRENT_USER_ID, ignore = true)
	@Mapping(target = Field.Bo.ROLE_CODES, ignore = true)
	@Mapping(target = Field.Bo.REQUEST, ignore = true)
	@Mapping(target = Field.Bo.IP, ignore = true)
	@Mapping(target = "salesVolume", ignore = true)
	ProductModifyBo dtoToBo(ProductModifyDTO dto);

	/**
	 * BO更新Entity（增量更新：只覆盖非null字段）
	 */
	@Mapping(target = Field.Product.CATEGORY, ignore = true)
	@Mapping(target = Field.Product.MAIN_IMAGE, ignore = true)
	@Mapping(target = Field.Product.IMAGES, ignore = true)
	@Mapping(target = Field.Product.CREATE_TIME, ignore = true)
	@Mapping(target = Field.Product.UPDATE_TIME, ignore = true)
	@Mapping(target = "salesVolume", ignore = true)
	void updateProductFromBo(ProductModifyBo bo, @MappingTarget Product product);

	/**
	 * Entity转VO
	 */
	@Mapping(target = Field.Bo.CATEGORY_NAME, ignore = true)
	ProductUserVo entityToUserVo(Product product);

}


