package com.tongxin.smartmall.domain.bo.activity;

import com.tongxin.smartmall.domain.vo.cart.CartVo;
import lombok.Data;

import java.util.List;

@Data
public class ActivityCheckoutBo {
	private Long userId;
	private List<CartVo> cartItems;
	private Long activityId;
	private String groupNo;
	private String orderNo;
}
