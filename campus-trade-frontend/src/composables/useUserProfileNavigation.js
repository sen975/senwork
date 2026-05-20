import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

export function useUserProfileNavigation() {
  const router = useRouter()
  const userStore = useUserStore()

  const goToUserProfile = (userId) => {
    if (!userId) {
      return
    }

    if (userId === userStore.userInfo?.id) {
      router.push('/profile')
      return
    }

    router.push(`/users/${userId}`)
  }

  return {
    goToUserProfile
  }
}
