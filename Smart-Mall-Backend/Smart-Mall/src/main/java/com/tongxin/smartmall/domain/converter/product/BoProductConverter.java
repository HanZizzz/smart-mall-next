package com.tongxin.smartmall.domain.converter.product;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.product.ProductViewUserBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.product.PdViewUserDTO;
import com.tongxin.smartmall.domain.entity.Product;
import com.tongxin.smartmall.domain.vo.product.ProductUserVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Title: BoProductConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.product
 * @Date: 2026/2/10 10:18
 * @Description: 商品业务类视图转换器
 */
@Mapper(
		componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
		unmappedTargetPolicy = ReportingPolicy.ERROR,
		nullValuePropertyMappingStrategy = org.mapstruct.NullValuePropertyMappingStrategy.IGNORE,
		nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS// 检查嵌套对象是否为null，避免空指针
)
public interface BoProductConverter {

	BoProductConverter instance = Mappers.getMapper(BoProductConverter.class);

	/**
	 * 入参DTO -> 业务BO（自动映射同名字段，忽略BO中独有的字段）
	 */
	@Mapping(target = Field.Product.SPU_CODE, ignore = true)
	@Mapping(target = Field.Product.ORIGINAL_PRICE, ignore = true)
	@Mapping(target = Field.Product.MAIN_IMAGE, ignore = true)
	@Mapping(target = Field.Product.IMAGES, ignore = true)
	@Mapping(target = Field.Bo.IP, ignore = true)
	@Mapping(target = Field.Bo.MIN_PRICE, source = Field.Bo.MIN_PRICE)
	@Mapping(target = Field.Bo.MAX_PRICE, source = Field.Bo.MAX_PRICE)
	ProductViewUserBo dtoToBo(PdViewUserDTO dto);

	/**
	 * 商品Entity -> 出参VO（核心：嵌套属性映射categoryName）
	 * 语法：source = "category.name" 表示从product.category.name取值
	 * defaultValue = "未知" 表示category为空或name为空时，默认值为"未知"
	 */
	@Mapping(source = "category.name", target = "categoryName", defaultValue = "未知")
//	@Mapping(target = "spuCode", ignore = true) // VO中无该字段，忽略
//	@Mapping(target = "images", ignore = true)   // VO中无该字段，忽略
	ProductUserVo entityToVo(Product product);

	/**
	 * 批量转换：Entity列表 -> VO列表
	 */
	List<ProductUserVo> entityToVoList(List<Product> productList);

}
