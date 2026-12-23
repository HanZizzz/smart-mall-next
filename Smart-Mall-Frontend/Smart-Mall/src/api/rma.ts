import request from '../utils/request';

export interface RefundTimelineItem {
  time: string;
  status: number;
  remark: string;
}

export interface LogisticsTrace {
  traceTime: string;
  location?: string;
  description: string;
}

export interface LogisticsTracking {
  orderNo: string;
  carrierCode: string;
  carrierName: string;
  trackingNo: string;
  status: number;
  etaDate?: string;
  traces: LogisticsTrace[];
}

function unwrapBody<T>(response: any): T {
  return (response?.body ?? response?.data ?? response) as T;
}

export function applyRefund(orderNo: string, refundAmount: number, reason: string) {
  return request({
    url: '/order/refund/apply',
    method: 'post',
    params: { orderNo, refundAmount, reason },
  });
}

export function getRefundTimeline(orderNo: string) {
  return request({
    url: '/order/refund/timeline',
    method: 'get',
    params: { orderNo },
  }).then((r) => unwrapBody<RefundTimelineItem[]>(r));
}

export function getOrderTracking(orderNo: string) {
  return request({
    url: `/order/${orderNo}/tracking`,
    method: 'get',
  }).then((r) => unwrapBody<LogisticsTracking | null>(r));
}
