import request from "@/utils/request";

export interface ActivityVo {
  id: number;
  activityCode: string;
  name: string;
  activityType: number;
  productId?: number;
  skuCode?: string;
  activityPrice?: number;
  stockLimit?: number;
  soldCount?: number;
  minAmount?: number;
  discountAmount?: number;
  discountRate?: number;
  groupSize?: number;
  groupDurationHours?: number;
  startTime?: string;
  endTime?: string;
  status?: number;
}

export function listActivities(activityType?: number) {
  return request({
    url: "/activity/list",
    method: "get",
    params: activityType !== undefined ? { activityType } : {},
  });
}

export function listProductActivities(productId: number) {
  return request({
    url: "/activity/product",
    method: "get",
    params: { productId },
  });
}

export const ActivityType = {
  FLASH: 1,
  FULL_REDUCTION: 2,
  GROUP_BUY: 3,
} as const;

export function activityTypeLabel(type: number) {
  const map: Record<number, string> = {
    1: "限时秒杀",
    2: "满减",
    3: "拼团",
  };
  return map[type] || "活动";
}
