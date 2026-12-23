package com.tongxin.smartmall.domain.converter.merchant;

import com.tongxin.smartmall.domain.entity.User;
import com.tongxin.smartmall.domain.vo.merchant.MerchantProductCustomerVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper(
		componentModel = "spring",
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface OrderInfoMapMerchantProductCustomerVoConverter {
	OrderInfoMapMerchantProductCustomerVoConverter instance =
			Mappers.getMapper(OrderInfoMapMerchantProductCustomerVoConverter.class);

	@Mapping(target = "userId", source = "user.id")
	@Mapping(target = "customerId", expression = "java(buildCustomerId(user.getId()))")
	@Mapping(target = "customerName", source = "user.nickname")
	@Mapping(target = "email", source = "user.email")
	@Mapping(target = "phone", source = "user.phone")
	@Mapping(target = "totalSpent", expression = "java(calcTotalSpent(orderItemMaps))")
	@Mapping(target = "status", source = "user.status")
	@Mapping(target = "joinDate", source = "user.createTime")
	@Mapping(target = "totalOrders", ignore = true)
	MerchantProductCustomerVo toVo(User user, List<Map<String, Object>> orderItemMaps);

	default String buildCustomerId(Long userId) {
		return userId == null ? null : "CUST-" + userId;
	}

	default BigDecimal calcTotalSpent(List<Map<String, Object>> orderItemMaps) {
		if (orderItemMaps == null || orderItemMaps.isEmpty()) {
			return BigDecimal.ZERO;
		}
		BigDecimal total = BigDecimal.ZERO;
		for (Map<String, Object> orderItemMap : orderItemMaps) {
			total = total.add(toBigDecimal(orderItemMap.get("subtotal")));
		}
		return total;
	}

	default Long toOrderId(Map<String, Object> orderItemMap) {
		if (orderItemMap == null) {
			return null;
		}
		Object orderId = orderItemMap.get("order_id");
		if (orderId instanceof Number number) {
			return number.longValue();
		}
		try {
			return orderId == null ? null : Long.parseLong(orderId.toString());
		} catch (Exception e) {
			return null;
		}
	}

	default BigDecimal toBigDecimal(Object value) {
		if (value instanceof BigDecimal decimal) {
			return decimal;
		}
		try {
			return value == null ? BigDecimal.ZERO : new BigDecimal(value.toString());
		} catch (Exception e) {
			return BigDecimal.ZERO;
		}
	}
}
