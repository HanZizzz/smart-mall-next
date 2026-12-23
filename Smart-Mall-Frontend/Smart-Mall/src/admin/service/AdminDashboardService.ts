import request from '../utils/request';

export interface DashboardSummaryResponse {
  totalOrders: number;
  todayNewOrders: number;
  totalUsers: number;
  todayNewUsers: number;
  totalRevenue: number;
  todayRevenue: number;
  totalNotifications: number;
  pendingTasks: number;
}

export interface TrendParams {
  days?: number;
  startDate?: string;
  endDate?: string;
  granularity?: string;
  mode?: string;
}

export const getDashboardSummary = async (): Promise<DashboardSummaryResponse> => {
  return await request.get('/admin/dashboard/summary');
};

export const getOrderTrend = async (params: TrendParams): Promise<any> => {
  return await request.get('/admin/dashboard/trend/orders', { params });
};

export const getUserTrend = async (params: TrendParams): Promise<any> => {
  return await request.get('/admin/dashboard/trend/users', { params });
};

export const getRevenueTrend = async (params: TrendParams): Promise<any> => {
  return await request.get('/admin/dashboard/trend/revenue', { params });
};

export const getSalesCategoryRatio = async (params: TrendParams): Promise<any> => {
  return await request.get('/admin/dashboard/sales/category-ratio', { params });
};