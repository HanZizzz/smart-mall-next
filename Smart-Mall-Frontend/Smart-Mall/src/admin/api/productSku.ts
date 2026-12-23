import adminRequest from "@/admin/utils/request";

export interface ProductSkuVo {
  id: number;
  productId: number;
  skuCode: string;
  specJson: string;
  price: number;
  stock: number;
  image?: string;
  status: number;
}

export interface ProductSkuCreatePayload {
  productId: number;
  skuCode: string;
  specJson: string;
  price: number;
  stock: number;
  image?: string;
}

export function listProductSkus(productId: number) {
  return adminRequest.get("/product-sku/list", {
    params: { productId },
  }) as Promise<ProductSkuVo[]>;
}

export function createProductSku(data: ProductSkuCreatePayload) {
  return adminRequest.post("/product-sku/admin", data) as Promise<ProductSkuVo>;
}
