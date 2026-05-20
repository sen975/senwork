import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

export function useRequireLogin() {
  const router = useRouter()
  const userStore = useUserStore()

  const requireLogin = () => {
    if (userStore.isLoggedIn) {
      return true
    }

    ElMessage.warning('请先登录')
    router.push('/login')
    return false
  }

  return {
    requireLogin
  }
}
