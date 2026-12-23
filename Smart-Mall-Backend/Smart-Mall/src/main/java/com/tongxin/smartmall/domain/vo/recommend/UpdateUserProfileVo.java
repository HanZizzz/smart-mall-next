package com.tongxin.smartmall.domain.vo.recommend;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * @Title: UpdateUserProfileVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.recommend
 * @Date: 2026/3/10 10:00
 * @Description: 更新用户画像返回值对象
 */
@Data
@Schema(description = "更新用户画像返回值对象")
public class UpdateUserProfileVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "更新状态")
    private String status;

    @Schema(description = "消息")
    private String message;
}
