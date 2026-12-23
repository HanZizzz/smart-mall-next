<template>
  <Teleport to="body">
    <template v-if="widgetVisible">
      <Transition name="chat-panel">
        <div v-show="open" class="floating-chat-panel">
          <header class="panel-header">
            <div class="panel-title">
              <span class="panel-label">Concierge</span>
              <span class="panel-heading">智能客服</span>
              <span v-if="productId" class="panel-context">Product #{{ productId }}</span>
            </div>
            <div class="panel-actions">
              <button type="button" class="text-action" @click="startNewChat">新对话</button>
              <span class="action-divider" />
              <button type="button" class="text-action" @click="goFullPage">完整页</button>
              <button type="button" class="icon-action" aria-label="关闭" @click="open = false">
                <el-icon :size="16"><Close /></el-icon>
              </button>
            </div>
          </header>

          <div ref="messageListRef" class="panel-messages">
            <div v-if="messages.length === 0" class="welcome-box">
              <p class="welcome-greeting">How may we help?</p>
              <p class="welcome-desc">
                退货退款、物流查询、优惠券使用——随时问我。
              </p>
            </div>
            <div
              v-for="msg in messages"
              :key="msg.id ?? String(msg.createTime) + msg.content"
              class="message-block"
              :class="msg.senderType === 0 ? 'is-user' : 'is-ai'"
            >
              <div class="message-row">
                <div v-if="msg.senderType === 0" class="bubble">{{ msg.content }}</div>
                <div v-else class="bubble">
                  <ChatMessageContent
                    :content="msg.content"
                    :recommendations="msg.recommendations"
                  />
                </div>
              </div>
              <ChatProductCards
                v-if="msg.senderType !== 0 && msg.recommendations?.length"
                :items="msg.recommendations"
              />
            </div>
            <div v-if="sending && streamingMessageId == null" class="message-row is-ai">
              <div class="bubble typing">
                <span class="typing-dot" />
                <span class="typing-dot" />
                <span class="typing-dot" />
              </div>
            </div>
          </div>

          <footer class="panel-footer">
            <el-input
              v-model="inputText"
              type="textarea"
              :rows="2"
              placeholder="Message"
              maxlength="2000"
              resize="none"
              class="chat-input"
              @keyup.enter.exact.prevent="handleSend"
            />
            <div class="footer-actions">
              <button
                v-if="currentChatId"
                type="button"
                class="btn-ghost"
                @click="handleClose"
              >
                结束
              </button>
              <button
                type="button"
                class="btn-send"
                :disabled="sending || !inputText.trim()"
                @click="handleSend"
              >
                {{ sending ? "Sending" : "Send" }}
              </button>
            </div>
          </footer>
        </div>
      </Transition>

      <button
        type="button"
        class="floating-chat-fab"
        :class="{ 'is-open': open }"
        :aria-label="open ? '关闭客服' : '打开 AI 客服'"
        @click="togglePanel"
      >
        <el-icon :size="22">
          <Close v-if="open" />
          <ChatDotRound v-else />
        </el-icon>
        <span v-if="!open && unreadCount > 0" class="fab-badge">{{ unreadCount > 9 ? "9+" : unreadCount }}</span>
      </button>
    </template>
  </Teleport>
</template>

<script setup lang="ts">
import { ref, computed, nextTick, watch, onMounted, onUnmounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { ChatDotRound, Close } from "@element-plus/icons-vue";
import { closeChatSession, type ChatMessageItemVo } from "@/api/chat";
import ChatProductCards from "@/components/ChatProductCards.vue";
import ChatMessageContent from "@/components/ChatMessageContent.vue";
import { useUserInfoStore } from "@/stores/user";
import { useChatStream } from "@/composables/useChatStream";

const HIDDEN_PATHS = new Set(["/chat"]);
const HIDDEN_PREFIXES = ["/admin", "/merchant"];

const route = useRoute();
const router = useRouter();
const userStore = useUserInfoStore();

const open = ref(false);
const messages = ref<ChatMessageItemVo[]>([]);
const currentChatId = ref<number | null>(null);
const inputText = ref("");
const messageListRef = ref<HTMLElement | null>(null);

const productId = computed(() => {
  if (route.name === "ProductDetails" && route.params.id) {
    return Number(route.params.id);
  }
  const q = route.query.productId;
  return q ? Number(q) : undefined;
});

const orderNo = computed(() => {
  const v = route.query.orderNo;
  return typeof v === "string" ? v : undefined;
});

const scrollToBottom = () => {
  nextTick(() => {
    const el = messageListRef.value;
    if (el) el.scrollTop = el.scrollHeight;
  });
};

const {
  sending,
  unreadCount,
  streamingMessageId,
  ensureConnected,
  setFocused,
  send: sendStream,
} = useChatStream({
  messages,
  currentChatId,
  productId: () => productId.value,
  orderNo: () => orderNo.value,
  scrollToBottom,
});

const widgetVisible = computed(() => {
  const path = route.path;
  if (HIDDEN_PATHS.has(path)) return false;
  return !HIDDEN_PREFIXES.some((prefix) => path.startsWith(prefix));
});

const togglePanel = () => {
  open.value = !open.value;
  setFocused(open.value);
};

const startNewChat = () => {
  currentChatId.value = null;
  messages.value = [];
};

const goFullPage = () => {
  open.value = false;
  router.push({
    path: "/chat",
    query: {
      ...(currentChatId.value ? { chatId: String(currentChatId.value) } : {}),
      ...(productId.value ? { productId: String(productId.value) } : {}),
      ...(orderNo.value ? { orderNo: orderNo.value } : {}),
    },
  });
};

const handleSend = async () => {
  const text = inputText.value?.trim();
  if (!text || sending.value) return;

  if (!userStore.requestInfo.token) {
    ElMessage.warning("请先登录后再使用 AI 客服");
    router.push("/login");
    return;
  }

  inputText.value = "";
  await sendStream(text);
};

const handleClose = async () => {
  if (!currentChatId.value) return;
  try {
    await closeChatSession(currentChatId.value);
    ElMessage.success("会话已结束");
    startNewChat();
  } catch {
    ElMessage.error("结束会话失败");
  }
};

watch(
  () => route.path,
  () => {
    open.value = false;
    setFocused(false);
  }
);

onMounted(() => {
  if (userStore.requestInfo.token) {
    ensureConnected();
    setFocused(false);
  }
});

onUnmounted(() => {
  setFocused(false);
});
</script>

<style scoped lang="scss">
@use "@/styles/variables.scss" as *;

.floating-chat-fab {
  position: fixed;
  right: 28px;
  bottom: 28px;
  z-index: 3000;
  width: 52px;
  height: 52px;
  padding: 0;
  border: 1px solid rgba(0, 0, 0, 0.08);
  border-radius: $border-radius-full;
  background: $color-text;
  color: $color-white;
  cursor: pointer;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: $transition-base;
  font-family: $font-family-base;

  .fab-badge {
    position: absolute;
    top: -2px;
    right: -2px;
    min-width: 18px;
    height: 18px;
    padding: 0 4px;
    border-radius: 9px;
    background: #c45656;
    color: #fff;
    font-size: 10px;
    line-height: 18px;
    text-align: center;
  }

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 12px 40px rgba(0, 0, 0, 0.16);
  }

  &.is-open {
    background: $color-white;
    color: $color-text;
    border-color: rgba(0, 0, 0, 0.12);
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  }
}

.floating-chat-panel {
  position: fixed;
  right: 28px;
  bottom: 96px;
  z-index: 3000;
  width: 360px;
  max-width: calc(100vw - 40px);
  height: 540px;
  max-height: calc(100vh - 128px);
  background: $color-white;
  border-radius: $border-radius-md;
  border: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  font-family: $font-family-base;
}

.panel-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  padding: 28px 28px 20px;
  background: $color-white;

  .panel-title {
    display: flex;
    flex-direction: column;
    gap: 6px;
  }

  .panel-label {
    font-size: $font-size-xs;
    font-weight: 400;
    letter-spacing: 2px;
    text-transform: uppercase;
    color: $color-text-muted;
  }

  .panel-heading {
    font-size: $font-size-xl;
    font-weight: 300;
    letter-spacing: 0.5px;
    color: $color-text;
    line-height: 1.2;
  }

  .panel-context {
    font-size: $font-size-xs;
    font-weight: 400;
    letter-spacing: 0.3px;
    color: $color-text-muted;
    margin-top: 2px;
  }

  .panel-actions {
    display: flex;
    align-items: center;
    gap: 0;
    flex-shrink: 0;
    margin-top: 2px;
  }

  .text-action {
    border: none;
    background: none;
    padding: 4px 0;
    font-size: $font-size-xs;
    font-weight: 400;
    letter-spacing: 0.5px;
    color: $color-text-secondary;
    cursor: pointer;
    transition: color 0.25s ease;

    &:hover {
      color: $color-text;
    }
  }

  .action-divider {
    width: 1px;
    height: 10px;
    background: rgba(0, 0, 0, 0.1);
    margin: 0 12px;
  }

  .icon-action {
    border: none;
    background: none;
    padding: 4px;
    margin-left: 8px;
    color: $color-text-muted;
    cursor: pointer;
    display: flex;
    align-items: center;
    transition: color 0.25s ease;

    &:hover {
      color: $color-text;
    }
  }
}

.panel-messages {
  flex: 1;
  padding: 8px 28px 24px;
  overflow-y: auto;
  background: $color-white;

  &::-webkit-scrollbar {
    width: 4px;
  }

  &::-webkit-scrollbar-thumb {
    background: rgba(0, 0, 0, 0.08);
    border-radius: 2px;
  }
}

.welcome-box {
  padding: 32px 0 16px;

  .welcome-greeting {
    margin: 0 0 12px;
    font-size: $font-size-md;
    font-weight: 300;
    letter-spacing: 0.3px;
    color: $color-text;
    line-height: 1.5;
  }

  .welcome-desc {
    margin: 0;
    font-size: $font-size-sm;
    font-weight: 400;
    color: $color-text-muted;
    line-height: 1.8;
    max-width: 260px;
  }
}

.message-block {
  margin-bottom: 16px;

  &.is-user {
    display: flex;
    justify-content: flex-end;

    .message-row .bubble {
      background: $color-text;
      color: rgba(255, 255, 255, 0.92);
      border: none;
    }
  }

  &.is-ai {
    .message-row .bubble {
      background: transparent;
      color: $color-text-secondary;
      border: 1px solid rgba(0, 0, 0, 0.06);
    }
  }
}

.panel-messages > .message-row.is-ai {
  display: flex;
  margin-bottom: 16px;

  .bubble.typing {
    display: flex;
    align-items: center;
    gap: 5px;
    padding: 14px 18px;
    border: 1px solid rgba(0, 0, 0, 0.06);
    background: transparent;
    color: $color-text-muted;
  }
}

.message-row {
  display: flex;

  .bubble {
    max-width: 88%;
    padding: 12px 16px;
    border-radius: 2px;
    line-height: 1.65;
    font-size: $font-size-sm;
    font-weight: 400;
    white-space: pre-wrap;
    word-break: break-word;
  }
}

.typing-dot {
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: $color-text-muted;
  animation: typing-pulse 1.2s ease-in-out infinite;

  &:nth-child(2) {
    animation-delay: 0.15s;
  }

  &:nth-child(3) {
    animation-delay: 0.3s;
  }
}

@keyframes typing-pulse {
  0%,
  80%,
  100% {
    opacity: 0.25;
    transform: scale(0.85);
  }
  40% {
    opacity: 0.8;
    transform: scale(1);
  }
}

.panel-footer {
  padding: 20px 28px 28px;
  background: $color-white;
  border-top: 1px solid rgba(0, 0, 0, 0.04);

  .footer-actions {
    display: flex;
    justify-content: flex-end;
    align-items: center;
    gap: 16px;
    margin-top: 16px;
  }

  .btn-ghost {
    border: none;
    background: none;
    padding: 0;
    font-size: $font-size-xs;
    font-weight: 400;
    letter-spacing: 0.5px;
    color: $color-text-muted;
    cursor: pointer;
    transition: color 0.25s ease;

    &:hover {
      color: $color-text-secondary;
    }
  }

  .btn-send {
    border: 1px solid $color-text;
    background: $color-text;
    color: $color-white;
    padding: 8px 24px;
    font-size: $font-size-xs;
    font-weight: 400;
    letter-spacing: 1.5px;
    text-transform: uppercase;
    cursor: pointer;
    transition: $transition-base;

    &:hover:not(:disabled) {
      background: transparent;
      color: $color-text;
    }

    &:disabled {
      opacity: 0.35;
      cursor: not-allowed;
    }
  }
}

.chat-input {
  :deep(.el-textarea__inner) {
    border: none;
    border-bottom: 1px solid rgba(0, 0, 0, 0.08);
    border-radius: 0;
    padding: 8px 0 12px;
    font-size: $font-size-sm;
    font-weight: 400;
    color: $color-text;
    background: transparent;
    box-shadow: none;
    line-height: 1.6;
    resize: none;

    &::placeholder {
      color: $color-text-muted;
      letter-spacing: 0.3px;
    }

    &:focus {
      border-bottom-color: rgba(0, 0, 0, 0.2);
      box-shadow: none;
    }
  }
}

.chat-panel-enter-active,
.chat-panel-leave-active {
  transition: opacity 0.28s cubic-bezier(0.4, 0, 0.2, 1),
    transform 0.28s cubic-bezier(0.4, 0, 0.2, 1);
}

.chat-panel-enter-from,
.chat-panel-leave-to {
  opacity: 0;
  transform: translateY(8px);
}

@media (max-width: 480px) {
  .floating-chat-fab {
    right: 20px;
    bottom: 20px;
    width: 48px;
    height: 48px;
  }

  .floating-chat-panel {
    right: 20px;
    bottom: 84px;
    width: calc(100vw - 40px);
    height: min(540px, calc(100vh - 108px));
  }

  .panel-header,
  .panel-messages,
  .panel-footer {
    padding-left: 20px;
    padding-right: 20px;
  }
}
</style>
