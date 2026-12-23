package com.tongxin.smartmall.domain.bo.history;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: BrowsingHistoryQueryBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.history
 * @Date: 2026/4/20
 * @Description: 浏览历史查询BO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BrowsingHistoryQueryBo {

    private Long userId;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
