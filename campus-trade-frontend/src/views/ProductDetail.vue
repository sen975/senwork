<template>
  <div class="page-shell">
    <div class="container" v-loading="loading">
      <div class="product-main section-card">
        <div class="product-gallery">
          <div class="main-image">
            <img v-if="currentImage" :src="currentImage" :alt="product.title" />
            <div v-else class="image-empty-tip">暂无图片，请谨慎甄别</div>
          </div>
          <div v-if="images.length > 1" class="image-list">
            <div
              v-for="(img, index) in images"
              :key="index"
              class="image-item"
              :class="{ active: currentIndex === index }"
              @click="currentIndex = index"
            >
              <img :src="img" :alt="`图片${index + 1}`" />
            </div>
          </div>
        </div>

        <div class="product-info">
          <h1 class="title">{{ product.title }}</h1>

          <div class="price-section">
            <span class="current-price">￥{{ product.price }}</span>
            <span v-if="product.originalPrice" class="original-price">
              原价 ￥{{ product.originalPrice }}
            </span>
          </div>

          <div class="meta-info">
            <div class="meta-item">
              <span class="label">新旧程度</span>
              <span class="value">{{ product.conditionLevel }}</span>
            </div>
            <div class="meta-item">
              <span class="label">分类</span>
              <span class="value">{{ product.category }}</span>
            </div>
            <div class="meta-item">
              <span class="label">交易地点</span>
              <span class="value">{{ product.tradeLocation }}</span>
            </div>
            <div class="meta-item">
              <span class="label">浏览</span>
              <span class="value">{{ product.viewCount }}</span>
            </div>
            <div class="meta-item">
              <span class="label">收藏</span>
              <span class="value">{{ product.wantCount }}</span>
            </div>
          </div>

          <div class="seller-info" @click="goToUserProfile(product.userId)">
            <el-avatar :size="48" :src="product.user?.avatar">
              {{ product.user?.nickname?.charAt(0) }}
            </el-avatar>
            <div class="seller-detail">
              <div class="seller-name">{{ product.user?.nickname || '卖家' }}</div>
              <div class="seller-meta">
                <span>信用分：{{ product.user?.creditScore ?? '--' }}</span>
                <el-tag v-if="product.user?.verified" type="success" size="small">已认证</el-tag>
              </div>
            </div>
          </div>

          <div class="action-buttons">
            <el-button
              :type="product.isWanted ? 'warning' : 'default'"
              @click="handleWant"
            >
              <el-icon><Star /></el-icon>
              {{ product.isWanted ? '取消收藏' : '加入收藏夹' }}
            </el-button>
            <el-button type="primary" @click="handleChat">
              <el-icon><ChatDotRound /></el-icon>
              联系卖家
            </el-button>
          </div>
        </div>
      </div>

      <div class="product-description section-card">
        <h2>商品描述</h2>
        <p>{{ product.description || '暂无描述' }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getProductDetail, wantProduct, unWantProduct } from '@/api/product'
import { getOrCreateRoom } from '@/api/chat'
import { useRequireLogin } from '@/composables/useRequireLogin'
import { useUserProfileNavigation } from '@/composables/useUserProfileNavigation'
import { ChatDotRound, Star } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const { requireLogin } = useRequireLogin()
const { goToUserProfile } = useUserProfileNavigation()

const loading = ref(false)
const product = ref({})
const currentIndex = ref(0)

const images = computed(() => {
  if (!product.value.images) {
    return []
  }

  try {
    const parsedImages = JSON.parse(product.value.images)
    return Array.isArray(parsedImages) ? parsedImages.filter(Boolean) : []
  } catch {
    return []
  }
})

const currentImage = computed(() => images.value[currentIndex.value] || '')

const fetchProduct = async () => {
  loading.value = true
  try {
    const res = await getProductDetail(route.params.id)
    if (res.code === 200) {
      product.value = res.data || {}
      currentIndex.value = 0
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '获取商品详情失败')
  } finally {
    loading.value = false
  }
}

const handleWant = async () => {
  if (!requireLogin()) {
    return
  }

  try {
    if (product.value.isWanted) {
      await unWantProduct(product.value.id)
      product.value.isWanted = false
      product.value.wantCount = Math.max(0, (product.value.wantCount || 0) - 1)
      ElMessage.success('已取消收藏')
    } else {
      await wantProduct(product.value.id)
      product.value.isWanted = true
      product.value.wantCount = (product.value.wantCount || 0) + 1
      ElMessage.success('已加入收藏夹')
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

const handleChat = async () => {
  if (!requireLogin()) {
    return
  }

  if (product.value.userId === userStore.userInfo?.id) {
    ElMessage.warning('不能和自己聊天')
    return
  }

  try {
    const res = await getOrCreateRoom({
      productId: product.value.id,
      otherUserId: product.value.userId
    })

    if (res.code === 200) {
      router.push({
        path: `/chat/${res.data.id}`,
        query: {
          productId: product.value.id,
          sourcePath: `/product/${product.value.id}`
        }
      })
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '创建聊天失败')
  }
}

onMounted(() => {
  fetchProduct()
})
</script>

<style scoped>
.product-main {
  display: flex;
  gap: 28px;
  margin-bottom: 16px;
}

.product-gallery {
  flex: 0 0 400px;
}

.main-image {
  width: 100%;
  padding-top: 100%;
  position: relative;
  border-radius: var(--radius-md);
  overflow: hidden;
  border: 1px solid var(--border-soft);
  background: var(--surface-soft);
}

.main-image img,
.image-empty-tip {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.main-image img {
  object-fit: cover;
}

.image-empty-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
  color: var(--brand-primary-dark);
  font-size: 18px;
  font-weight: 700;
  text-align: center;
  line-height: 1.6;
  background: linear-gradient(135deg, #fff6f0 0%, #ffe8da 100%);
}

.image-list {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.image-item {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-sm);
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
}

.image-item.active {
  border-color: var(--brand-primary);
}

.image-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  flex: 1;
  min-width: 0;
}

.title {
  font-size: 30px;
  color: var(--text-main);
  margin-bottom: 16px;
}

.price-section {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 20px;
}

.current-price {
  font-size: 32px;
  font-weight: 700;
  color: var(--brand-primary);
}

.original-price {
  color: var(--text-muted);
  text-decoration: line-through;
}

.meta-info {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px 18px;
  margin-bottom: 20px;
}

.meta-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 10px 12px;
  background: var(--surface-soft);
  border-radius: 10px;
}

.label {
  color: var(--text-secondary);
}

.value {
  color: var(--text-main);
  font-weight: 500;
}

.seller-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  border-radius: 12px;
  background: #fff7f2;
  cursor: pointer;
  margin-bottom: 20px;
}

.seller-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-main);
  margin-bottom: 4px;
}

.seller-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-secondary);
  font-size: 14px;
}

.action-buttons {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.product-description {
  padding: 24px;
}

.product-description h2 {
  font-size: 22px;
  margin-bottom: 14px;
  color: var(--text-main);
}

.product-description p {
  color: var(--text-secondary);
  line-height: 1.8;
  white-space: pre-wrap;
}

@media (max-width: 900px) {
  .product-main {
    flex-direction: column;
  }

  .product-gallery {
    flex: none;
  }
}
</style>
