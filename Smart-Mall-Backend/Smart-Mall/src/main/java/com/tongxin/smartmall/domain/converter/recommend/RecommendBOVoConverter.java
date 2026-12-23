package com.tongxin.smartmall.domain.converter.recommend;

import com.tongxin.smartmall.domain.converter.config.ConverterConfig;
import com.tongxin.smartmall.domain.vo.recommend.HotProductVo;
import com.tongxin.smartmall.domain.vo.recommend.PersonalizedRecommendVo;
import com.tongxin.smartmall.domain.vo.recommend.SimilarProductVo;
import com.tongxin.smartmall.domain.vo.recommend.SimilarUserVo;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: RecommendBOVoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.recommend
 * @Date: 2026/3/10 10:00
 * @Description: 推荐系统BO与VO转换器
 */
@Mapper(
        componentModel = ConverterConfig.COMPONENT_MODEL_SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface RecommendBOVoConverter {

    RecommendBOVoConverter instance = Mappers.getMapper(RecommendBOVoConverter.class);

    /**
     * 相似用户BO转VO
     */
    SimilarUserVo boToVo(com.tongxin.smartmall.domain.bo.recommend.SimilarUserBo bo);

    /**
     * 相似商品BO转VO
     */
    SimilarProductVo boToVo(com.tongxin.smartmall.domain.bo.recommend.SimilarProductBo bo);

    /**
     * 热门商品BO转VO
     */
    HotProductVo boToVo(com.tongxin.smartmall.domain.bo.recommend.HotProductBo bo);

    /**
     * 个性化推荐BO转VO
     */
    PersonalizedRecommendVo boToVo(com.tongxin.smartmall.domain.bo.recommend.PersonalizedRecommendBo bo);
}
