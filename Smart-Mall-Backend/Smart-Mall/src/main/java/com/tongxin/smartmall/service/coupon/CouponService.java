package com.tongxin.smartmall.service.coupon;

import com.tongxin.smartmall.domain.bo.coupon.CouponCreateBo;
import com.tongxin.smartmall.domain.bo.coupon.CouponListBo;
import com.tongxin.smartmall.domain.bo.coupon.CouponPreviewBo;
import com.tongxin.smartmall.domain.bo.coupon.CouponReceiveBo;
import com.tongxin.smartmall.domain.vo.coupon.CouponAdminVo;
import com.tongxin.smartmall.domain.vo.coupon.CouponPreviewVo;
import com.tongxin.smartmall.domain.vo.coupon.UserCouponVo;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {

	CouponAdminVo createCoupon(CouponCreateBo bo);

	List<CouponAdminVo> listCouponsForAdmin();

	UserCouponVo receiveCoupon(CouponReceiveBo bo);

	List<UserCouponVo> listMyCoupons(CouponListBo bo);

	CouponPreviewVo preview(CouponPreviewBo bo);

	BigDecimal applyUserCouponOnOrder(Long userId, Long userCouponId, BigDecimal orderAmount, String orderNo);
}
