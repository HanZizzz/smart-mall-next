package com.tongxin.smartmall.utils;

import com.tongxin.smartmall.common.constants.BizErrorCodes;
import com.tongxin.smartmall.common.constants.ServiceExMessages;
import com.tongxin.smartmall.exceptions.BusinessException;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * @Title: FieldNotNullUtil
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils
 * @Date: 2026/3/30 11:10
 * @Description: 对象字段非空校验 & 空字段过滤工具类
 */
public class FieldNotNullUtil {

	/**
	 * 过滤对象中的空字段，返回非空字段的 Map
	 * @param obj 要检查的对象
	 * @return 只包含非空字段的 Map
	 */
	public static Map<String, Object> filterNullFields(Object obj) {
		Map<String, Object> resultMap = new HashMap<>();
		if (obj == null) {
			return resultMap;
		}

		// 获取当前类 + 父类所有字段
		Class<?> clazz = obj.getClass();
		Field[] fields = clazz.getDeclaredFields();

		for (Field field : fields) {
			try {
				// 允许访问私有字段
				field.setAccessible(true);
				// 获取字段名和字段值
				String fieldName = field.getName();
				Object fieldValue = field.get(obj);

				// 过滤规则：值为 null 直接跳过
				if (fieldValue == null) {
					continue;
				}

				// 过滤规则：字符串类型为空/空白 跳过
				if (fieldValue instanceof String) {
					String strValue = ((String) fieldValue).trim();
					if (strValue.isEmpty()) {
						continue;
					}
					// 把去空格后的值放进去
					resultMap.put(fieldName, strValue);
				} else {
					// 非字符串类型直接放入
					resultMap.put(fieldName, fieldValue);
				}
			} catch (IllegalAccessException e) {
				throw new BusinessException(BizErrorCodes.PARAM_ERROR,
						ServiceExMessages.PARAM_ERROR);
			}
		}
		return resultMap;
	}
}
