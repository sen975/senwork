<template>
  <div class="home">
    <section class="hero">
      <div class="hero-inner container">
        <div class="hero-tag">校园认证用户 · 当面交易更安心</div>
        <h1>低价捡好物，今天就来逛校园闲置</h1>
        <p>学长学姐真实在售，手机数码、教材、宿舍好物，一站买齐更省心。</p>
        <div class="banner-actions">
          <el-button type="primary" size="large" @click="router.push('/products')">
            立即淘好物
          </el-button>
          <el-button size="large" @click="router.push('/requests')">
            看看大家在求什么
          </el-button>
        </div>
        <div class="selling-points">
          <div class="point-item">同校交易更放心</div>
          <div class="point-item">卖家信用可见</div>
          <div class="point-item">热门好物每天上新</div>
          <div class="point-item">砍价聊天一步直达</div>
        </div>
      </div>
    </section>

    <div class="container home-content">
      <div class="home-layout">
        <div class="home-main">
          <div class="section">
            <div class="section-header">
              <div>
                <h2>爆款闲置推荐</h2>
                <p>预算友好、成交快、学生党都在买</p>
              </div>
              <el-button text @click="router.push('/products')">查看更多 ></el-button>
            </div>
            <div class="product-grid">
              <ProductCard
                v-for="product in products"
                :key="product.id"
                :product="product"
              />
            </div>
          </div>

          <div class="section">
            <div class="section-header">
              <div>
                <h2>最新求购动态</h2>
                <p>看看同学正在找什么，快速匹配需求</p>
              </div>
              <el-button text @click="router.push('/requests')">查看更多 ></el-button>
            </div>
            <div class="request-list">
              <RequestCard
                v-for="request in requests"
                :key="request.id"
                :request="request"
              />
            </div>
          </div>
        </div>

        <aside class="home-aside">
          <div class="ai-entry-card">
            <div class="ai-entry-tag">小森助手</div>
            <h3>用 AI 帮你找商品、问价格</h3>
            <p>支持站内商品推荐和定价建议，只返回平台内在售商品，并可直接跳转查看详情。</p>
            <div class="ai-entry-points">
              <span>商品推荐</span>
              <span>价格建议</span>
              <span>站内结果直达</span>
            </div>
            <el-button type="primary" style="width: 100%" @click="router.push('/ai-customer-service')">
              打开小森助手
            </el-button>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getProducts } from '@/api/product'
import { getRequests } from '@/api/request'
import ProductCard from '@/components/ProductCard.vue'
import RequestCard from '@/components/RequestCard.vue'

const router = useRouter()
const products = ref([])
const requests = ref([])

onMounted(async () => {
  try {
    const [productsRes, requestsRes] = await Promise.all([
      getProducts({ page: 1, size: 8 }),
      getRequests({ page: 1, size: 5 })
    ])

    if (productsRes.code === 200) {
      products.value = productsRes.data.records || []
    }

    if (requestsRes.code === 200) {
      requests.value = requestsRes.data.records || []
    }
  } catch (error) {
    console.error('加载首页数据失败', error)
  }
})
</script>

<style scoped>
.home {
  min-height: 100vh;
  background: var(--surface-bg);
}

.hero {
  background: linear-gradient(135deg, #ff7d4f 0%, #ff5a1f 45%, #ff3b30 100%);
  color: white;
  padding: 56px 0 42px;
}

.hero-inner {
  text-align: center;
}

.hero-tag {
  display: inline-block;
  margin-bottom: 14px;
  padding: 8px 14px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 600;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.35);
}

.hero h1 {
  font-size: 46px;
  margin-bottom: 14px;
}

.hero p {
  font-size: 18px;
  margin-bottom: 28px;
  opacity: 0.95;
}

.banner-actions {
  display: flex;
  gap: 14px;
  justify-content: center;
  flex-wrap: wrap;
}

.selling-points {
  margin-top: 24px;
  display: flex;
  justify-content: center;
  gap: 12px;
  flex-wrap: wrap;
}

.point-item {
  padding: 8px 14px;
  border-radius: 999px;
  font-size: 13px;
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.28);
}

.home-content {
  padding: 32px 20px 40px;
}

.home-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 300px;
  gap: 24px;
  align-items: start;
}

.home-main {
  min-width: 0;
}

.home-aside {
  position: sticky;
  top: 88px;
}

.section {
  margin-bottom: 34px;
  background: var(--surface-card);
  border-radius: 14px;
  border: 1px solid var(--border-soft);
  box-shadow: 0 8px 28px rgba(255, 90, 31, 0.08);
  padding: 20px;
}

.section:last-child {
  margin-bottom: 0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
}

.section-header h2 {
  font-size: 24px;
  color: var(--text-main);
  margin-bottom: 4px;
}

.section-header p {
  color: var(--text-secondary);
  font-size: 14px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.request-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.ai-entry-card {
  background: linear-gradient(180deg, #fff7f2 0%, #ffffff 100%);
  border: 1px solid #ffd7c6;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(255, 90, 31, 0.08);
  padding: 20px;
}

.ai-entry-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 72px;
  height: 30px;
  padding: 0 12px;
  border-radius: 999px;
  background: #fff0e8;
  color: var(--brand-primary-dark);
  font-size: 12px;
  font-weight: 700;
  margin-bottom: 12px;
}

.ai-entry-card h3 {
  font-size: 22px;
  color: var(--text-main);
  margin-bottom: 10px;
}

.ai-entry-card p {
  font-size: 14px;
  line-height: 1.7;
  color: var(--text-secondary);
  margin-bottom: 16px;
}

.ai-entry-points {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.ai-entry-points span {
  padding: 6px 10px;
  border-radius: 999px;
  background: #fff3ec;
  color: var(--brand-primary-dark);
  font-size: 12px;
}

@media (max-width: 1100px) {
  .home-layout {
    grid-template-columns: 1fr;
  }

  .home-aside {
    position: static;
  }
}

@media (max-width: 1024px) {
  .product-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .request-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .hero h1 {
    font-size: 34px;
  }

  .hero p {
    font-size: 16px;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .product-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 520px) {
  .product-grid {
    grid-template-columns: 1fr;
  }
}
</style>
