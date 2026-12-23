package com.tongxin.smartmall.domain.converter.recommend;

import com.tongxin.smartmall.domain.bo.recommend.UpdateUserProfileBo;
import com.tongxin.smartmall.domain.dto.recommend.UpdateUserProfileDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * @Title: RecommendConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.converter
 * @Date: 2026/3/7 8:33
 * @Description: 推荐控制器转换器
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RecommendConverter {

    @Mapping(target = "ip", ignore = true)
    UpdateUserProfileBo dtoToBo(UpdateUserProfileDTO dto);
}
