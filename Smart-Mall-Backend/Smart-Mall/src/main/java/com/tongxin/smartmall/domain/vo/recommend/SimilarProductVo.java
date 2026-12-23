package com.tongxin.smartmall.domain.vo.recommend;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Title: SimilarProductVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.recommend
 * @Date: 2026/3/10 10:00
 * @Description: 相似商品返回值对象
 */
@Data
@Schema(description = "相似商品返回值对象")
public class SimilarProductVo implements Serializable {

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

    @Schema(description = "相似度")
    private Double similarity;

    @Schema(description = "相似商品列表")
    private List<SimilarProductVo> similarProducts;
}
