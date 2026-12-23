import adminRequest from "@/admin/utils/request";

export interface BrandVo {
  id: number;
  brandCode: string;
  name: string;
  logo?: string;
  description?: string;
  sort?: number;
  status: number;
}

export function listBrandsAdmin() {
  return adminRequest.get("/brand/admin/list");
}

export function listBrandsEnabled() {
  return adminRequest.get("/brand/list");
}

export function createBrand(data: {
  brandCode: string;
  name: string;
  logo?: string;
  description?: string;
  sort?: number;
}) {
  return adminRequest.post("/brand/admin", data);
}
