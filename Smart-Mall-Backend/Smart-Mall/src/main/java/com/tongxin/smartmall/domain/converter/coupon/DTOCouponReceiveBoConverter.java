package com.tongxin.smartmall.domain.converter.coupon;

import com.tongxin.smartmall.domain.bo.coupon.CouponReceiveBo;
import com.tongxin.smartmall.domain.dto.coupon.CouponReceiveDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface DTOCouponReceiveBoConverter {

	DTOCouponReceiveBoConverter instance = Mappers.getMapper(DTOCouponReceiveBoConverter.class);

	CouponReceiveBo dtoToBo(CouponReceiveDTO dto);

	CouponReceiveBo dtoToBo(CouponReceiveDTO dto, Long userId, String ip);
}
