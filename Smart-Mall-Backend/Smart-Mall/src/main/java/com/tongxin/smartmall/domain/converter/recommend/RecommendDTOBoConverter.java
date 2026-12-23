package com.tongxin.smartmall.domain.converter.recommend;

import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.bo.recommend.HotProductBo;
import com.tongxin.smartmall.domain.bo.recommend.PersonalizedRecommendBo;
import com.tongxin.smartmall.domain.bo.recommend.SimilarProductBo;
import com.tongxin.smartmall.domain.bo.recommend.SimilarUserBo;
import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.dto.recommend.HotProductDTO;
import com.tongxin.smartmall.domain.dto.recommend.PersonalizedRecommendDTO;
import com.tongxin.smartmall.domain.dto.recommend.SimilarProductDTO;
import com.tongxin.smartmall.domain.dto.recommend.SimilarUserDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: RecommendDTOBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.recommend
 * @Date: 2026/3/10 10:00
 * @Description: 推荐系统DTO与BO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface RecommendDTOBoConverter {

    RecommendDTOBoConverter instance = Mappers.getMapper(RecommendDTOBoConverter.class);

    /**
     * 相似用户DTO转BO
     */
    @Mapping(target = Field.Bo.IP, ignore = true)
    @Mapping(target = Field.Bo.CURRENT_USER_ID, ignore = true)
    SimilarUserBo dtoToBo(SimilarUserDTO dto);

    /**
     * 相似商品DTO转BO
     */
    @Mapping(target = Field.Bo.IP, ignore = true)
    @Mapping(target = Field.Bo.CURRENT_USER_ID, ignore = true)
    SimilarProductBo dtoToBo(SimilarProductDTO dto);

    /**
     * 热门商品DTO转BO
     */
    @Mapping(target = Field.Bo.IP, ignore = true)
    @Mapping(target = Field.Bo.CURRENT_USER_ID, ignore = true)
    HotProductBo dtoToBo(HotProductDTO dto);

    /**
     * 个性化推荐DTO转BO
     */
    @Mapping(target = Field.Bo.IP, ignore = true)
    @Mapping(target = Field.Bo.CURRENT_USER_ID, ignore = true)
    PersonalizedRecommendBo dtoToBo(PersonalizedRecommendDTO dto);
}
