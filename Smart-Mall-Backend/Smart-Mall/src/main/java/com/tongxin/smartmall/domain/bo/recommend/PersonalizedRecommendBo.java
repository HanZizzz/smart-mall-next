package com.tongxin.smartmall.domain.bo.recommend;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * @Title: PersonalizedRecommendBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.recommend
 * @Date: 2026/3/10 10:00
 * @Description: 个性化推荐业务对象
 */
@Data
@Schema(description = "个性化推荐业务对象")
public class PersonalizedRecommendBo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "返回数量")
    private Integer limit;

    @Schema(description = "IP地址")
    private String ip;

    @Schema(description = "当前用户ID")
    private Long currentUserId;
}
