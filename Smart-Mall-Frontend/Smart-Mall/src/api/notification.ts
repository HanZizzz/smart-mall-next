import request from '../utils/request';

export interface UserNotification {
  id: number;
  userId: number;
  title: string;
  content: string;
  type: number;
  refNo?: string;
  readFlag: number;
  createTime: string;
}

function unwrapBody<T>(response: any): T {
  return (response?.body ?? response?.data ?? response) as T;
}

export async function listNotifications(pageNum = 1, pageSize = 20) {
  const response = await request({
    url: '/notification/list',
    method: 'get',
    params: { pageNum, pageSize },
  });
  return unwrapBody<{ content: UserNotification[]; totalElements: number }>(response);
}

export async function getUnreadCount() {
  const response = await request({ url: '/notification/unread-count', method: 'get' });
  return unwrapBody<{ count: number }>(response);
}

export function markNotificationRead(id: number) {
  return request({ url: `/notification/${id}/read`, method: 'post' });
}
