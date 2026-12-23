package com.tongxin.smartmall.domain.dto.user;

import lombok.Data;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: 29113
 * Date: 2026-04-25
 * Time: 19:17
 */
@Data
public class ProductCommentListDTO {
    /**
     * 当前页
     */
    private Integer  currentPage=1;
    /**
     * 每页显示数量
     */
    private Integer pageSize=10;
    /**
     * 商品id
     */
    private Long productId;
}
