package com.tongxin.smartmall.domain.vo.recommend;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Title: HotProductVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.recommend
 * @Date: 2026/3/10 10:00
 * @Description: 热门商品返回值对象
 */
@Data
@Schema(description = "热门商品返回值对象")
public class HotProductVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "热门商品列表")
    private List<HotProductItemVo> hotProducts;
}
