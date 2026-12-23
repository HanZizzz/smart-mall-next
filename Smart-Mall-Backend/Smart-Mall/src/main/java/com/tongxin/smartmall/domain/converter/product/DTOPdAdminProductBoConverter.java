package com.tongxin.smartmall.domain.converter.product;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.product.PdViewAdminBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.product.PdViewAdminDTO;
import com.tongxin.smartmall.domain.entity.Product;
import com.tongxin.smartmall.domain.vo.product.ProductAdminVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Title: DTOPdAdminProductBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.product
 * @Date: 2026/2/11 17:04
 * @Description: 管理员商品查询转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		unmappedTargetPolicy = ReportingPolicy.ERROR,
		nullValuePropertyMappingStrategy = org.mapstruct.NullValuePropertyMappingStrategy.IGNORE,
		nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS// 检查嵌套对象是否为null，避免空指针
)
public interface DTOPdAdminProductBoConverter {

	DTOPdAdminProductBoConverter instance = Mappers.getMapper(DTOPdAdminProductBoConverter.class);

	/**
	 * DTO转BO
	 */
	@Mapping(target = Field.Bo.IP, ignore = true)          // IP由服务层获取，不从DTO映射
	@Mapping(target = Field.Product.MAIN_IMAGE, ignore = true)   // 主图不参与查询条件，忽略
	@Mapping(target = Field.Product.IMAGES, ignore = true)      // 多图不参与查询条件，忽略
	@Mapping(target = Field.Product.ORIGINAL_PRICE, ignore = true)
	@Mapping(target = Field.Product.SPU_CODE, ignore = true)
	@Mapping(target = Field.ProductManagement.CREATE_BY, source = Field.ProductManagement.CREATE_BY)
	PdViewAdminBo dtoToBo(PdViewAdminDTO dto);

	/**
	 * Entity转VO（单条）
	 */
	@Mapping(target = Field.Bo.CATEGORY_NAME, ignore = true)
	@Mapping(target = Field.Bo.CREATE_BY_NAME, ignore = true)
	ProductAdminVo entityToVo(Product product);

	/**
	 * Entity列表转VO列表
	 */
	List<ProductAdminVo> entityToVoList(List<Product> productList);
}
