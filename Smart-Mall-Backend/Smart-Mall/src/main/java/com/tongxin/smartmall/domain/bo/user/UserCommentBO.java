package com.tongxin.smartmall.domain.bo.user;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Title: UserCommentBO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.user
 * @Date: 2026/4/24 16:35
 * @Description: 用户评论业务对象
 */
@Data
public class UserCommentBO {
    // 评论ID
    private Long id;
    // 商品ID
    private Long productId;
    // 评论内容
    private String content;
    /** 晒图 JSON 数组字符串 */
    private String images;
    // 用户ID
    private Long userId;
    // 用户名
    private String username;
    // 头像
    private String avatar;
    // IP地址
    private String ip;
    // 状态
    private Byte status;
    // 创建时间
    private LocalDateTime createTime;
    // 更新时间
    private LocalDateTime updateTime;
}
