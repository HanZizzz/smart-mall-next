import { defineStore } from 'pinia'

export const useLoginStore = defineStore('login', {
  state: () => ({
    account: '',
    password: '',
    remember: false
  }),
  actions: {
    setLoginInfo(account: string, password: string, remember: boolean) {
      this.account = account
      this.password = password
      this.remember = remember
    },
    clearLoginInfo() {
      this.account = ''
      this.password = ''
      this.remember = false
    }
  }
})
