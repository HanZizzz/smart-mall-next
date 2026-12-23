import type { ChatRecommendedProductVo, ChatReplyVo } from "@/api/chat";
import { useUserInfoStore } from "@/stores/user";

export type ChatWsIncoming =
  | { type: "connected"; count?: number }
  | { type: "pong" }
  | { type: "chat:delta"; chatId?: number; content?: string }
  | { type: "chat:done"; chatId: number; reply: string; cacheHitType?: string; recommendations?: ChatRecommendedProductVo[] }
  | { type: "chat:error"; message?: string }
  | { type: "unread:count"; count?: number };

export interface ChatStreamHandlers {
  onDelta?: (chunk: string) => void;
  onDone?: (body: ChatReplyVo) => void;
  onError?: (message: string) => void;
  onUnread?: (count: number) => void;
  onConnected?: () => void;
}

function resolveWsUrl(token: string): string {
  const configured = import.meta.env.VITE_WS_CHAT_URL as string | undefined;
  if (configured) {
    const sep = configured.includes("?") ? "&" : "?";
    return `${configured}${sep}token=${encodeURIComponent(token)}`;
  }
  const apiBase = (import.meta.env.VITE_API_BASE_URL as string) || "http://localhost:8080";
  const wsBase = apiBase.replace(/^http/, "ws");
  return `${wsBase}/ws/chat?token=${encodeURIComponent(token)}`;
}

export class ChatSocketClient {
  private socket: WebSocket | null = null;
  private pingTimer: ReturnType<typeof setInterval> | null = null;
  private reconnectTimer: ReturnType<typeof setTimeout> | null = null;
  private handlers: ChatStreamHandlers = {};
  private focused = true;
  private manualClose = false;
  private openWaiters: Array<(ok: boolean) => void> = [];

  connect(handlers: ChatStreamHandlers = {}) {
    this.handlers = handlers;
    this.manualClose = false;
    const userStore = useUserInfoStore();
    const token = userStore.requestInfo.token || localStorage.getItem("token");
    if (!token) {
      return false;
    }

    if (this.socket?.readyState === WebSocket.OPEN) {
      return true;
    }
    if (this.socket?.readyState === WebSocket.CONNECTING) {
      return true;
    }

    try {
      this.socket = new WebSocket(resolveWsUrl(token));
    } catch {
      return false;
    }

    this.socket.onopen = () => {
      this.startPing();
      this.setFocused(this.focused);
      this.handlers.onConnected?.();
      this.openWaiters.forEach((resolve) => resolve(true));
      this.openWaiters = [];
    };

    this.socket.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data as string) as ChatWsIncoming;
        this.dispatch(data);
      } catch {
        this.handlers.onError?.("消息解析失败");
      }
    };

    this.socket.onclose = () => {
      this.stopPing();
      if (!this.manualClose) {
        this.scheduleReconnect();
      }
    };

    this.socket.onerror = () => {
      this.openWaiters.forEach((resolve) => resolve(false));
      this.openWaiters = [];
    };

    return true;
  }

  ensureOpen(timeoutMs = 5000): Promise<boolean> {
    if (this.isOpen()) {
      return Promise.resolve(true);
    }
    if (!this.connect(this.handlers)) {
      return Promise.resolve(false);
    }
    if (this.isOpen()) {
      return Promise.resolve(true);
    }
    return new Promise((resolve) => {
      const timer = setTimeout(() => {
        this.openWaiters = this.openWaiters.filter((w) => w !== onReady);
        resolve(false);
      }, timeoutMs);
      const onReady = (ok: boolean) => {
        clearTimeout(timer);
        resolve(ok);
      };
      this.openWaiters.push(onReady);
    });
  }

  disconnect() {
    this.manualClose = true;
    this.stopPing();
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer);
      this.reconnectTimer = null;
    }
    this.socket?.close();
    this.socket = null;
  }

  setFocused(focused: boolean) {
    this.focused = focused;
    this.send({ type: focused ? "chat:focus" : "chat:blur" });
  }

  sendChat(payload: {
    chatId?: number;
    content: string;
    productId?: number;
    orderNo?: string;
  }) {
    this.send({
      type: "chat:send",
      chatId: payload.chatId,
      content: payload.content,
      productId: payload.productId,
      orderNo: payload.orderNo,
    });
  }

  isOpen() {
    return this.socket?.readyState === WebSocket.OPEN;
  }

  private send(payload: Record<string, unknown>) {
    if (this.socket?.readyState === WebSocket.OPEN) {
      this.socket.send(JSON.stringify(payload));
    }
  }

  private dispatch(data: ChatWsIncoming) {
    switch (data.type) {
      case "connected":
        if (typeof data.count === "number") {
          this.handlers.onUnread?.(data.count);
        }
        break;
      case "pong":
        break;
      case "chat:delta":
        if (data.content) {
          this.handlers.onDelta?.(data.content);
        }
        break;
      case "chat:done":
        this.handlers.onDone?.({
          chatId: data.chatId,
          reply: data.reply,
          cacheHitType: (data.cacheHitType as ChatReplyVo["cacheHitType"]) || "NONE",
          recommendations: data.recommendations,
        });
        break;
      case "chat:error":
        this.handlers.onError?.(data.message || "发送失败");
        break;
      case "unread:count":
        if (typeof data.count === "number") {
          this.handlers.onUnread?.(data.count);
        }
        break;
      default:
        break;
    }
  }

  private startPing() {
    this.stopPing();
    this.pingTimer = setInterval(() => this.send({ type: "ping" }), 25000);
  }

  private stopPing() {
    if (this.pingTimer) {
      clearInterval(this.pingTimer);
      this.pingTimer = null;
    }
  }

  private scheduleReconnect() {
    if (this.reconnectTimer) return;
    this.reconnectTimer = setTimeout(() => {
      this.reconnectTimer = null;
      this.connect(this.handlers);
    }, 3000);
  }
}

let sharedClient: ChatSocketClient | null = null;

export function getChatSocketClient(): ChatSocketClient {
  if (!sharedClient) {
    sharedClient = new ChatSocketClient();
  }
  return sharedClient;
}
