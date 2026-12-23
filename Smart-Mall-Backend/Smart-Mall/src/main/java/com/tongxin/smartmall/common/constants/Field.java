package com.tongxin.smartmall.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: Field
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.common.constants
 * @Date: 2026/2/1 17:09
 * @Description: 字段常量（按表分组）
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Field {
	// ========== 用户相关 ==========
	public static final class User {
		public static final String ID = "id";
		public static final String USERNAME = "username";
		public static final String PASSWORD = "password";
		public static final String EMAIL = "email";
		public static final String PHONE = "phone";
		public static final String NICKNAME = "nickname";
		public static final String AVATAR = "avatar";
		public static final String GENDER = "gender";
		public static final String BIRTHDAY = "birthday";
		public static final String STATUS = "status";
		public static final String CREATE_TIME = "createTime";
		public static final String UPDATE_TIME = "updateTime";
		public static final String LAST_LOGIN_TIME = "lastLoginTime";
	}

	public static final class UserRole {
		public static final String ID = "id";
		public static final String USER_ID = "userId";
		public static final String ROLE_ID = "roleId";
	}

	public static final class Role {
		public static final String ID = "id";
		public static final String ROLE_NAME = "roleName";
		public static final String ROLE_CODE = "roleCode";
		public static final String DESCRIPTION = "description";
		public static final String CREATE_TIME = "createTime";
		public static final String UPDATE_TIME = "updateTime";
	}

	public static final class Permission {
		public static final String ID = "id";
		public static final String PERMISSION_NAME = "permissionName";
		public static final String PERMISSION_CODE = "permissionCode";
		public static final String PERMISSION_TYPE = "permissionType";
		public static final String CREATE_TIME = "createTime";
		public static final String UPDATE_TIME = "updateTime";
	}

	public static final class RolePermission {
		public static final String ID = "id";
		public static final String ROLE_ID = "roleId";
		public static final String PERMISSION_ID = "permissionId";
	}

	public static final class UserAddress {
		public static final String ID = "id";
		public static final String USER_ID = "userId";
		public static final String RECIPIENT = "recipient";
		public static final String PHONE = "phone";
		public static final String PROVINCE = "province";
		public static final String CITY = "city";
		public static final String DISTRICT = "district";
		public static final String DETAIL_ADDRESS = "detailAddress";
		public static final String AS_DEFAULT = "asDefault";
		public static final String CREATE_TIME = "createTime";
		public static final String UPDATE_TIME = "updateTime";
	}

	// ========== 商品相关 ==========
	public static final class ProductCategories {
		public static final String ID = "id";
		public static final String NAME = "name";
		public static final String PARENT_ID = "parentId";
		public static final String LEVEL = "level";
		public static final String SORT = "sort";
		public static final String ICON = "icon";
		public static final String STATUS = "status";
		public static final String CREATE_TIME = "createTime";
		public static final String UPDATE_TIME = "updateTime";
	}

	public static final class Product {
		public static final String ID = "id";
		public static final String NAME = "name";
		public static final String SPU_CODE = "spuCode";
		public static final String DESCRIPTION = "description";
		public static final String PRICE = "price";
		public static final String ORIGINAL_PRICE = "originalPrice";
		public static final String STOCK = "stock";
		public static final String SALES_VOLUME = "salesVolume";
		public static final String CATEGORY = "category";
		public static final String CATEGORY_ID = "categoryId";
		public static final String BRAND = "brand";
		public static final String MAIN_IMAGE = "mainImage";
		public static final String IMAGES = "images";
		public static final String STATUS = "status";
		public static final String CREATE_TIME = "createTime";
		public static final String UPDATE_TIME = "updateTime";
	}

	public static final class ProductManagement {
		/** 主键ID */
		public static final String ID = "id";
		/** 关联用户ID（谁可以管理） */
		public static final String USER_ID = "userId";
		/** 关联商品ID（管理哪个商品） */
		public static final String PRODUCT_ID = "productId";
		/** 管理权限类型 */
		public static final String MANAGEMENT_TYPE = "managementType";
		/** 权限状态：0=禁用 1=启用 */
		public static final String STATUS = "status";
		/** 创建人ID（记录谁分配的权限） */
		public static final String CREATE_BY = "createBy";
		/** 权限创建时间 */
		public static final String CREATE_TIME = "createTime";
		/** 权限更新时间 */
		public static final String UPDATE_TIME = "updateTime";
		/** 备注 */
		public static final String REMARK = "remark";
	}

	// ========== 订单相关 ==========
	public static final class OrderInfo {
		public static final String ID = "id";
		public static final String ORDER_NO = "orderNo";
		public static final String USER_ID = "userId";
		public static final String ADDRESS_ID = "addressId";
		public static final String TOTAL_AMOUNT = "totalAmount";
		public static final String ACTUAL_AMOUNT = "actualAmount";
		public static final String DISCOUNT_AMOUNT = "discountAmount";
		public static final String PAYMENT_METHOD = "paymentMethod";
		public static final String PAYMENT_STATUS = "paymentStatus";
		public static final String ORDER_STATUS = "orderStatus";
		public static final String SHIPPING_ADDRESS = "shippingAddress";
		public static final String SHIPPING_PHONE = "shippingPhone";
		public static final String SHIPPING_NAME = "shippingName";
		public static final String TRACKING_NO = "trackingNo";
		public static final String REMARK = "remark";
		public static final String CREATE_TIME = "createTime";
		public static final String UPDATE_TIME = "updateTime";
		public static final String PAID_TIME = "paidTime";
		public static final String SHIPPED_TIME = "shippedTime";
		public static final String COMPLETED_TIME = "completedTime";
		public static final String CANCEL_TIME = "cancelTime";
	}

	public static final class OrderItem {
		public static final String ID = "id";
		public static final String ORDER_ID = "orderId";
		public static final String PRODUCT_ID = "productId";
		public static final String PRODUCT_SKU = "productSku";
		public static final String PRODUCT_NAME = "productName";
		public static final String PRODUCT_PRICE = "productPrice";
		public static final String QUANTITY = "quantity";
		public static final String SUBTOTAL = "subtotal";
		public static final String PRODUCT_IMAGE = "productImage";
		public static final String CREATE_TIME = "createTime";
	}

	// ========== 评论/评分 ==========
	public static final class Rating {
		public static final String ID = "id";
		public static final String PRODUCT_ID = "productId";
		public static final String USER_ID = "userId";
		public static final String ORDER_ID = "orderId";
		public static final String QUALITY_RATING = "qualityRating";
		public static final String LOGISTICS_RATING = "logisticsRating";
		public static final String SERVICE_RATING = "serviceRating";
		public static final String CREATE_TIME = "createTime";
		public static final String UPDATE_TIME = "updateTime";
	}

	public static final class ProductComment {
		public static final String ID = "id";
		public static final String PRODUCT_ID = "productId";
		public static final String USER_ID = "userId";
		public static final String ORDER_ID = "orderId";
		public static final String CONTENT = "content";
		public static final String IMAGES = "images";
		public static final String STATUS = "status";
		public static final String CREATE_TIME = "createTime";
		public static final String UPDATE_TIME = "updateTime";
	}

	// ========== 购物车/收藏/浏览 ==========
	public static final class Cart {
		public static final String ID = "id";
		public static final String USER_ID = "userId";
		public static final String PRODUCT_ID = "productId";
		public static final String PRODUCT_SKU = "productSku";
		public static final String PRODUCT_NAME = "productName";
		public static final String PRODUCT_PRICE = "productPrice";
		public static final String PRODUCT_IMAGE = "productImage";
		public static final String QUANTITY = "quantity";
		public static final String SELECTED = "selected";
		public static final String CREATE_TIME = "createTime";
		public static final String UPDATE_TIME = "updateTime";
	}

	public static final class Favorite {
		public static final String ID = "id";
		public static final String USER_ID = "userId";
		public static final String PRODUCT_ID = "productId";
		public static final String STATUS = "status";
		public static final String CREATE_TIME = "createTime";
		public static final String UPDATE_TIME = "updateTime";
	}

	public static final class BrowseHistory {
		public static final String ID = "id";
		public static final String USER_ID = "userId";
		public static final String PRODUCT_ID = "productId";
		public static final String PRODUCT_NAME = "productName";
		public static final String PRODUCT_IMAGE = "productImage";
		public static final String VIEW_TIME = "viewTime";
		public static final String STAY_TIME = "stayTime";
	}

	// ========== 字典/轮播图 ==========
	public static final class Dictionary {
		public static final String ID = "id";
		public static final String DICT_TYPE = "dictType";
		public static final String DICT_CODE = "dictCode";
		public static final String DICT_NAME = "dictName";
		public static final String SORT = "sort";
		public static final String STATUS = "status";
		public static final String REMARK = "remark";
		public static final String CREATE_TIME = "createTime";
		public static final String UPDATE_TIME = "updateTime";
	}

	public static final class Carousel {
		public static final String ID = "id";
		public static final String TITLE = "title";
		public static final String IMAGE_URL = "imageUrl";
		public static final String JUMP_URL = "jumpUrl";
		public static final String SORT = "sort";
		public static final String STATUS = "status";
		public static final String START_TIME = "startTime";
		public static final String END_TIME = "endTime";
		public static final String REMARK = "remark";
		public static final String CREATE_TIME = "createTime";
		public static final String UPDATE_TIME = "updateTime";
	}

	// ========== 标签/画像/相似度 ==========
	public static final class TagDictionary {
		public static final String ID = "id";
		public static final String TAG_TYPE = "tagType";
		public static final String TAG_CODE = "tagCode";
		public static final String TAG_NAME = "tagName";
		public static final String TAG_LEVEL = "tagLevel";
		public static final String PARENT_TAG_ID = "parentTagId";
		public static final String STATUS = "status";
		public static final String CREATE_TIME = "createTime";
		public static final String UPDATE_TIME = "updateTime";
	}

	public static final class UserProfile {
		public static final String ID = "id";
		public static final String USER_ID = "userId";
		public static final String TAG_ID = "tagId";
		public static final String TAG_WEIGHT = "tagWeight";
		public static final String UPDATE_TIME = "updateTime";
		public static final String EXPIRE_TIME = "expireTime";
	}

	public static final class UserItemInteraction {
		public static final String ID = "id";
		public static final String USER_ID = "userId";
		public static final String PRODUCT_ID = "productId";
		public static final String INTERACTION_TYPE = "interactionType";
		public static final String INTERACTION_SCORE = "interactionScore";
		public static final String INTERACTION_TIME = "interactionTime";
	}

	public static final class ItemSimilarity {
		public static final String ID = "id";
		public static final String ITEM_A_ID = "itemA";
		public static final String ITEM_B_ID = "itemB";
		public static final String SIMILARITY_SCORE = "similarityScore";
		public static final String CALC_TIME = "calcTime";
	}

	public static final class UserSimilarity {
		public static final String ID = "id";
		public static final String USER_A_ID = "userA";
		public static final String USER_B_ID = "userB";
		public static final String SIMILARITY_SCORE = "similarityScore";
		public static final String CALC_TIME = "calcTime";
	}

	// ========== 客服聊天 ==========
	public static final class Chat {
		public static final String ID = "id";
		public static final String USER_ID = "userId";
		public static final String STAFF_ID = "staffId";
		public static final String TOPIC = "topic";
		public static final String STATUS = "status";
		public static final String STARTED_TIME = "startedTime";
		public static final String ENDED_TIME = "endedTime";
		public static final String UPDATE_TIME = "updateTime";
	}

	public static final class ChatMessage {
		public static final String ID = "id";
		public static final String CHAT_ID = "chatId";
		public static final String SENDER_TYPE = "senderType";
		public static final String SENDER_ID = "senderId";
		public static final String MSG_TYPE = "msgType";
		public static final String CONTENT = "content";
		public static final String ATTACHMENT = "attachment";
		public static final String READ_STATUS = "readStatus";
		public static final String CREATE_TIME = "createTime";
	}

	// ========== 业务 ==========
	public static final class Bo {
		public static final String CODE = "code";

		public static final String IP = "ip";
		public static final String CURRENT_USER_ID = "currentUserId";
		public static final String USER_ID = "userId";

		public static final String CATEGORY_NAME = "categoryName";
		public static final String ICON_PATH = "iconPath";
		public static final String ROLE_CODES = "roleCodes";
		public static final String LOGIN_TIME = "loginTime";


		public static final String CATEGORY = "category";
		public static final String MAIN_IMAGE_URL = "mainImageUrl";
		public static final String IMAGES_URL = "imagesUrl";
		public static final String  CREATE_BY = "createBy"; //创建人id
		public static final String CREATE_BY_NAME = "createByName";// 创建人用户名
		public static final String ORDER_ITEM_ID = "orderItemId";// 订单详情id
		public static final String CREATE_TIME = "createTime";
		public static final String UPDATE_TIME = "updateTime";
		public static final String REQUEST = "request";
		/**
		 * 使用要提前引入 LocalDateTime.class ，否则可能报错
		 */
		public static final String LOCAL_DATE_TIME_NOW = "java(LocalDateTime.now())";


		public static final String PAGE_SIZE = "pageSize";
		public static final String PAGE_NUM = "pageNum";

		public static final String MIN_PRICE = "minPrice";
		public static final String MAX_PRICE = "maxPrice";

		public static final String MERCHANT_ID = "merchantId";

	}


}
