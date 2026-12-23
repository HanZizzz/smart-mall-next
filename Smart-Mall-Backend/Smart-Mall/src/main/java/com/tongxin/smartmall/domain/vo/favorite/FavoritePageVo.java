package com.tongxin.smartmall.domain.vo.favorite;

import lombok.Data;

import java.util.List;

/**
 * @Title: FavoritePageVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.favorite
 * @Date: 2026/4/20 20:30
 * @Description: 收藏分页结果VO
 */
@Data
public class FavoritePageVo {

	/**
	 * 总条数
	 */
	private Long total;

	/**
	 * 页码
	 */
	private Integer pageNum;

	/**
	 * 每页条数
	 */
	private Integer pageSize;

	/**
	 * 收藏记录
	 */
	private List<FavoriteItemVo> records;
}
