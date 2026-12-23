package com.tongxin.smartmall.domain.bo.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: OrderQueryBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.order
 * @Date: 2026/3/10 15:30
 * @Description: 订单查询BO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderQueryBo {
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 订单状态
     */
    private Integer status;
    
    /**
     * 页码（默认1）
     */
    private Integer pageNum = 1;
    
    /**
     * 每页大小（默认10）
     */
    private Integer pageSize = 10;
}
