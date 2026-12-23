import MarkdownIt from "markdown-it";
import texmath from "markdown-it-texmath";
import katex from "katex";
import type { ChatRecommendedProductVo } from "@/api/chat";

export interface RenderChatMessageOptions {
  siteOrigin?: string;
  recommendations?: ChatRecommendedProductVo[];
}

const md = new MarkdownIt({
  breaks: true,
  linkify: true,
  html: false,
});

md.use(texmath, {
  engine: katex,
  delimiters: "brackets",
  katexOptions: {
    throwOnError: false,
    strict: "ignore",
    output: "html",
  },
});

function escapeHtml(text: string): string {
  return text
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
}

function escapeMarkdownLabel(text: string): string {
  return text.replace(/([\[\]\\])/g, "\\$1");
}

function buildProductNameMap(recommendations?: ChatRecommendedProductVo[]): Map<number, string> {
  const map = new Map<number, string>();
  for (const item of recommendations ?? []) {
    if (item.productId && item.name) {
      map.set(item.productId, item.name);
    }
  }
  return map;
}

/**
 * 将 AI 回复中的 /product/{id} 转为 Markdown 链接（优先使用商品名作为链接文字）
 */
export function linkifyProductPaths(content: string, options: RenderChatMessageOptions = {}): string {
  const origin = options.siteOrigin?.replace(/\/$/, "") ?? "";
  const nameById = buildProductNameMap(options.recommendations);

  return content.replace(
    /(?<![(\[])(?:https?:\/\/[^\s/]+)?(\/product\/(\d+))/gi,
    (_match, path: string, idStr: string) => {
      const id = Number(idStr);
      const label = nameById.get(id) ?? `商品 #${id}`;
      const href = origin ? `${origin}${path}` : path;
      return `[${escapeMarkdownLabel(label)}](${href})`;
    }
  );
}

function markProductLinks(html: string): string {
  return html.replace(
    /<a href="([^"]*\/product\/(\d+)[^"]*)">/g,
    '<a class="chat-product-link" data-product-id="$2" href="$1">'
  );
}

/**
 * 将 AI 回复渲染为 HTML（Markdown + LaTeX + 商品链接）
 */
export function renderChatMessage(content: string, options: RenderChatMessageOptions = {}): string {
  if (!content?.trim()) {
    return "";
  }
  try {
    const prepared = linkifyProductPaths(content, options);
    return markProductLinks(md.render(prepared));
  } catch {
    return `<p>${escapeHtml(content).replace(/\n/g, "<br>")}</p>`;
  }
}

export function isInternalProductHref(href: string): string | null {
  try {
    const url = new URL(href, typeof window !== "undefined" ? window.location.origin : "http://localhost");
    const match = url.pathname.match(/^\/product\/(\d+)$/);
    if (!match) return null;
    if (typeof window !== "undefined" && url.origin !== window.location.origin) {
      return null;
    }
    return url.pathname;
  } catch {
    return null;
  }
}
