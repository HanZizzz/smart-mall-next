package com.tongxin.smartmall.domain.vo.history;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Title: BrowsingHistoryPageVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.history
 * @Date: 2026/4/20
 * @Description: 浏览历史分页VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BrowsingHistoryPageVo {

    private List<BrowsingHistoryItemVo> list;

    private Long total;
}
