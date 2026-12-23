import { ref, type Ref } from "vue";
import { ElMessage } from "element-plus";
import type { ChatMessageItemVo, ChatReplyVo } from "@/api/chat";
import { sendChatMessage } from "@/api/chat";
import { getChatSocketClient } from "@/composables/useChatSocket";

interface UseChatStreamOptions {
  messages: Ref<ChatMessageItemVo[]>;
  currentChatId: Ref<number | null>;
  productId?: () => number | undefined;
  orderNo?: () => string | undefined;
  scrollToBottom: () => void;
  onSessionsReload?: () => void | Promise<void>;
}

export function useChatStream(options: UseChatStreamOptions) {
  const sending = ref(false);
  const streamingMessageId = ref<number | null>(null);
  const unreadCount = ref(0);
  const chatSocket = getChatSocketClient();

  const bindSocketHandlers = () => {
    chatSocket.connect({
      onDelta: (chunk) => {
        if (streamingMessageId.value == null) return;
        const target = options.messages.value.find((m) => m.id === streamingMessageId.value);
        if (target) {
          target.content += chunk;
          options.scrollToBottom();
        }
      },
      onDone: async (body: ChatReplyVo) => {
        if (streamingMessageId.value != null) {
          const target = options.messages.value.find((m) => m.id === streamingMessageId.value);
          if (target) {
            target.content = body.reply;
            target.recommendations = body.recommendations;
          }
        }
        options.currentChatId.value = body.chatId;
        streamingMessageId.value = null;
        sending.value = false;
        if (body.cacheHitType === "FAQ") {
          ElMessage.success("已使用 FAQ 快速回复");
        }
        await options.onSessionsReload?.();
        options.scrollToBottom();
      },
      onError: (message) => {
        if (streamingMessageId.value != null) {
          options.messages.value = options.messages.value.filter(
            (m) => m.id !== streamingMessageId.value
          );
        }
        streamingMessageId.value = null;
        sending.value = false;
        ElMessage.error(message || "发送失败，请稍后重试");
      },
      onUnread: (count) => {
        unreadCount.value = count;
      },
    });
  };

  const ensureConnected = () => {
    bindSocketHandlers();
  };

  const setFocused = (focused: boolean) => {
    chatSocket.setFocused(focused);
  };

  const send = async (text: string) => {
    if (!text || sending.value) return false;

    sending.value = true;
    options.messages.value.push({
      id: Date.now(),
      senderType: 0,
      content: text,
    });
    options.scrollToBottom();

    ensureConnected();

    const wsReady = await chatSocket.ensureOpen();
    if (wsReady) {
      streamingMessageId.value = Date.now() + 1;
      options.messages.value.push({
        id: streamingMessageId.value,
        senderType: 1,
        content: "",
      });
      chatSocket.sendChat({
        chatId: options.currentChatId.value ?? undefined,
        content: text,
        productId: options.productId?.(),
        orderNo: options.orderNo?.(),
      });
      return true;
    }

    try {
      const res = (await sendChatMessage({
        chatId: options.currentChatId.value ?? undefined,
        content: text,
        productId: options.productId?.(),
        orderNo: options.orderNo?.(),
      })) as { body?: ChatReplyVo };

      const body = res.body;
      if (!body) throw new Error("empty response");

      options.currentChatId.value = body.chatId;
      options.messages.value.push({
        id: Date.now() + 1,
        senderType: 1,
        content: body.reply,
        recommendations: body.recommendations,
      });
      if (body.cacheHitType === "FAQ") {
        ElMessage.success("已使用 FAQ 快速回复");
      }
      await options.onSessionsReload?.();
      options.scrollToBottom();
      return true;
    } catch {
      options.messages.value.pop();
      ElMessage.error("发送失败，请稍后重试");
      return false;
    } finally {
      sending.value = false;
    }
  };

  return {
    sending,
    unreadCount,
    streamingMessageId,
    ensureConnected,
    setFocused,
    send,
    disconnect: () => chatSocket.disconnect(),
  };
}
