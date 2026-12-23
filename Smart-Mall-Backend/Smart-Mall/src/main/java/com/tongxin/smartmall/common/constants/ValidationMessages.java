package com.tongxin.smartmall.common.constants;


import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @Title: ValidationMessages
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.enums
 * @Date: 2026/1/28 19:04
 * @Description: 业务信息枚举类
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ValidationMessages {

	public static final String ID_REQUIRED = "id不能为null！";
	public static final String USER_ID_IS_NULL = "用户id不能为null！";

	public static final String USERNAME_IS_EMPTY = "用户名不能为空！";
	public static final String USERNAME_INVALID = "用户名格式错误！应为6-20位字母、数字或下划线！";

	public static final String PASSWORD_IS_EMPTY = "密码不能为空！";
	public static final String PASSWORD_INVALID = "密码格式错误！应为8-16位，包含字母和数字！";

	public static final String PHONE_IS_EMPTY = "手机号不能为空！";
	public static final String PHONE_INVALID = "手机号格式错误！";

	public static final String NICKNAME_IS_EMPTY = "昵称不能为空！";
	public static final String NICKNAME_INVALID = "昵称长度应为1-8个字符！";

	public static final String CODE_IS_EMPTY = "验证码不能为空！";
	public static final String CODE_INVALID = "验证码应为6位字符！";

	public static final String EMAIL_INVALID = "邮箱格式错误！";
	public static final String NEWSLETTER_EMAIL_IS_EMPTY = "订阅邮箱不能为空！";
	public static final String CONTACT_NAME_IS_EMPTY = "联系人姓名不能为空！";
	public static final String CONTACT_NAME_TOO_LONG = "联系人姓名长度不能超过50个字符！";
	public static final String CONTACT_EMAIL_IS_EMPTY = "联系人邮箱不能为空！";
	public static final String CONTACT_SUBJECT_IS_EMPTY = "留言主题不能为空！";
	public static final String CONTACT_SUBJECT_TOO_LONG = "留言主题长度不能超过120个字符！";
	public static final String CONTACT_MESSAGE_IS_EMPTY = "留言内容不能为空！";
	public static final String CONTACT_MESSAGE_TOO_LONG = "留言内容长度不能超过2000个字符！";
	public static final String ROLE_IS_EMPTY = "角色不能为空！";


	public static final String CATEGORY_NAME_IS_EMPTY = "类别名不能为空！";
	public static final String CATEGORY_NAME_IS_NULL = "类别名不能为null！";
	public static final String CATEGORY_PAGE_NUM_IS_NULL = "页码不能为null！";
	public static final String CATEGORY_PAGE_SIZE_IS_NULL = "每页条数不能为null！";
	public static final String CATEGORY_PAGE_NUM_INVALID = "页码必须是大于等于1的正整数！";
	public static final String CATEGORY_PAGE_SIZE_INVALID = "每页条数必须是大于等于1的正整数";
	public static final String HOT_CATEGORY_SORT_BY_INVALID = "热门分类排序参数非法，仅支持 sales/views！";
	public static final String HOT_CATEGORY_TOP_PRODUCT_LIMIT_IS_NULL = "热门商品返回数量不能为null！";
	public static final String HOT_CATEGORY_TOP_PRODUCT_LIMIT_INVALID = "热门商品返回数量必须大于等于1！";

	public static final String PAGE_NUM_IS_NULL = "页码不能为null！";
	public static final String PAGE_SIZE_IS_NULL = "每页条数不能为null！";
	public static final String PAGE_NUM_INVALID = "页码必须是大于等于1的正整数！";
	public static final String PAGE_SIZE_INVALID = "页码大小必须是大于1的正整数！";


	public static final String PRICE_MUST_BE_POSITIVE = "价格必须为正数！";
	public static final String MIN_PRICE_MUST_BE_POSITIVE = "最低价格必须为正数！";
	public static final String MAX_PRICE_MUST_BE_POSITIVE = "最高价必须为正数！";

	// 地址相关验证消息
	public static final String RECIPIENT_IS_EMPTY = "收件人不能为空！";
	public static final String RECIPIENT_INVALID = "收件人格式错误！";
//	public static final String PHONE_IS_EMPTY = "手机号不能为空！";
//	public static final String PHONE_INVALID = "手机号格式错误！";
	public static final String PROVINCE_IS_EMPTY = "省份不能为空！";
	public static final String CITY_IS_EMPTY = "城市不能为空！";
	public static final String DISTRICT_IS_EMPTY = "区县不能为空！";
	public static final String DETAIL_ADDRESS_IS_EMPTY = "详细地址不能为空！";
	public static final String DETAIL_ADDRESS_INVALID = "详细地址格式错误！";


	// 订单
	public static final String PRODUCT_ID_IS_NULL = "商品id不能为空！";
	public static final String FAVORITE_PRODUCT_ID_IS_NULL = "收藏商品id不能为空！";
	public static final String ORDER_ID_IS_NULL = "订单id不能为空！";
	public static final String MERCHANT_DASHBOARD_PERIOD_INVALID = "统计周期参数非法，仅支持 day/week/month！";
	public static final String MERCHANT_DASHBOARD_GROUP_BY_INVALID = "分组维度参数非法，仅支持 day/week/month！";
	public static final String MERCHANT_ANALYTICS_PERIOD_INVALID = "分析周期参数非法，仅支持 month/week/year！";

}
