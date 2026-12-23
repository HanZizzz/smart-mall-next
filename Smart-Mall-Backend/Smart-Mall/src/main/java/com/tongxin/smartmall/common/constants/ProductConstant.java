package com.tongxin.smartmall.common.constants;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: ProductConstant
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.common.constants
 * @Date: 2026/2/6 15:43
 * @Description: 商品静态常量类
 */
@Data
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProductConstant {

	@Data
	@NoArgsConstructor(access = AccessLevel.PRIVATE)
	public static final class Category {
		// ====================== 分类层级（level）常量 ======================
		@Data
		@NoArgsConstructor(access = AccessLevel.PRIVATE)
		public static final class Level {
			/** 一级分类（默认值） */
			public static final byte FIRST_LEVEL = 1;

			/** 二级分类 */
			public static final byte SECOND_LEVEL = 2;

			/** 三级分类 */
			public static final byte THIRD_LEVEL = 3;

			/** 最大支持层级（防止层级超限） */
			public static final byte MAX_LEVEL = 4;
		}

		// ====================== 分类状态（status）常量 ======================
		@Data
		@NoArgsConstructor(access = AccessLevel.PRIVATE)
		public static final class Status {
			/** 启用（默认值） */
			public static final byte ENABLE = 1;

			/** 禁用 */
			public static final byte DISABLE = 0;
		}

		// ====================== 其他商品分类通用常量 ======================
		/** 根分类父ID（默认值） */
		public static final long ROOT_PARENT_ID = 0L;

		/** 默认排序值 */
		public static final int DEFAULT_SORT = 0;

		/** 最小pageNum值 */
		public static final int MIN_PAGE_NUM = 1;

		/** 最小pageSize值 */
		public static final int MIN_PAGE_SIZE = 1;

		public static final String TOP_CATEGORY = "顶级分类";
	}

	public static final class Product {

		/** 最小pageNum值 */
		public static final int MIN_PAGE_NUM = 1;

		/** 最小pageSize值 */
		public static final int MIN_PAGE_SIZE = 1;
	}
}
