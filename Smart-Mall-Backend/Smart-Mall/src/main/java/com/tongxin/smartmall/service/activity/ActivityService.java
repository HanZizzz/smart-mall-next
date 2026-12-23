package com.tongxin.smartmall.service.activity;

import com.tongxin.smartmall.domain.bo.activity.ActivityCheckoutBo;
import com.tongxin.smartmall.domain.bo.activity.ActivityCheckoutResultBo;
import com.tongxin.smartmall.domain.bo.activity.ActivityCreateBo;
import com.tongxin.smartmall.domain.entity.OrderItem;
import com.tongxin.smartmall.domain.vo.activity.ActivityVo;

import java.util.List;

public interface ActivityService {

	ActivityVo create(ActivityCreateBo bo);

	List<ActivityVo> listForAdmin();

	List<ActivityVo> listActive(Byte activityType);

	List<ActivityVo> listActiveForProduct(Long productId);

	ActivityCheckoutResultBo applyOnCheckout(ActivityCheckoutBo bo);

	void onOrderPaid(Long activityId, String groupNo, List<OrderItem> orderItems, boolean flashStockAlreadyReserved);

	/** 秒杀占位：原子增加 sold_count */
	void reserveFlashSaleStock(Long activityId, int quantity);

	/** 释放秒杀占位（超时/取消） */
	void releaseFlashSaleStock(Long activityId, int quantity);
}
