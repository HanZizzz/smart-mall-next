import request from "@/utils/request";

export interface BrandVo {
  id: number;
  brandCode: string;
  name: string;
  logo?: string;
  description?: string;
  sort?: number;
  status: number;
}

export function listBrands() {
  return request({
    url: "/brand/list",
    method: "get",
  });
}
