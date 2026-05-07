import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    // 存储所有角色的登录信息
    userMap: JSON.parse(localStorage.getItem('userMap')) || {},
    // 当前激活的角色类型 (用于响应式更新 UI)
    currentRoleType: null
  }),
  actions: {
    setLogin(info) {
      const roleType = Number(info.roleType)
      this.userMap[roleType] = info
      this.currentRoleType = roleType
      localStorage.setItem('userMap', JSON.stringify(this.userMap))
    },
    setCurrentRole(roleType) {
      this.currentRoleType = roleType ? Number(roleType) : null
    },
    logout(roleType) {
      const type = roleType || this.currentRoleType
      if (type) {
        delete this.userMap[Number(type)]
        delete this.userMap[String(type)]
        if (this.currentRoleType === Number(type)) this.currentRoleType = null
      } else {
        this.userMap = {}
        this.currentRoleType = null
      }
      localStorage.setItem('userMap', JSON.stringify(this.userMap))
    }
  },
  getters: {
    // 基础信息获取
    userInfo: (state) => {
      return state.userMap[state.currentRoleType] || state.userMap[String(state.currentRoleType)] || null
    },
    roleType: (state) => state.currentRoleType,
    isLoggedIn: (state) => !!state.userInfo,
    // 检查特定角色是否已登录 (同时检查数字和字符串键)
    hasRole: (state) => (roleType) => {
      return !!(state.userMap[roleType] || state.userMap[String(roleType)])
    }
  }
})
