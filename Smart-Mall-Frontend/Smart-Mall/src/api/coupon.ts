import request from "@/utils/request";

/** 领取优惠券 */
export function receiveCoupon(couponCode: string) {
  return request({
    url: "/coupon/receive",
    method: "post",
    data: { couponCode },
  });
}

/** 我的优惠券 status: 0未使用 1已使用 2已过期 */
export function listMyCoupons(status?: number) {
  return request({
    url: "/coupon/my",
    method: "get",
    params: status !== undefined ? { status } : {},
  });
}

/** 试算优惠（couponCode 与 userCouponId 二选一） */
export function previewCoupon(data: {
  couponCode?: string;
  userCouponId?: number;
  orderAmount: number;
}) {
  return request({
    url: "/coupon/preview",
    method: "post",
    data,
  });
}
