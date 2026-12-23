import request from '../utils/request';
import type { ActivityVo } from './activity';

export interface SeckillStockVo {
  activityId: number;
  remain: number;
  stockLimit?: number;
  soldCount?: number;
}

function unwrapBody<T>(response: any): T {
  return (response?.body ?? response?.data ?? response) as T;
}

export function listSeckillActivities() {
  return request({ url: '/seckill/list', method: 'get' }).then((r) =>
    unwrapBody<ActivityVo[]>(r)
  );
}

export function getSeckillStock(activityCode: string) {
  return request({ url: `/seckill/${activityCode}/stock`, method: 'get' }).then((r) =>
    unwrapBody<SeckillStockVo>(r)
  );
}

export function placeSeckillOrder(activityCode: string, addressId: number, quantity = 1) {
  return request({
    url: `/seckill/${activityCode}/order`,
    method: 'post',
    params: { addressId, quantity },
  }).then((r) => unwrapBody<any>(r));
}
