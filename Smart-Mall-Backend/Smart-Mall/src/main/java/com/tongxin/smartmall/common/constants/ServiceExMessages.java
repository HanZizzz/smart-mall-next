package com.tongxin.smartmall.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @Title: ServiceExMessages
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.common.enums
 * @Date: 2026/1/29 9:19
 * @Description: 服务异常信息类
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ServiceExMessages {
	/**
	 * 服务异常
	 */
	// 操作类
	public static final String INVALID_VERIFICATION_CODE = "验证码错误";
	public static final String REGISTRATION_INFO_STORED_FAIL = "用户注册信息错误！";
	public static final String RESEND_VERIFICATION_CODE = "请勿重复发送验证码！";
	// 用户授权未认证
	public static final String PERMISSIONS_UNVERIFIED = "用户授权未认证！";

	public static final String FILE_UPLOAD_FAILED = "文件上传失败！";
	public static final String CATEGORY_ICON_UPLOAD_FAILED = "上传商品分类图标失败！";

	public static final String CATEGORY_ADD_FAILED = "商品分类添加失败！";
	public static final String CATEGORY_UPDATE_FAILED = "商品分类更新失败！";
	public static final String PRODUCT_MAIN_IMG_UPLOAD_FAILED = "商品主图上传失败！";
	public static final String PRODUCT_DISPLAY_IMG_UPLOAD_FAILED = "商品展示图上传失败！";
	public static final String PRODUCT_SAVE_FAILED = "商品保存失败！";
	public static final String PRODUCT_CREATE_FAILED = "商品创建失败！";
	public static final String PRODUCT_UPDATE_FAILED = "商品更新失败！";
	public static final String PRODUCT_PERMISSION_DENIED = "商品权限不足！";
	public static final String PRICE_PARAM_CONFLICT = "价格参数冲突";
	public static final String PAGE_SIZE_INVALID = "页大小错误！";


	public static final String DATA_CONVERSION_FAILED = "数据转换失败！";



	// 属性类
	public static final String USERNAME_NOT_FOUND = "用户名不存在！";
	public static final String USER_NOT_FOUND = "用户不存在！";
	public static final String USER_NOT_EXIST_OR_DISABLED = "用户不存在或已被禁用！";
	public static final String ROLE_NOT_FOUND = "角色不存在！";
	public static final String ROLE_CODE_NOT_FOUND = "角色码不存在！";
	public static final String USERNAME_EXISTS = "用户名已存在！";

	public static final String EMAIL_REGISTERED = "邮箱已被注册！";
	public static final String PHONE_REGISTERED = "手机号已被注册！";
	public static final String REGISTER_INFO_NOT_FOUND = "未找到注册信息！";
	// 登录密码错误
	public static final String USER_LOGIN_PASSWORD_INCORRECT = "用户名或密码错误！";
	public static final String USERNAME_OR_MAIL_NOT_BLANK = "用户名或邮箱不能为空！";
	public static final String PASSWORD_NOT_BLANK = "密码不能为空！";
	public static final String ROLE_IS_EMPTY = "角色为空！";
	public static final String INVALID_ROLE_CODE = "无效角色！";
	public static final String INVALID_PERMISSION_CODE = "无效权限类型！";
	// Token无效或已过期（无法分配商品权限）
	public static final String INVALID_TOKEN_OR_HAS_EXPIRED = "Token无效或已过期！";
	public static final String CATEGORY_NAME_ALREADY_EXISTS_UNDER_SAME_PARENT = "同一父类下的类别名称已存在！";
	public static final String CATEGORY_NOT_FOUND = "分类不存在！";
	public static final String CATEGORY_NAME_EXISTS = "分类名称已存在！";
	// 父分类不能是自身 | 父分类不存在
	public static final String INVALID_PARAM = "参数错误！";

	// 商品类
	public static final String PRODUCT_INVALID_PARAM = "参数错误！";
	public static final String PRICE_RANGE_INVALID = "价格区间错误！";

	public static final String PRODUCT_NOT_FOUND = "未找到该商品";

	// 地址类
	public static final String ADDRESS_NOT_FOUND = "地址不存在：";

	// 订单类
	public static final String ORDER_NOT_FOUND = "订单不存在：";
	public static final String ORDER_STATUS_ERROR = "订单状态错误：";

	// 购物车类
	public static final String CART_ITEM_NOT_FOUND = "购物车商品不存在：";

	// 品牌
	public static final String BRAND_NOT_FOUND = "品牌不存在";
	public static final String BRAND_CODE_EXISTS = "品牌编码已存在";
	public static final String BRAND_NAME_EXISTS = "品牌名称已存在";

	// 活动
	public static final String ACTIVITY_NOT_FOUND = "活动不存在";
	public static final String ACTIVITY_CODE_EXISTS = "活动编码已存在";
	public static final String ACTIVITY_NOT_ACTIVE = "活动未开始或已结束";
	public static final String ACTIVITY_STOCK_INSUFFICIENT = "活动库存不足";
	public static final String ACTIVITY_GROUP_NOT_FOUND = "拼团不存在";
	public static final String ACTIVITY_GROUP_FULL = "该团已满员";
	public static final String ACTIVITY_GROUP_EXPIRED = "拼团已过期";

	// SKU
	public static final String SKU_NOT_FOUND = "SKU不存在或已下架";
	public static final String SKU_DISABLED = "SKU已禁用";
	public static final String SKU_STOCK_INSUFFICIENT = "SKU库存不足";
	public static final String SKU_REQUIRED = "请选择商品规格（SKU）";
	public static final String SKU_CODE_EXISTS = "SKU编码已存在";

	// 优惠券
	public static final String COUPON_NOT_FOUND = "优惠券不存在或已失效";
	public static final String COUPON_CODE_EXISTS = "券码已存在";
	public static final String COUPON_INVALID = "优惠券配置无效";
	public static final String COUPON_TIME_INVALID = "优惠券生效时间无效";
	public static final String COUPON_EXPIRED = "优惠券不在有效期内";
	public static final String COUPON_DISABLED = "优惠券已禁用";
	public static final String COUPON_OUT_OF_STOCK = "优惠券已领完";
	public static final String COUPON_RECEIVE_LIMIT = "已达到该券领取上限";
	public static final String COUPON_ALREADY_USED = "优惠券已使用";
	public static final String COUPON_NOT_APPLICABLE = "订单金额未满足优惠券使用条件";

	// 通用类
	public static final String PARAM_ERROR = "参数错误！";
}
