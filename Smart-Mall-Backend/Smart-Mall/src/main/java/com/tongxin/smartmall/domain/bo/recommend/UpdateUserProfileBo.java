package com.tongxin.smartmall.domain.bo.recommend;

import lombok.Data;

/**
 * @Title: UpdateUserProfileBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.recommend
 * @Date: 2026/3/7 8:33
 * @Description: 更新用户画像BO
 */
@Data
public class UpdateUserProfileBo {

    private Long userId;
    private String ip;
}
