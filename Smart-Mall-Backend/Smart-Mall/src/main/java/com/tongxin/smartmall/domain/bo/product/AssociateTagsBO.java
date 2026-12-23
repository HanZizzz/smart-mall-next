package com.tongxin.smartmall.domain.bo.product;

import lombok.Data;

import java.util.List;

/**
 * @Title: AssociateTagsBO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.product
 * @Date: 2026/3/5 22:10
 * @Description: 给商品关联标签的业务对象
 */
@Data
public class AssociateTagsBO {

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 标签ID列表
     */
    private List<Long> tagIds;

    /**
     * 操作用户ID
     */
    private Long userId;

    /**
     * 客户端IP
     */
    private String clientIp;
}
