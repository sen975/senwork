<template>
  <div class="nav-bar">
    <div class="nav-container">
      <div class="nav-left">
        <router-link to="/" class="logo">
          <el-icon><Shop /></el-icon>
          <span>校园二手交易</span>
        </router-link>
      </div>

      <div class="nav-center">
        <el-menu mode="horizontal" :ellipsis="false" router>
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/products">闲置市场</el-menu-item>
          <el-menu-item index="/requests">求购专区</el-menu-item>
          <el-menu-item index="/ai-customer-service">小森助手</el-menu-item>
        </el-menu>
      </div>

      <div class="nav-right">
        <template v-if="userStore.isLoggedIn">
          <el-button type="primary" @click="$router.push('/publish')">
            <el-icon><Plus /></el-icon>
            发布闲置
          </el-button>
          <el-dropdown>
            <span class="user-info">
              <el-avatar :size="32" :src="userStore.userInfo?.avatar">
                {{ userStore.userInfo?.nickname?.charAt(0) }}
              </el-avatar>
              <span class="username">{{ userStore.userInfo?.nickname }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <template v-if="isAdmin">
                  <el-dropdown-item @click="$router.push('/admin/users')">
                    <el-icon><Setting /></el-icon>用户管理
                  </el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/admin/verifications')">
                    <el-icon><Checked /></el-icon>认证审核
                  </el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/admin/products')">
                    <el-icon><Goods /></el-icon>商品审核
                  </el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/admin/reports')">
                    <el-icon><Warning /></el-icon>投诉处理
                  </el-dropdown-item>
                </template>
                <el-dropdown-item @click="$router.push('/profile')">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item @click="$router.push('/my-products')">
                  <el-icon><Goods /></el-icon>我的发布
                </el-dropdown-item>
                <el-dropdown-item @click="$router.push('/my-requests')">
                  <el-icon><List /></el-icon>我的求购
                </el-dropdown-item>
                <el-dropdown-item @click="$router.push('/my-orders')">
                  <el-icon><List /></el-icon>我的订单
                </el-dropdown-item>
                <el-dropdown-item @click="$router.push('/my-reports')">
                  <el-icon><Warning /></el-icon>我的投诉
                </el-dropdown-item>
                <el-dropdown-item @click="$router.push('/chat')">
                  <el-icon><ChatDotRound /></el-icon>我的消息
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>

        <template v-else>
          <el-button @click="$router.push('/login')">登录</el-button>
          <el-button type="primary" @click="$router.push('/register')">注册</el-button>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import {
  ChatDotRound,
  Checked,
  Goods,
  List,
  Plus,
  Setting,
  Shop,
  SwitchButton,
  User,
  Warning
} from '@element-plus/icons-vue'

const userStore = useUserStore()
const router = useRouter()
const isAdmin = computed(() => userStore.userInfo?.role === 'ADMIN')

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('退出登录成功')
  router.push('/')
}
</script>

<style scoped>
.nav-bar {
  height: 60px;
  background: var(--surface-card);
  border-bottom: 1px solid var(--border-soft);
  box-shadow: 0 4px 16px rgba(255, 90, 31, 0.08);
}

.nav-container {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.nav-left .logo {
  display: flex;
  align-items: center;
  font-size: 20px;
  font-weight: bold;
  color: var(--brand-primary);
  text-decoration: none;
}

.nav-left .logo .el-icon {
  font-size: 28px;
  margin-right: 8px;
}

.nav-center .el-menu {
  border: none;
  --el-menu-active-color: var(--brand-primary);
  --el-menu-hover-text-color: var(--brand-primary);
  --el-menu-hover-bg-color: #fff3ec;
  --el-menu-item-height: 60px;
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 20px;
  transition: background-color 0.2s;
}

.user-info:hover {
  background-color: #fff3ec;
}

.username {
  margin-left: 8px;
  font-size: 14px;
  color: var(--text-main);
}
</style>
