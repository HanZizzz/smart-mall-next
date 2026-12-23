package com.tongxin.smartmall.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @Title: EmailErrorCode
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.common.constants
 * @Date: 2026/1/31 16:10
 * @Description: 邮箱错误码常量类
 * 格式：
 * 	类别.操作.表述方式（用 “_”下划线连接）
 * 	类别.属性.表述方式（用 “_”下划线连接）
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class EmailErrorCode {
	/**
	 * 邮件发送错误
	 */
	public static final String EMAIL_SEND_FAIL = "EMAIL.SEND_FAIL";

	/**
	 * 邮件地址格式错误
	 */
	public static final String EMAIL_FORMAT_ERROR = "EMAIL_002";

	/**
	 * 邮件发送频率过高
	 */
	public static final String EMAIL_RATE_LIMIT = "EMAIL_003";

	/**
	 * 邮件发送超时
	 */
	public static final String EMAIL_TIMEOUT = "EMAIL_004";

	/**
	 * 邮件配置错误
	 */
	public static final String EMAIL_CONFIG_ERROR = "EMAIL_005";

	/**
	 * 邮件内容错误
	 */
	public static final String EMAIL_CONTENT_ERROR = "EMAIL_006";

	/* ****************** 验证码相关错误码 ****************** */

	/**
	 * 验证码生成错误
	 */
	public static final String VERIFICATION_CODE_GENERATE_ERROR = "EMAIL_101";

	/**
	 * 验证码发送失败
	 */
	public static final String VERIFICATION_CODE_SEND_ERROR = "EMAIL_102";

	/**
	 * 验证码已过期
	 */
	public static final String VERIFICATION_CODE_EXPIRED = "EMAIL_103";

	/**
	 * 验证码不匹配
	 */
	public static final String VERIFICATION_CODE_MISMATCH = "EMAIL_104";

	/**
	 * 验证码尝试次数超限
	 */
	public static final String VERIFICATION_CODE_ATTEMPTS_EXCEEDED = "EMAIL_105";

	/**
	 * 验证码已使用
	 */
	public static final String VERIFICATION_CODE_ALREADY_USED = "EMAIL_106";

	/* ****************** 模板相关错误码 ****************** */

	/**
	 * 邮件模板不存在
	 */
	public static final String TEMPLATE_NOT_FOUND = "EMAIL_201";

	/**
	 * 模板渲染错误
	 */
	public static final String TEMPLATE_RENDER_ERROR = "EMAIL_202";

	/**
	 * 模板参数缺失
	 */
	public static final String TEMPLATE_PARAM_MISSING = "EMAIL_203";

	/* ****************** 附件相关错误码 ****************** */

	/**
	 * 附件上传失败
	 */
	public static final String ATTACHMENT_UPLOAD_ERROR = "EMAIL_301";

	/**
	 * 附件大小超限
	 */
	public static final String ATTACHMENT_SIZE_EXCEEDED = "EMAIL_302";

	/**
	 * 附件格式不支持
	 */
	public static final String ATTACHMENT_FORMAT_UNSUPPORTED = "EMAIL_303";

	/**
	 * 附件数量超限
	 */
	public static final String ATTACHMENT_COUNT_EXCEEDED = "EMAIL_304";

	/* ****************** 批量发送错误码 ****************** */

	/**
	 * 批量邮件发送部分失败
	 */
	public static final String BATCH_SEND_PARTIAL_FAILURE = "EMAIL_401";

	/**
	 * 批量邮件发送全部失败
	 */
	public static final String BATCH_SEND_ALL_FAILURE = "EMAIL_402";

	/**
	 * 收件人列表为空
	 */
	public static final String RECIPIENT_LIST_EMPTY = "EMAIL_403";

	/**
	 * 收件人数量超限
	 */
	public static final String RECIPIENT_COUNT_EXCEEDED = "EMAIL_404";

	/* ****************** 黑名单/白名单相关 ****************** */

	/**
	 * 邮箱在黑名单中
	 */
	public static final String EMAIL_IN_BLACKLIST = "EMAIL_501";

	/**
	 * 邮箱不在白名单中
	 */
	public static final String EMAIL_NOT_IN_WHITELIST = "EMAIL_502";

	/**
	 * 域名被阻止
	 */
	public static final String DOMAIN_BLOCKED = "EMAIL_503";

	/* ****************** 异步任务相关 ****************** */

	/**
	 * 异步邮件任务提交失败
	 */
	public static final String ASYNC_TASK_SUBMIT_ERROR = "EMAIL_601";

	/**
	 * 异步邮件任务执行超时
	 */
	public static final String ASYNC_TASK_TIMEOUT = "EMAIL_602";

	/**
	 * 异步邮件任务被拒绝
	 */
	public static final String ASYNC_TASK_REJECTED = "EMAIL_603";

	/**
	 * 异步邮件任务中断
	 */
	public static final String ASYNC_TASK_INTERRUPTED = "EMAIL_604";

	/* ****************** 业务特定错误码 ****************** */

	/**
	 * 用户注册验证码发送失败
	 */
	public static final String REGISTER_VERIFICATION_SEND_ERROR = "EMAIL_701";

	/**
	 * 密码重置验证码发送失败
	 */
	public static final String PASSWORD_RESET_VERIFICATION_SEND_ERROR = "EMAIL_702";

	/**
	 * 登录验证码发送失败
	 */
	public static final String LOGIN_VERIFICATION_SEND_ERROR = "EMAIL_703";

	/**
	 * 账户激活邮件发送失败
	 */
	public static final String ACCOUNT_ACTIVATION_SEND_ERROR = "EMAIL_704";

	/**
	 * 订单确认邮件发送失败
	 */
	public static final String ORDER_CONFIRMATION_SEND_ERROR = "EMAIL_705";

	/**
	 * 发货通知邮件发送失败
	 */
	public static final String SHIPPING_NOTIFICATION_SEND_ERROR = "EMAIL_706";

	/**
	 * 营销邮件发送失败
	 */
	public static final String MARKETING_EMAIL_SEND_ERROR = "EMAIL_707";
}
