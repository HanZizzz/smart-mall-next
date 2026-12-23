package com.tongxin.smartmall.common.constants;

import com.tongxin.smartmall.exceptions.BusinessException;
import lombok.*;

/**
 * @Title: BehaviourConst
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.common.constants
 * @Date: 2026/2/11 20:56
 * @Description: 行为枚举类
 */
@Data
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BehaviourConst {

	/** 浏览 */
	private static final class Browse {
		public static final byte TYPE = 1;
		public static final byte SCORE = 1;
		public static final String OPERATION = "browse";
	}

	/** 加购 */
	private static final class AddCart {
		public static final byte TYPE = 2;
		public static final byte SCORE = 3;
		public static final String OPERATION = "addCart";
	}

	/** 收藏 */
	private static final class Favorite {
		public static final byte TYPE = 2;
		public static final byte SCORE = 3;
		public static final String OPERATION = "favorite";
	}

	/** 下单 */
	private static final class PlaceOrder {
		public static final byte TYPE = 3;
		public static final byte SCORE = 5;
		public static final String OPERATION = "placeOrder";
	}

	/** 评分 */
	private static final class Rating {
		public static final byte TYPE = 4;
		public static final byte SCORE = 4;
		public static final String OPERATION = "rating";
	}

	/** 评论 */
	private static final class Comment {
		public static final byte TYPE = 5;
		public static final byte SCORE = 4;
		public static final String OPERATION = "comment";
	}

	@Getter
	public enum Type {
		Browse(BehaviourConst.Browse.TYPE,
				BehaviourConst.Browse.SCORE,
				BehaviourConst.Browse.OPERATION),
		AddCart(BehaviourConst.AddCart.TYPE,
				BehaviourConst.AddCart.SCORE,
				BehaviourConst.AddCart.OPERATION),
		Favorite(BehaviourConst.Favorite.TYPE,
				BehaviourConst.Favorite.SCORE,
				BehaviourConst.Favorite.OPERATION),
		PlaceOrder(BehaviourConst.PlaceOrder.TYPE,
				BehaviourConst.PlaceOrder.SCORE,
				BehaviourConst.PlaceOrder.OPERATION),
		Rating(BehaviourConst.Rating.TYPE,
				BehaviourConst.Rating.SCORE,
				BehaviourConst.Rating.OPERATION),
		Comment(BehaviourConst.Comment.TYPE,
				BehaviourConst.Comment.SCORE,
				BehaviourConst.Comment.OPERATION),
		;

		public final byte TYPE;
		public final byte SCORE;
		public final String OPERATION;

		Type(byte type, byte score, String operation) {
			this.TYPE = type;
			this.SCORE = score;
			this.OPERATION = operation;
		}
	}

	public static byte behaviourMapping(String behaviorType){
		return switch (behaviorType) {
			case Browse.OPERATION -> Browse.TYPE;
			case AddCart.OPERATION -> AddCart.TYPE;
			case Favorite.OPERATION -> Favorite.TYPE;
			case PlaceOrder.OPERATION -> PlaceOrder.TYPE;
			case Rating.OPERATION -> Rating.TYPE;
			case Comment.OPERATION -> Comment.TYPE;
			default -> throw new BusinessException("不支持的行为类型：" + behaviorType);
		};
	}


	// 根据订单状态变更映射交互类型
	public static Type getByOrderStatusChange(OrderStatusConstant.OrderStatusEnum current,
											  OrderStatusConstant.OrderStatusEnum target) {
		if (target == OrderStatusConstant.OrderStatusEnum.CREATED && current == null) {
			return Type.PlaceOrder; // 下单（初始创建）
		} else if (current == OrderStatusConstant.OrderStatusEnum.CREATED
				&& target == OrderStatusConstant.OrderStatusEnum.PENDING_PAYMENT) {
			return Type.PlaceOrder; // 订单确认
		} else if (current == OrderStatusConstant.OrderStatusEnum.PENDING_PAYMENT
				&& target == OrderStatusConstant.OrderStatusEnum.PENDING_DELIVERY) {
			return Type.PlaceOrder; // 支付成功，确认下单行为
		} else if (current == OrderStatusConstant.OrderStatusEnum.PENDING_RECEIPT
				&& target == OrderStatusConstant.OrderStatusEnum.COMPLETED) {
			return Type.PlaceOrder; // 确认收货，强化下单行为得分
		}
		return null;
	}
}
