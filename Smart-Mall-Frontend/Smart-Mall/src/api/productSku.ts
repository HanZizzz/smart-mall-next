import request from "@/utils/request";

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

/** 查询商品可用 SKU 列表 */
export function listProductSkus(productId: number) {
  return request({
    url: "/product-sku/list",
    method: "get",
    params: { productId },
  });
}
