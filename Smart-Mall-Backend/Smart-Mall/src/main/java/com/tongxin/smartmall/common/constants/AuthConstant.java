package com.tongxin.smartmall.common.constants;

import com.tongxin.smartmall.exceptions.BusinessException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

import static com.tongxin.smartmall.common.constants.AuthConstant.Role.*;

/**
 * @Title: AuthConstant
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.common.constants
 * @Date: 2026/2/2 8:47
 * @Description: 角色与权限常量
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AuthConstant {

	// 权限常量（permission_code）
	// 格式：resource:action
	public static final class Permission {

		// ========== 用户管理 ==========
		public static final String USER_VIEW = "user:view";                    // 查看用户列表
		public static final String USER_VIEW_DETAIL = "user:view-detail";      // 查看用户详情
		public static final String USER_CREATE = "user:create";                // 创建用户
		public static final String USER_UPDATE = "user:update";                // 编辑用户
		public static final String USER_DELETE = "user:delete";                // 删除用户
		public static final String USER_RESET_PASSWORD = "user:reset-password"; // 重置密码
		public static final String USER_ASSIGN_ROLE = "user:assign-role";      // 分配角色

		// ========== 角色管理 ==========
		public static final String ROLE_VIEW = "role:view";                    // 查看角色列表
		public static final String ROLE_CREATE = "role:create";                // 创建角色
		public static final String ROLE_UPDATE = "role:update";                // 编辑角色
		public static final String ROLE_DELETE = "role:delete";                // 删除角色
		public static final String ROLE_ASSIGN_PERMISSION = "role:assign-permission"; // 分配权限

		// ========== 权限管理（通常仅 SUPER_ADMIN 使用）==========
		public static final String PERMISSION_VIEW = "permission:view";        // 查看权限列表
		public static final String PERMISSION_CREATE = "permission:create";    // 创建权限
		public static final String PERMISSION_UPDATE = "permission:update";    // 编辑权限
		public static final String PERMISSION_DELETE = "permission:delete";    // 删除权限

		// ========== 商品管理 ==========
		public static final String PRODUCT_VIEW = "product:view";              // 查看商品列表
		public static final String PRODUCT_VIEW_DETAIL = "product:view-detail"; // 查看商品详情
		public static final String PRODUCT_CREATE = "product:create";          // 商家可创建
		public static final String PRODUCT_UPDATE = "product:update";          // 商家可更新自己商品
		public static final String PRODUCT_DELETE = "product:delete";          // 商家可删除自己商品
		public static final String PRODUCT_SHELF = "product:shelf";            // 上下架（商家可用）
		public static final String PRODUCT_AUDIT = "product:audit";            // 管理员审核

		// ========== 订单管理 ==========
		public static final String ORDER_VIEW = "order:view";                  // 查看所有订单（平台）
		public static final String ORDER_VIEW_OWN = "order:view-own";          // 商家/用户只看自己的
		public static final String ORDER_VIEW_DETAIL = "order:view-detail";    // 查看订单详情
		public static final String ORDER_UPDATE_STATUS = "order:update-status"; // 修改订单状态（发货等）
		public static final String ORDER_REFUND_HANDLE = "order:refund-handle"; // 处理退款申请
		public static final String ORDER_EXPORT = "order:export";              // 导出订单

		// ========== 商家管理（平台侧）==========
		public static final String MERCHANT_VIEW = "merchant:view";            // 查看商家列表
		public static final String MERCHANT_VIEW_DETAIL = "merchant:view-detail"; // 查看商家详情
		public static final String MERCHANT_APPROVE = "merchant:approve";      // 审核商家入驻
		public static final String MERCHANT_SUSPEND = "merchant:suspend";      // 禁用商家

		// ========== 商家端功能（商家自己使用）==========
		public static final String MERCHANT_DASHBOARD = "merchant:dashboard";       // 商家首页
		public static final String MERCHANT_SALES_REPORT = "merchant:sales-report"; // 销售报表
		public static final String MERCHANT_STORE_MANAGE = "merchant:store-manage"; // 店铺设置

		// ========== 仓库管理 ==========
		public static final String WAREHOUSE_VIEW = "warehouse:view";               // 查看库存
		public static final String WAREHOUSE_INBOUND = "warehouse:inbound";         // 入库操作
		public static final String WAREHOUSE_OUTBOUND = "warehouse:outbound";       // 出库操作
		public static final String WAREHOUSE_INVENTORY_ADJUST = "warehouse:inventory-adjust"; // 库存调整

		// ========== 轮播图管理 ==========
		public static final String CAROUSEL_VIEW = "carousel:view";                 // 查看轮播图
		public static final String CAROUSEL_CREATE = "carousel:create";             // 创建轮播图
		public static final String CAROUSEL_UPDATE = "carousel:update";             // 编辑轮播图
		public static final String CAROUSEL_DELETE = "carousel:delete";             // 删除轮播图

		// ========== 字典管理 ==========
		public static final String DICTIONARY_VIEW = "dictionary:view";             // 查看字典
		public static final String DICTIONARY_CREATE = "dictionary:create";         // 创建字典项
		public static final String DICTIONARY_UPDATE = "dictionary:update";         // 编辑字典项
		public static final String DICTIONARY_DELETE = "dictionary:delete";         // 删除字典项

		// ========== 客服会话 ==========
		public static final String CHAT_VIEW = "chat:view";                         // 查看客服会话
		public static final String CHAT_HANDLE = "chat:handle";                     // 处理会话

		// ========== 数据分析 ==========
		public static final String REPORT_SALES = "report:sales";                   // 销售报表
		public static final String REPORT_USER = "report:user";                     // 用户分析
		public static final String REPORT_PRODUCT = "report:product";               // 商品分析


		/**
		 * 默认商家拥有除审核以外全部权限
		 */
		public static final List<String> MERCHANT_ROOT = List.of(
				PRODUCT_VIEW, PRODUCT_VIEW_DETAIL, PRODUCT_CREATE, PRODUCT_UPDATE,
				PRODUCT_DELETE, PRODUCT_SHELF);
	}

	// 角色常量（role_code）
	// 其中：Spring Security 的 hasRole() 会自动加 "ROLE_" 前缀
	public static final class Role {
		/** 超级管理员 */
		public static final String SUPER_ADMIN = "SUPER_ADMIN";

		/** 平台管理员 */
		public static final String ADMIN = "ADMIN";

		/** 商家 */
		public static final String MERCHANT = "MERCHANT";

		/** 客服人员 */
		public static final String CUSTOMER_SERVICE = "CUSTOMER_SERVICE";

		/** 仓库管理员 */
		public static final String WAREHOUSE_MANAGER = "WAREHOUSE_MANAGER";

		/** 普通用户 */
		public static final String USER = "USER";

		/** 角色前缀 */
		public static final String ROLE_ = "ROLE_";

		/** 有效角色列表 */
		public static final List<String> VALID_ROLE_LIST = List.of(
				SUPER_ADMIN,ADMIN,MERCHANT,CUSTOMER_SERVICE,
				WAREHOUSE_MANAGER,USER);

		/** 可注册角色列表 */
		public static final List<String> REGISTERABLE_ROLE_LIST = List.of(MERCHANT,USER);

		/** 管理员角色列表 */
		public static final List<String> ADMIN_LIST = List.of(SUPER_ADMIN,ADMIN);

		/** 商品操作员列表 */
		public static final List<String> PRODUCT_OPERABLE_LIST = List.of(SUPER_ADMIN,ADMIN,MERCHANT);
	}

	public static final class State {
		public static final String ENABLE = "1";
		public static final String DISABLE = "0";
	}

	// 工具方法
	public static String toSecurityRole(String roleCode) {
		return ROLE_ + roleCode;
	}

	// 判断是否为有效角色
	public static boolean isValidRole(String roleCode) {
		return switch (roleCode) {
			case SUPER_ADMIN, ADMIN, MERCHANT, CUSTOMER_SERVICE,
					WAREHOUSE_MANAGER, USER -> true;
			default -> false;
		};
	}

	// 判断是否为可创建角色
	public static boolean isRegisterAbleRole(List<String> roleCodes){
		if (roleCodes == null || roleCodes.isEmpty()) return false;
		return roleCodes.stream().allMatch(Role.REGISTERABLE_ROLE_LIST::contains);
	}

}
