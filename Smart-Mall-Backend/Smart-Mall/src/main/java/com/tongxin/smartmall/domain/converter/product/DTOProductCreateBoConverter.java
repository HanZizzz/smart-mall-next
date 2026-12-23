package com.tongxin.smartmall.domain.converter.product;

import com.tongxin.smartmall.common.constants.BizConstant;
import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.product.ProductCreateBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.product.ProductCreateDTO;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Title: DTOProductCreateBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.product
 * @Date: 2026/2/9 11:19
 * @Description: 商品创建转换器
 * 跳过 MultipartFile 深度复制（仅传递引用）
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		unmappedTargetPolicy = ReportingPolicy.ERROR, // 未映射字段编译报错
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE // 源为 null 时跳过
)
public interface DTOProductCreateBoConverter {

	DTOProductCreateBoConverter instance = Mappers.getMapper(DTOProductCreateBoConverter.class);

	/**
	 * DTO -> BO 转换（核心方法）
	 * @param dto 前端传入的创建商品 DTO
	 * @return 业务层使用的 BO（含文件引用，URL 由 Service 层填充）
	 */
	@Named("dtoToBo")
	@Mapping(target = Field.Product.STATUS, defaultValue = BizConstant.Product.STRING_ENABLE) // DTO 未传 status 时默认上架
	@Mapping(target = Field.Bo.MAIN_IMAGE_URL, ignore = true) // URL 由 Service 层上传后设置
	@Mapping(target = Field.Bo.IMAGES_URL, ignore = true)
	@Mapping(target = Field.Bo.IP, ignore = true)         // 操作信息由 Service 层注入
	@Mapping(target = Field.Bo.REQUEST, ignore = true)
	@Mapping(target = Field.Bo.CREATE_BY, ignore = true)
	@Mapping(target = Field.Bo.CREATE_TIME, ignore = true)
	@Mapping(target = Field.Bo.UPDATE_TIME, ignore = true)
	ProductCreateBo dtoToBo(ProductCreateDTO dto);

	@IterableMapping(qualifiedByName = "dtoToBo")
	List<ProductCreateBo> dtoToBoList(java.util.List<ProductCreateDTO> dtos);

	/**
	 * BO -> DTO 转换（反向转换）
	 */
//	@Mapping(target = Field.Product.STATUS, ignore = true) // 反向转换忽略status（前端无需返回）
//	@Mapping(target = "mainImage", ignore = true) // MultipartFile 无需反向转换
//	@Mapping(target = "images", ignore = true)
	ProductCreateDTO boToDto(ProductCreateBo bo);
}
