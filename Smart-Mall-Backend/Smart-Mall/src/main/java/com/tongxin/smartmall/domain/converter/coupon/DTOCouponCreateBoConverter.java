package com.tongxin.smartmall.domain.converter.coupon;

import com.tongxin.smartmall.domain.bo.coupon.CouponCreateBo;
import com.tongxin.smartmall.domain.dto.coupon.CouponCreateDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface DTOCouponCreateBoConverter {

	DTOCouponCreateBoConverter instance = Mappers.getMapper(DTOCouponCreateBoConverter.class);

	CouponCreateBo dtoToBo(CouponCreateDTO dto);
}
