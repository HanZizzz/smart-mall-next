package com.tongxin.smartmall.domain.bo.merchant;

import lombok.Data;

/**
 * @Title: TodoCountsBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.merchant
 * @Date: 2026/4/15
 * @Description: 商家待办统计业务参数BO
 */
@Data
public class TodoCountsBo {
    private Long userId;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private Integer lowStockThreshold = 10;
}
