<template>
  <div class="chat-page">
    <TopBar />
    <NavBar />

    <section class="chat-header">
      <div class="container">
        <h1 class="page-title">AI 智能客服</h1>
        <p class="page-subtitle">WebSocket 流式回复，支持 FAQ 缓存、商品推荐与对话历史</p>
      </div>
    </section>

    <section class="chat-content">
      <div class="container chat-layout">
        <aside class="session-panel">
          <div class="panel-title">
            <span>我的会话</span>
            <el-button type="primary" link @click="startNewChat">新对话</el-button>
          </div>
          <div v-if="sessions.length === 0" class="empty-hint">暂无会话，发送消息开始</div>
          <ul v-else class="session-list">
            <li
              v-for="s in sessions"
              :key="s.id"
              :class="{ active: currentChatId === s.id }"
              @click="selectSession(s.id)"
            >
              <span class="session-topic">{{ formatTopic(s.topic) }}</span>
              <span class="session-time">{{ formatTime(s.updateTime) }}</span>
            </li>
          </ul>
        </aside>

        <main class="message-panel">
          <div ref="messageListRef" class="message-list">
            <div v-if="messages.length === 0" class="welcome-box">
              <p>你好，我是 Smart-Mall 客服助手。</p>
              <p>你可以咨询：退货退款、运费、优惠券使用等。</p>
              <div v-if="productId" class="context-tag">当前商品 ID：{{ productId }}</div>
              <div v-if="orderNo" class="context-tag">当前订单：{{ orderNo }}</div>
            </div>
            <div
              v-for="msg in messages"
              :key="msg.id ?? msg.createTime + msg.content"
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
              <div class="bubble typing">正在思考...</div>
            </div>
          </div>

          <div class="input-bar">
            <el-input
              v-model="inputText"
              type="textarea"
              :rows="2"
              placeholder="输入您的问题..."
              maxlength="4000"
              show-word-limit
              @keyup.enter.exact.prevent="handleSend"
            />
            <div class="input-actions">
              <el-button v-if="currentChatId" plain @click="handleClose">结束会话</el-button>
              <el-button type="primary" :loading="sending" @click="handleSend">发送</el-button>
            </div>
          </div>
        </main>
      </div>
    </section>

    <Footer />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import TopBar from "@/components/TopBar.vue";
import NavBar from "@/components/NavBar.vue";
import Footer from "@/components/Footer.vue";
import {
  listChatSessions,
  listChatMessages,
  closeChatSession,
  type ChatMessageItemVo,
  type ChatSessionVo,
} from "@/api/chat";
import ChatProductCards from "@/components/ChatProductCards.vue";
import ChatMessageContent from "@/components/ChatMessageContent.vue";
import { useUserInfoStore } from "@/stores/user";
import { useChatStream } from "@/composables/useChatStream";

const route = useRoute();
const router = useRouter();
const userStore = useUserInfoStore();

const sessions = ref<ChatSessionVo[]>([]);
const messages = ref<ChatMessageItemVo[]>([]);
const currentChatId = ref<number | null>(null);
const inputText = ref("");
const messageListRef = ref<HTMLElement | null>(null);

const productId = computed(() => {
  const v = route.query.productId;
  return v ? Number(v) : undefined;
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

const formatTopic = (topic?: string) => {
  if (!topic) return "新对话";
  if (topic.startsWith("product:")) return `商品咨询 #${topic.replace("product:", "")}`;
  if (topic.startsWith("order:")) return `订单 ${topic.replace("order:", "")}`;
  return topic;
};

const formatTime = (t?: string) => {
  if (!t) return "";
  return t.replace("T", " ").slice(0, 16);
};

const loadSessions = async () => {
  try {
    const res = (await listChatSessions()) as { body?: ChatSessionVo[] };
    sessions.value = Array.isArray(res.body) ? res.body : [];
  } catch {
    sessions.value = [];
  }
};

const {
  sending,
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
  onSessionsReload: loadSessions,
});

const loadMessages = async (chatId: number) => {
  try {
    const res = (await listChatMessages(chatId)) as { body?: ChatMessageItemVo[] };
    messages.value = Array.isArray(res.body) ? res.body : [];
    scrollToBottom();
  } catch (e: unknown) {
    ElMessage.error("加载历史消息失败");
    messages.value = [];
  }
};

const selectSession = async (id: number) => {
  currentChatId.value = id;
  await loadMessages(id);
};

const startNewChat = () => {
  currentChatId.value = null;
  messages.value = [];
  router.replace({
    path: "/chat",
    query: {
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
    await loadSessions();
  } catch {
    ElMessage.error("结束会话失败");
  }
};

onMounted(async () => {
  if (!userStore.requestInfo.token) {
    ElMessage.warning("请先登录");
    router.push("/login");
    return;
  }
  ensureConnected();
  setFocused(true);
  await loadSessions();
  const qChatId = route.query.chatId;
  if (qChatId) {
    await selectSession(Number(qChatId));
  }
});

onUnmounted(() => {
  setFocused(false);
});
</script>

<style scoped lang="scss">
.chat-page {
  min-height: 100vh;
  background: #f7f8fa;
}
.chat-header {
  padding: 24px 0 8px;
  .page-title {
    margin: 0;
    font-size: 28px;
  }
  .page-subtitle {
    color: #909399;
    margin-top: 8px;
  }
}
.chat-layout {
  display: grid;
  grid-template-columns: 260px 1fr;
  gap: 16px;
  padding: 16px 0 40px;
  min-height: 520px;
}
.session-panel,
.message-panel {
  background: #fff;
  border-radius: 12px;
  border: 1px solid #ebeef5;
  overflow: hidden;
}
.session-panel {
  padding: 12px;
  .panel-title {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: 600;
    margin-bottom: 12px;
  }
  .empty-hint {
    color: #909399;
    font-size: 13px;
  }
  .session-list {
    list-style: none;
    padding: 0;
    margin: 0;
    li {
      padding: 10px;
      border-radius: 8px;
      cursor: pointer;
      margin-bottom: 6px;
      &:hover,
      &.active {
        background: #f0f9ff;
      }
      .session-topic {
        display: block;
        font-size: 14px;
      }
      .session-time {
        font-size: 12px;
        color: #909399;
      }
    }
  }
}
.message-panel {
  display: flex;
  flex-direction: column;
  min-height: 560px;
}
.message-list {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
  max-height: 480px;
}
.welcome-box {
  color: #606266;
  line-height: 1.8;
  .context-tag {
    display: inline-block;
    margin-top: 8px;
    margin-right: 8px;
    padding: 4px 10px;
    background: #ecf5ff;
    color: #409eff;
    border-radius: 4px;
    font-size: 12px;
  }
}
.message-block {
  margin-bottom: 12px;

  &.is-user {
    display: flex;
    flex-direction: column;
    align-items: flex-end;

    .message-row .bubble {
      background: #1a1a1a;
      color: #fff;
    }
  }

  &.is-ai .message-row .bubble {
    background: #f4f4f5;
    color: #303133;
  }
}

.message-row {
  display: flex;

  .bubble {
    max-width: 75%;
    padding: 10px 14px;
    border-radius: 12px;
    line-height: 1.6;
    white-space: pre-wrap;
    word-break: break-word;
  }
  .typing {
    color: #909399;
  }
}
.input-bar {
  border-top: 1px solid #ebeef5;
  padding: 12px 16px 16px;
  .input-actions {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
    margin-top: 8px;
  }
}
@media (max-width: 768px) {
  .chat-layout {
    grid-template-columns: 1fr;
  }
  .session-panel {
    max-height: 160px;
    overflow-y: auto;
  }
}
</style>
