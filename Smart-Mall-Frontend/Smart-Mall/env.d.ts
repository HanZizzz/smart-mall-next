/// <reference types="vite/client" />
// 声明.vue文件类型
declare module '*.vue' {
    import type { DefineComponent } from 'vue'
    const component: DefineComponent<{}, {}, any>
    export default component
}

declare module 'vue' {
    // 导入Vue核心类型
    export * from '@vue/runtime-core'
    // 显式导出常用API，覆盖any类型
    export const createApp: typeof import('@vue/runtime-core').createApp
    export const ref: typeof import('@vue/runtime-core').ref
    export const reactive: typeof import('@vue/runtime-core').reactive
    export const computed: typeof import('@vue/runtime-core').computed
    export const watch: typeof import('@vue/runtime-core').watch
    export const watchEffect: typeof import('@vue/runtime-core').watchEffect
    export const onMounted: typeof import('@vue/runtime-core').onMounted
    export const onUnmounted: typeof import('@vue/runtime-core').onUnmounted
}

// 声明pinia类型
// declare module 'pinia' {
//     export * from 'pinia/dist/pinia'
//     export const createPinia: typeof import('pinia').createPinia
//     export const defineStore: typeof import('pinia').defineStore
// }

declare module '*.png'
declare module '*.jpg'
declare module '*.jpeg'
declare module '*.gif'
declare module '*.svg'
declare module '*.webp'

declare module "markdown-it-texmath";