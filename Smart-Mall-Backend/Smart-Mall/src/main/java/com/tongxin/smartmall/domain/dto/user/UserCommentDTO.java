package com.tongxin.smartmall.domain.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: 29113
 * Date: 2026-04-24
 * Time: 16:12
 */
@Data
public class UserCommentDTO {
    // 商品 ID
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    @NotBlank(message = "评论内容不能为空")
    private String content;

}