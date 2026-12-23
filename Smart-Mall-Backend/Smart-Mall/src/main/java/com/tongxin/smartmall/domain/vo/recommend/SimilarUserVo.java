package com.tongxin.smartmall.domain.vo.recommend;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Title: SimilarUserVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.recommend
 * @Date: 2026/3/10 10:00
 * @Description: 相似用户返回值对象
 */
@Data
@Schema(description = "相似用户返回值对象")
public class SimilarUserVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "用户邮箱")
    private String email;

    @Schema(description = "相似度")
    private Double similarity;

    @Schema(description = "相似用户列表")
    private List<SimilarUserVo> similarUsers;
}
