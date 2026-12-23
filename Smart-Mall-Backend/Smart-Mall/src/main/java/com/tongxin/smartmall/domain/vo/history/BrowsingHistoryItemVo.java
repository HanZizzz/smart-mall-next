package com.tongxin.smartmall.domain.vo.history;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: BrowsingHistoryItemVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.history
 * @Date: 2026/4/20
 * @Description: 浏览历史条目VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BrowsingHistoryItemVo {

    private Long productId;

    private String productName;

    private String productImage;

    private LocalDateTime lastBrowseTime;
}
