import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, register, getCurrentUser } from '@/api/auth'

const TOKEN_STORAGE_KEY = 'token'

export function getStoredToken() {
  return sessionStorage.getItem(TOKEN_STORAGE_KEY) || ''
}

export function setStoredToken(token) {
  if (token) {
    sessionStorage.setItem(TOKEN_STORAGE_KEY, token)
  }
  localStorage.removeItem(TOKEN_STORAGE_KEY)
}

export function clearStoredToken() {
  sessionStorage.removeItem(TOKEN_STORAGE_KEY)
  localStorage.removeItem(TOKEN_STORAGE_KEY)
}

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const token = ref(getStoredToken())

  const isLoggedIn = computed(() => !!token.value)
  const userInfo = computed(() => user.value)

  async function loginAction(loginData) {
    const res = await login(loginData)
    if (res.code === 200) {
      user.value = res.data
      token.value = res.data.token
      setStoredToken(res.data.token)
      return res
    }
    throw new Error(res.message)
  }

  async function registerAction(registerData) {
    const res = await register(registerData)
    if (res.code === 200) {
      return res
    }
    throw new Error(res.message)
  }

  async function fetchCurrentUser() {
    if (!token.value) return
    try {
      const res = await getCurrentUser()
      if (res.code === 200) {
        user.value = res.data
      }
    } catch (error) {
      logout()
    }
  }

  function logout() {
    user.value = null
    token.value = ''
    clearStoredToken()
  }

  function updateUserInfo(info) {
    user.value = { ...user.value, ...info }
  }

  return {
    user,
    token,
    isLoggedIn,
    userInfo,
    loginAction,
    registerAction,
    fetchCurrentUser,
    logout,
    updateUserInfo
  }
})

