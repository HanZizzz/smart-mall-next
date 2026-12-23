package com.tongxin.smartmall.common.constants;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @Title: BizConstant
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.common.constants
 * @Date: 2026/1/30 19:41
 * @Description: 业务常量字段
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BizConstant {

	// 分页默认值
	public static class Page {
		public static final Integer DEFAULT_PAGE_NUM = 1; // 默认页码
		public static final Integer DEFAULT_PAGE_SIZE = 10; // 默认页大小
		public static final Integer MAX_PAGE_SIZE = 50; // 最大页大小（防止查全表）
	}

	public static final class Register {
		// 预注册过期时间默认10分钟
		public static final long PRE_REGI_EXPIRE = 10L;

		// 预注册默认时间单位
		public static final TimeUnit PRE_REGI_EXPIRE_UNIT = TimeUnit.MINUTES;
		public static final String BIZ_EMAIL = "biz_email";
	}

	public static final class Auth {

		public static final String TOKEN = "token";
		public static final String AUTHORIZATION = "Authorization";
		public static final String BEARER = "Bearer ";
		public static final int BEARER_LENGTH = 7;
		public static final String USER = "user";
		// 登录默认过期时间7天
		public static final long LOGIN_EXPIRE = 7L;
		// 登录默认过期时间
		public static final TimeUnit LOGIN_EXPIRE_UNIT = TimeUnit.DAYS;
		public static final String WHITE_LIST = "whitelist";
	}

	public static final class Newsletter {
		public static final String KEY_PREFIX = "newsletter";
		public static final String SUBSCRIBERS = "subscribers";
	}

	// ========== 媒体类型 ==========
	public static final class MediaType {
		public static final String APPLICATION_JSON = "application/json";
		public static final String APPLICATION_XML = "application/xml";
		public static final String APPLICATION_FORM_URLENCODED = "application/x-www-form-urlencoded";
	}

	/**
	 * 路径参数
	 */
	public static final class PathParam {
		public static final String UPLOADS = "uploads";
		public static final String ICON = "icon";
		public static final String FILE = "file";
		public static final String IMAGE = "image";
		public static final String AVATAR = "avatar";

		public static final String[] ICON_COMPLETE_PATH = {UPLOADS, ICON};
		public static final String[] FILE_COMPLETE_PATH = {UPLOADS, FILE};
		public static final String[] IMAGE_COMPLETE_PATH = {UPLOADS, IMAGE};
		public static final String[] AVATAR_COMPLETE_PATH = {UPLOADS, AVATAR};
	}

	// ========== 账号状态 ==========
	public static final class accStatus {
		public static final byte DISABLE = 0;
		public static final byte ENABLE = 1;
		public static final String DISABLE_STRING = String.valueOf(DISABLE);
		public static final String ENABLE_STRING = String.valueOf(ENABLE);
	}

	// ========== Swagger ==========
	public static final class Swagger {
		public static final String OK = "200";

		public static final String BAD_REQUEST = "400";

		public static final String UNAUTHORIZED = "401";// 未授权

		public static final String FORBIDDEN = "403";// 禁止

		// Schema 的 type 类型常量（严格遵循 OpenAPI 3.0 规范）
		public static final String TYPE_OBJECT = "object";    // 对象类型
		public static final String TYPE_STRING = "string";    // 字符串类型
		public static final String TYPE_INTEGER = "integer";  // 整数类型
		public static final String TYPE_NUMBER = "number";    // 数字类型（含小数）
		public static final String TYPE_BOOLEAN = "boolean";  // 布尔类型
		public static final String TYPE_ARRAY = "array";      // 数组类型
		public static final String TYPE_NULL = "null";        // 空类型
	}

	public static final class Dictionary {
		public static final String PRODUCT_STATUS = "product_status";
		public static final String ORDER_STATUS = "order_status";
		public static final String PAYMENT_METHOD = "payment_method";
		public static final String GENDER = "gender";
		public static final String USER_STATUS = "user_status";
		public static final String AUDIT_RESULT = "audit_result";
		public static final String PATH_PARAM = "path_param";


		public static final List<String> UNAUTHORISED_ACCESS = List.of(PATH_PARAM);
	}

	public static final class ProductCategory {
		public static final String ID = "id";
		public static final String NAME = "name";
		public static final String PARENT_ID = "parent_id";
		public static final String LEVEL = "level";
		public static final String SORT = "sort";
		public static final String ICON = "icon";
		public static final String STATUS = "status";
		public static final String UPDATE_TIME = "update_time";
		public static final String UNKNOWN_PARENT = "未知父类";

		// 分类等级
		public static final byte LEVEL_TOP = 1;

		public static final long ROOT_PARENT_ID = 0L;

//		public static final long top_parent = Long.parseLong(null);
		public static final int SORT_DEFAULT = 0;
		public static final byte ENABLE = 1;
		public static final byte DISABLE = 0;
	}

	public static final class Product {

		public static final String STRING_ENABLE = "1";
		public static final String STRING_DISABLE = "0";

		public static final Byte STATUS_ENABLE = 1; // 上架
		public static final Byte STATUS_DISABLE = 0; // 下架

//		public static final byte ENABLE = 1;
//		public static final byte DISABLE = 0;

		public static final String UNKNOWN = "未知";
	}

	public static final class ProductManagement {

		public static final String AUTO_ALLOC_PERMISSION = "商品创建时自动分配权限";


		/**
		 * 管理权限类型枚举
		 */
		@Getter
		@AllArgsConstructor
		public enum ManagementTypeEnum {
    FULL_AUTHORITY(1, "全权限（编辑+删除+上下架）"),
    ONLY_EDIT(2, "仅编辑"),
    ONLY_VIEW(3, "仅查看"),
    ONLY_SHELF(4, "仅上下架"),
    INVENTORY_MANAGEMENT(5, "库存管理"),
    ADMIN(6, "管理员权限"),
    SUPER_ADMIN(7, "超级管理员权限"),
    ;

			private final Integer code;
			private final String desc;

			// 根据编码获取枚举
			public static ManagementTypeEnum getByCode(Integer code) {
				for (ManagementTypeEnum type : values()) {
					if (type.getCode().equals(code)) {
						return type;
					}
				}
				return null;
			}
		}

		/**
		 * 权限状态枚举
		 */
		@Getter
		@AllArgsConstructor
		public enum StatusEnum {
			DISABLE(0, "禁用"),
			ENABLE(1, "启用"),
			;

			private final Integer code;
			private final String desc;

			public static StatusEnum getByCode(Integer code) {
				for (StatusEnum status : values()) {
					if (status.getCode().equals(code)) {
						return status;
					}
				}
				return null;
			}
		}

	}
}
