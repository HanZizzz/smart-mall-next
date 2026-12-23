import request from "@/utils/request";

// 获取当前用户信息
export function getCurrentUserInfo() {
  return request({
    url: "/user/curr-user-info",
    method: "get"
  });
}

// 更新用户信息
export function updateUserInfo(data: any) {
  return request({
    url: "/user/update",
    method: "post",
    data
  });
}

// 按需修改当前用户信息（multipart/form-data）
export function modifyCurrentUserInfo(formData: FormData) {
  return request({
    url: "/user/modify-info",
    method: "put",
    data: formData,
    headers: {
      "Content-Type": "multipart/form-data",
    },
  });
}

// 获取购物车数量
export function getCartCount() {
  return request({
    url: "/cart/my-list",
    method: "get"
  }).then((response: any) => {
    const body = response?.body;
    const list = Array.isArray(body)
      ? body
      : body?.list || body?.records || [];
    if (Array.isArray(list)) {
      return list.reduce((sum: number, item: any) => {
        const quantity = Number(item?.quantity ?? 0);
        return sum + (Number.isFinite(quantity) ? quantity : 0);
      }, 0);
    }
    return 0;
  });
}

// 获取收藏数量
export async function getStarCount(): Promise<number> {
  try {
    const response: any = await getMyFavoritePage({ pageNum: 1, pageSize: 1 });
    if (response && (response.statusCode === "OK" || response.statusCodeValue === 200)) {
      return Number(response?.body?.total ?? 0);
    }
    return 0;
  } catch (error) {
    console.error("获取收藏数量失败:", error);
    return 0;
  }
}

// 邮件订阅
export function subscribeMail(data: { email: string }) {
  return request({
    url: "/mail/subscribe",
    method: "post",
    data,
  });
}

// 联系表单留言
export function contactMail(data: {
  name: string;
  email: string;
  subject: string;
  message: string;
}) {
  return request({
    url: "/mail/contact",
    method: "post",
    data,
  });
}

// 获取个人浏览历史
export function getBrowsingHistory(params: { pageNum?: number; pageSize?: number }) {
  return request({
    url: "/history/browsing",
    method: "get",
    params,
  });
}

// 收藏商品
export function addFavoriteProduct(data: { productId: number }) {
  return request({
    url: "/favorite/add",
    method: "post",
    data,
  });
}

// 我的收藏分页
export function getMyFavoritePage(params: { pageNum?: number; pageSize?: number }) {
  return request({
    url: "/favorite/my-list",
    method: "get",
    params,
  });
}

// 取消收藏
export function cancelFavoriteProduct(data: { productId: number }) {
  return request({
    url: "/favorite/cancel",
    method: "delete",
    data,
  });
}

// 查询商品是否已收藏
export function isFavoritedProduct(params: { productId: number }) {
  return request({
    url: "/favorite/is-favorited",
    method: "get",
    params,
  });
}
