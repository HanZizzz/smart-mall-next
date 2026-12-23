package com.tongxin.smartmall.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @Title: BizErrorCodes
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.common.constants
 * @Date: 2026/1/29 21:25
 * @Description: 业务错误码常量类
 * 格式：
 * 	类别.操作.表述方式（用 “_”下划线连接）
 * 	类别.属性.表述方式（用 “_”下划线连接）
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BizErrorCodes {

	/**
	 * 操作类
	 */
	// 验证码错误
	public static final String INVALID_VERIFICATION_CODE = "AUTH.REGISTER.CODE_INVALID";
	// 用户注册信息存入异常
	public static final String REGISTRATION_INFOR_STORED = "USER.REGISTER.INFO_FAIL";
	// 用户重复发送验证码
	public static final String RESEND_VERIFICATION_CODE = "USER.REGISTER.RESEND_CODE";
	// 用户授权未认证
	public static final String PERMISSIONS_UNVERIFIED = "USER.AUTHORIZE.PERMISSIONS_UNVERIFIED";

	// 文件上传失败
	public static final String FILE_UPLOAD_FAILED = "FILE.UPLOAD_FAIL";
	// 上传商品分类图标失败
	public static final String CATEGORY_ICON_UPLOAD_FAILED = "PRODUCT.CATEGORY.ICON.UPLOAD_FAIL";
	// 商品分类添加失败
	public static final String CATEGORY_ADD_FAILED = "PRODUCT.CATEGORY.ADD.FAILED";
	// 商品分类更新失败
	public static final String CATEGORY_UPDATE_FAILED = "PRODUCT.CATEGORY.UPDATE_FAILED";
	// 商品主图上传失败
	public static final String PRODUCT_MAIN_IMG_UPLOAD_FAILED = "PRODUCT.MAIN_IMG.UPLOAD_FAILED";
	// 商品展示图（多图）上传失败
	public static final String PRODUCT_DISPLAY_IMG_UPLOAD_FAILED = "PRODUCT.DISPLAY_IMG.UPLOAD_FAILED";
	// 商品保存失败
	public static final String PRODUCT_SAVE_FAILED = "PRODUCT.SAVE_FAILED";
	// 商品创建失败
	public static final String PRODUCT_CREATE_FAILED = "PRODUCT.CREATE_FAILED";
	// 商品更新失败
	public static final String PRODUCT_UPDATE_FAILED = "PRODUCT.UPDATE_FAILED";
	// 商品权限不足
	public static final String PRODUCT_PERMISSION_DENIED = "PRODUCT.PERMISSION_DENIED";

	// 价格参数冲突
	public static final String PRICE_PARAM_CONFLICT = "PRODUCT.PRICE_PARAM_CONFLICT";

	// 页大小错误
	public static final String PAGE_SIZE_INVALID = "OPERATE.PAGE.SIZE_INVALID";




	/**
	 * 属性类
	 */
	// 用户名不存在
	public static final String USERNAME_NOT_FOUND = "USER.USERNAME.NOT_FOUND";
	// 用户不存在
	public static final String USER_NOT_FOUND = "USER.USERINFO.NOT_FOUND";
	// 用户不存在或已被禁用
	public static final String USER_NOT_EXIST_OR_DISABLED = "USER.USERINFO_NOT_EXIST_OR_DISABLED";
	// 角色不存在
	public static final String ROLE_NOT_FOUND = "ROLE.NOT_FOUND";
	// 角色码不存在
	public static final String ROLE_CODE_NOT_FOUND = "ROLE.CODE.NOT_FOUND";
	// 用户名已存在
	public static final String USERNAME_EXISTS = "USER.USERNAME.EXISTS";
	// 用户邮箱已注册
	public static final String EMAIL_REGISTERED = "USER.EMAIL_EXISTS";
	// 手机号已注册
	public static final String PHONE_REGISTERED = "USER.PHONE_EXISTS";
	// 未找到注册信息
	public static final String REGISTER_INFO_NOT_FOUND = "USER.REGISTER.NOT_FOUND";
	// 登录密码错误
	public static final String USER_LOGIN_PASSWORD_INCORRECT = "USER.LOGIN.INFO_INCORRECT";
	// 用户名或邮箱不能为空
	public static final String USERNAME_OR_MAIL_NOT_BLANK = "USER.USERNAME.EMAIL_NOT_BLANK";
	// 密码不能为空
	public static final String PASSWORD_NOT_BLANK = "USER.PASSWORD.NOT_BLANK";
	// 角色为空
	public static final String ROLE_IS_EMPTY = "ROLE.PARAMETER.NOT_BLANK";
	// 无效角色
	public static final String INVALID_ROLE_CODE = "ROLE.PARAMETER.CODE_INVALID";
	// 无效权限类型
	public static final String INVALID_PERMISSION_CODE = "PERMISSION.PARAMETER.CODE_INVALID";
	// Token无效或已过期（无法分配商品权限）
	public static final String INVALID_TOKEN_OR_HAS_EXPIRED = "USER.TOKEN.INVALID_OR_EXPIRED";


	// 分类名称重复
	public static final String CATEGORY_NAME_DUPLICATE = "PRODUCT.CATEGORY.NAME_DUPLICATE";
	// 分类不存在
	public static final String CATEGORY_NOT_FOUND = "PRODUCT.CATEGORY.NOT_FOUND";
	public static final String CATEGORY_NAME_IS_NULL = "PRODUCT.CATEGORY.NAME_IS_NULL";
	// 分类名称已存在
	public static final String CATEGORY_NAME_EXISTS = "PRODUCT.CATEGORY.NAME_EXISTS";
	public static final String CATEGORY_INVALID_PARAM = "PRODUCT.CATEGORY.INVALID_PARAM";

	// 商品类
	// 参数错误
	public static final String PRODUCT_INVALID_PARAM = "PRODUCT.INVALID_PARAM";
	// 价格区间错误
	public static final String PRICE_RANGE_INVALID = "PRODUCT.PRICE_RANGE_INVALID";
	// 商品id为空
	public static final String PRODUCT_ID_NULL = "PRODUCT.ID_NULL";
	// 未找到该商品
	public static final String PRODUCT_NOT_FOUND = "PRODUCT.INFO_NOT_FOUND";
	// 商品库存不足
	public static final String PRODUCT_STOCK_INSUFFICIENT = "PRODUCT.STOCK.INSUFFICIENT";

	// 地址类
	// 地址不存在
	public static final String ADDRESS_NOT_FOUND = "ADDRESS.NOT_FOUND";
	// 地址归属错误
	public static final String ADDRESS_BELONG_ERROR = "ADDRESS.BELONG.ERROR";

	// 订单类
	// 订单不存在
	public static final String ORDER_NOT_FOUND = "ORDER.NOT_FOUND";
	// 订单状态错误
	public static final String ORDER_STATUS_ERROR = "ORDER.STATUS_ERROR";
	// 订单创建失败
	public static final String ORDER_CREATE_FAILED = "ORDER.CREATE.FAILED";

	// 购物车类
	// 购物车项不存在
	public static final String CART_ITEM_NOT_FOUND = "CART.ITEM.NOT_FOUND";
	// 购物车项数量不足
	public static final String CART_ITEM_QUANTITY_INSUFFICIENT = "CART.ITEM.QUANTITY_INSUFFICIENT";

	// 品牌
	public static final String BRAND_NOT_FOUND = "BRAND.NOT_FOUND";
	public static final String BRAND_CODE_EXISTS = "BRAND.CODE.EXISTS";
	public static final String BRAND_NAME_EXISTS = "BRAND.NAME.EXISTS";

	// 活动
	public static final String ACTIVITY_NOT_FOUND = "ACTIVITY.NOT_FOUND";
	public static final String ACTIVITY_CODE_EXISTS = "ACTIVITY.CODE.EXISTS";
	public static final String ACTIVITY_NOT_ACTIVE = "ACTIVITY.NOT_ACTIVE";
	public static final String ACTIVITY_STOCK_INSUFFICIENT = "ACTIVITY.STOCK.INSUFFICIENT";
	public static final String ACTIVITY_GROUP_NOT_FOUND = "ACTIVITY.GROUP.NOT_FOUND";
	public static final String ACTIVITY_GROUP_FULL = "ACTIVITY.GROUP.FULL";
	public static final String ACTIVITY_GROUP_EXPIRED = "ACTIVITY.GROUP.EXPIRED";

	// SKU
	public static final String SKU_NOT_FOUND = "SKU.NOT_FOUND";
	public static final String SKU_DISABLED = "SKU.DISABLED";
	public static final String SKU_STOCK_INSUFFICIENT = "SKU.STOCK.INSUFFICIENT";
	public static final String SKU_REQUIRED = "SKU.REQUIRED";
	public static final String SKU_CODE_EXISTS = "SKU.CODE.EXISTS";

	// 优惠券
	public static final String COUPON_NOT_FOUND = "COUPON.NOT_FOUND";
	public static final String COUPON_CODE_EXISTS = "COUPON.CODE.EXISTS";
	public static final String COUPON_INVALID = "COUPON.INVALID";
	public static final String COUPON_EXPIRED = "COUPON.EXPIRED";
	public static final String COUPON_DISABLED = "COUPON.DISABLED";
	public static final String COUPON_OUT_OF_STOCK = "COUPON.OUT_OF_STOCK";
	public static final String COUPON_RECEIVE_LIMIT = "COUPON.RECEIVE.LIMIT";
	public static final String COUPON_ALREADY_USED = "COUPON.ALREADY.USED";
	public static final String COUPON_NOT_APPLICABLE = "COUPON.NOT.APPLICABLE";

	// 通用类
	// 参数错误
	public static final String PARAM_ERROR = "PARAM.ERROR";

//	public static final String
}
