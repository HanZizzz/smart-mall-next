package com.tongxin.smartmall.domain.vo.recommend;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Title: PersonalizedRecommendVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.recommend
 * @Date: 2026/3/10 10:00
 * @Description: 个性化推荐返回值对象
 */
@Data
@Schema(description = "个性化推荐返回值对象")
public class PersonalizedRecommendVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品描述")
    private String description;

    @Schema(description = "商品价格")
    private Double price;

    @Schema(description = "商品主图")
    private String mainImage;

    @Schema(description = "推荐理由")
    private String reason;

    @Schema(description = "推荐算法类型")
    private String algorithmType;

    @Schema(description = "A/B 实验分组：A=对照 B=实验")
    private String abVariant;

    @Schema(description = "是否命中推荐缓存")
    private Boolean cacheHit;

    @Schema(description = "个性化推荐列表")
    private List<PersonalizedRecommendVo> recommendations;
}
