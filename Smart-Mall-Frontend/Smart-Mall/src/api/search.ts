import request from '../utils/request';
import type { Product } from './product';

export interface ProductSearchParams {
  q?: string;
  pageNum?: number;
  pageSize?: number;
  categoryId?: number;
  brand?: string;
  minPrice?: number;
  maxPrice?: number;
  sort?: 'relevance' | 'price_asc' | 'price_desc' | 'sales' | 'newest';
}

export interface ProductSearchItem extends Product {
  highlightName?: string;
}

export interface ProductSearchResult {
  records: ProductSearchItem[];
  total: number;
  pages: number;
  current: number;
  size: number;
  keyword?: string;
  expandedKeyword?: string;
  recommendations?: ProductSearchItem[];
}

function unwrapBody<T>(response: any): T {
  return (response?.body ?? response?.data ?? response) as T;
}

export async function searchProducts(params: ProductSearchParams) {
  const response = await request({
    url: '/product/search',
    method: 'get',
    params,
  });
  return unwrapBody<ProductSearchResult>(response);
}

export async function searchSuggest(q: string, limit = 8) {
  const response = await request({
    url: '/product/search/suggest',
    method: 'get',
    params: { q, limit },
  });
  return unwrapBody<string[]>(response);
}
