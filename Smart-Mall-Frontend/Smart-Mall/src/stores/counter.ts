import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

// 定义 State 类型
interface State {
  starCount: number,
  cartCount: number,
};

export const useCounterStore = defineStore('counter', {
  state: (): State => ({// state 函数返回类型
    starCount: 0,
    cartCount: 0,
  }),
  actions: {
    setStarCount(starCount: number){
      this.starCount = starCount;
    },
    setCartCount(cartCount: number){
      this.cartCount = cartCount;
    },
    starCountAddOne(){
      this.starCount++;
    },
    cartCountAddOne(){
      this.cartCount++;
    },
    starContMinusOne(){
      this.starCount--;
    },
    cartContMinusOne(){
      this.cartCount--;
    },
    setCountInfo(starCount: number, cartCount: number) {
      this.starCount = starCount
      this.cartCount = cartCount
    },
    clearCountInfo() {
      this.starCount = 0
      this.cartCount = 0
    }
  }
})
