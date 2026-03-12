import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: JSON.parse(localStorage.getItem('userInfo')) || null,
    roleType: localStorage.getItem('roleType') || null // 1-User, 2-Courier, 3-Admin
  }),
  actions: {
    setLogin(info) {
      this.userInfo = info
      this.roleType = info.roleType
      localStorage.setItem('userInfo', JSON.stringify(info))
      localStorage.setItem('roleType', info.roleType)
    },
    logout() {
      this.userInfo = null
      this.roleType = null
      localStorage.removeItem('userInfo')
      localStorage.removeItem('roleType')
    }
  },
  getters: {
    isLoggedIn: (state) => !!state.userInfo
  }
})
