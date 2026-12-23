import request from '../utils/request';

// 商品条件查询请求参数类型
export interface ProductConditionsParams {
  pageNum?: number;
  pageSize?: number;
  minPrice?: number;
  maxPrice?: number;
  categoryName?: string;
  price?: number;
  name?: string;
}

// 热门商品响应类型
export interface HotProductListResponse {
  headers?: any;
  body?: any | {
    records?: Product[];
    total?: number;
    [key: string]: any;
  };
  statusCode?: string;
  statusCodeValue?: number;
  [key: string]: any;
}

// 热门商品请求参数类型
export interface HotProductParams {
  limit?: number;
}

// 热门分类请求参数类型
export interface HotCategoryParams {
  pageNum?: number;
  pageSize?: number;
  sortBy?: 'sales' | 'views';
  topProductLimit?: number;
}

// 热门分类返回记录类型
export interface HotCategoryRecord {
  id: string;
  name: string;
  icon?: string;
  productCount?: number;
  hotProducts?: Array<{
    id: number;
    name: string;
    mainImage?: string;
    price?: number;
  }>;
  [key: string]: any;
}

// 热门分类响应类型
export interface HotCategoryListResponse {
  headers?: any;
  body?: {
    records?: HotCategoryRecord[];
    total?: number;
    size?: number;
    current?: number;
    pages?: number;
    [key: string]: any;
  };
  statusCode?: string;
  statusCodeValue?: number;
  [key: string]: any;
}

// 商品信息类型
export interface Product {
  id?: number;
  name?: string;
  spuCode?: string;
  description?: string;
  price?: number;
  originalPrice?: number;
  stock?: number;
  categoryId?: number;
  brand?: string;
  mainImage?: string;
  images?: string[];
  status?: number;
  createTime?: string;
  [key: string]: any;
}

// 查询响应的原始数据类型
export interface ProductRawResponse {
  code?: number;
  message?: string;
  data?: {
    records?: Product[];
    total?: number;
    [key: string]: any;
  };
  [key: string]: any;
}

// 查询商品列表
export const queryProducts = async (params: ProductConditionsParams): Promise<ProductRawResponse> => {
  try {
    console.log('请求参数:', params);
    const response = await request<ProductRawResponse>({
      url: '/product/conditions',
      method: 'get',
      params
    });
    
    console.log('queryProducts响应:', response);
    return response;
  } catch (error) {
    console.error('查询商品失败:', error);
    throw error;
  }
};

// 获取个性化推荐商品
export const getPersonalizedRecommendations = async (): Promise<any> => {
  try {
    const response = await request({
      url: '/recommend/personalized',
      method: 'get',
      params: {
        limit: 12
      }
    });
    
    console.log('getPersonalizedRecommendations响应:', response);
    return response;
  } catch (error) {
    console.error('获取个性化推荐商品失败:', error);
    throw error;
  }
};

export const getHotProductsList = async (params: HotProductParams): 
Promise<HotProductListResponse> => { 
  try {
    const response = await request<HotProductListResponse>({
      url: '/recommend/hot-products',
      method: 'get',
      params
    });
    
    console.log('getHotProducts响应:', response);
    return response;
  } catch (error) {
    console.error('获取热门商品失败:', error);
    throw error;
  }
};

// 获取热门分类列表
export const getHotCategoryList = async (
  params: HotCategoryParams = {}
): Promise<HotCategoryListResponse> => {
  try {
    const response = await request<HotCategoryListResponse>({
      url: '/product/hot-category',
      method: 'get',
      params
    });

    console.log('getHotCategoryList响应:', response);
    return response;
  } catch (error) {
    console.error('获取热门分类失败:', error);
    throw error;
  }
};