package com.tongxin.smartmall.domain.converter.coupon;

import com.tongxin.smartmall.domain.bo.coupon.CouponPreviewBo;
import com.tongxin.smartmall.domain.dto.coupon.CouponPreviewDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface DTOCouponPreviewBoConverter {

	DTOCouponPreviewBoConverter instance = Mappers.getMapper(DTOCouponPreviewBoConverter.class);

	CouponPreviewBo dtoToBo(CouponPreviewDTO dto);

	CouponPreviewBo dtoToBo(CouponPreviewDTO dto, Long userId);
}
