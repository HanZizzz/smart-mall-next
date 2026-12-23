<template>
  <div ref="rootRef" class="chat-message-content" v-html="html" @click="onContentClick" />
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { useRouter } from "vue-router";
import type { ChatRecommendedProductVo } from "@/api/chat";
import { isInternalProductHref, renderChatMessage } from "@/utils/renderChatMessage";
import "katex/dist/katex.min.css";

const props = defineProps<{
  content: string;
  recommendations?: ChatRecommendedProductVo[];
}>();

const router = useRouter();
const rootRef = ref<HTMLElement | null>(null);

const html = computed(() =>
  renderChatMessage(props.content, {
    siteOrigin: typeof window !== "undefined" ? window.location.origin : "",
    recommendations: props.recommendations,
  })
);

const onContentClick = (event: MouseEvent) => {
  const target = event.target as HTMLElement | null;
  const anchor = target?.closest("a");
  if (!anchor) return;

  const href = anchor.getAttribute("href");
  if (!href) return;

  const internalPath = isInternalProductHref(href);
  if (!internalPath) return;

  event.preventDefault();
  router.push(internalPath);
};
</script>

<style scoped lang="scss">
.chat-message-content {
  white-space: normal;
  word-break: break-word;

  :deep(p) {
    margin: 0 0 0.65em;
    &:last-child {
      margin-bottom: 0;
    }
  }

  :deep(ul),
  :deep(ol) {
    margin: 0.4em 0 0.65em;
    padding-left: 1.4em;
  }

  :deep(li) {
    margin-bottom: 0.25em;
  }

  :deep(code) {
    padding: 0.1em 0.35em;
    border-radius: 4px;
    font-size: 0.9em;
    background: rgba(0, 0, 0, 0.06);
  }

  :deep(pre) {
    margin: 0.5em 0;
    padding: 10px 12px;
    border-radius: 8px;
    overflow-x: auto;
    background: rgba(0, 0, 0, 0.05);
  }

  :deep(pre code) {
    padding: 0;
    background: transparent;
  }

  :deep(a) {
    color: inherit;
    text-decoration: underline;
    text-underline-offset: 2px;
  }

  :deep(a.chat-product-link) {
    color: #2563eb;
    font-weight: 500;
    text-decoration: underline;
    text-underline-offset: 2px;

    &:hover {
      color: #1d4ed8;
    }
  }

  :deep(.katex-display) {
    margin: 0.6em 0;
    overflow-x: auto;
    overflow-y: hidden;
  }
}
</style>
