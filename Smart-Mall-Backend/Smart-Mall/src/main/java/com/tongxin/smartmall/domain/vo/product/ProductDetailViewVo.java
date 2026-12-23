package com.tongxin.smartmall.domain.vo.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Title: ProductDetailViewVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.product
 * @Date: 2026/3/12
 * @Description: 商品详情视图对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDetailViewVo {
    private Long id;
    private String name;
    private String spuCode; // SPU编码
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String categoryName;
    private String brand;
    private String mainImage;
    private List<String> images; // 多图
    private String videoUrl;
    private Long stock;
    private Long salesVolume;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 浏览行为积分信息
    private Integer browseScore; // 本次浏览获得的积分
    private Long totalBehaviorScore; // 用户对该商品的总行为积分（包含浏览、加购、下单等）
}