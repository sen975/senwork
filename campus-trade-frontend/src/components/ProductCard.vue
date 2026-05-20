<template>
  <div class="product-card" @click="goToDetail">
    <div class="product-image">
      <img v-if="mainImage" :src="mainImage" :alt="product.title" />
      <div v-else class="image-empty-tip">暂无图片，请谨慎甄别</div>
      <div class="image-tags">
        <span class="category-tag">{{ product.category || '校园好物' }}</span>
        <span class="condition-tag">{{ product.conditionLevel || '成色未知' }}</span>
      </div>
      <div v-if="product.status !== 'ON_SALE'" class="status-tag">
        {{ statusText }}
      </div>
    </div>
    <div class="product-info">
      <h3 class="product-title">{{ product.title }}</h3>
      <div class="product-price">
        <span class="current-price">￥{{ product.price }}</span>
        <span v-if="product.originalPrice" class="original-price">
          ￥{{ product.originalPrice }}
        </span>
      </div>
      <div class="product-meta">
        <span class="views">
          <el-icon><View /></el-icon>
          {{ product.viewCount }} 浏览
        </span>
        <span class="wants">
          <el-icon><Star /></el-icon>
          {{ product.wantCount }} 想要
        </span>
      </div>
      <div class="seller-info" @click.stop="goToUserProfile(product.userId)">
        <el-avatar :size="24" :src="product.user?.avatar">
          {{ product.user?.nickname?.charAt(0) }}
        </el-avatar>
        <span class="seller-name">{{ product.user?.nickname || '卖家' }}</span>
        <span class="trade-location">{{ product.tradeLocation || '校内自提' }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserProfileNavigation } from '@/composables/useUserProfileNavigation'
import { Star, View } from '@element-plus/icons-vue'

const props = defineProps({
  product: {
    type: Object,
    required: true
  }
})

const router = useRouter()
const { goToUserProfile } = useUserProfileNavigation()

const parsedImages = computed(() => {
  if (!props.product.images) {
    return []
  }

  try {
    const images = JSON.parse(props.product.images)
    return Array.isArray(images) ? images.filter(Boolean) : []
  } catch {
    return []
  }
})

const mainImage = computed(() => parsedImages.value[0] || '')

const statusText = computed(() => {
  const statusMap = {
    SOLD: '已售出',
    OFF_SHELF: '已下架'
  }
  return statusMap[props.product.status] || ''
})

const goToDetail = () => {
  router.push(`/product/${props.product.id}`)
}
</script>

<style scoped>
.product-card {
  background: var(--surface-card);
  border-radius: 14px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
  border: 1px solid var(--border-soft);
  box-shadow: 0 6px 20px rgba(255, 90, 31, 0.08);
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 26px rgba(255, 90, 31, 0.16);
}

.product-image {
  position: relative;
  width: 100%;
  padding-top: 72%;
  overflow: hidden;
  background: linear-gradient(135deg, #fff6f0 0%, #ffe8da 100%);
}

.product-image img,
.image-empty-tip {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.product-image img {
  object-fit: cover;
}

.image-empty-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
  color: var(--brand-primary-dark);
  font-size: 16px;
  font-weight: 700;
  text-align: center;
  line-height: 1.6;
}

.image-tags {
  position: absolute;
  left: 10px;
  top: 10px;
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.category-tag,
.condition-tag {
  font-size: 11px;
  font-weight: 600;
  color: #ffffff;
  padding: 4px 8px;
  border-radius: 999px;
  backdrop-filter: blur(2px);
}

.category-tag {
  background: rgba(255, 90, 31, 0.88);
}

.condition-tag {
  background: rgba(47, 47, 47, 0.72);
}

.status-tag {
  position: absolute;
  top: 8px;
  right: 8px;
  background: rgba(0, 0, 0, 0.62);
  color: white;
  padding: 4px 8px;
  border-radius: 8px;
  font-size: 12px;
}

.product-info {
  padding: 12px;
}

.product-title {
  font-size: 14px;
  color: var(--text-main);
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price {
  margin-bottom: 9px;
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.current-price {
  font-size: 22px;
  font-weight: 700;
  color: var(--brand-primary);
  line-height: 1;
}

.original-price {
  font-size: 12px;
  color: var(--text-muted);
  text-decoration: line-through;
}

.product-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: var(--text-muted);
  margin-bottom: 10px;
}

.product-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.seller-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-top: 10px;
  border-top: 1px solid #ffe9df;
}

.seller-name {
  font-size: 13px;
  color: var(--text-main);
  font-weight: 500;
}

.trade-location {
  margin-left: auto;
  font-size: 12px;
  color: var(--text-muted);
}
</style>
