import request from "@/utils/request";

export interface ChatSessionVo {
  id: number;
  topic?: string;
  status?: number;
  startedTime?: string;
  updateTime?: string;
}

export interface ChatMessageItemVo {
  id: number;
  senderType: number;
  content: string;
  createTime?: string;
  recommendations?: ChatRecommendedProductVo[];
}

export interface ChatRecommendedProductVo {
  productId: number;
  name: string;
  price?: number;
  mainImage?: string;
  productPath: string;
}

export interface ChatReplyVo {
  chatId: number;
  reply: string;
  cacheHitType: "NONE" | "FAQ" | "AI";
  recommendations?: ChatRecommendedProductVo[];
}

export function sendChatMessage(data: {
  chatId?: number;
  content: string;
  productId?: number;
  orderNo?: string;
}) {
  return request({
    url: "/chat/send",
    method: "post",
    data,
  });
}

export function listChatSessions() {
  return request({
    url: "/chat/sessions",
    method: "get",
  });
}

export function listChatMessages(chatId: number) {
  return request({
    url: `/chat/${chatId}/messages`,
    method: "get",
  });
}

export function closeChatSession(chatId: number) {
  return request({
    url: `/chat/${chatId}/close`,
    method: "post",
  });
}
