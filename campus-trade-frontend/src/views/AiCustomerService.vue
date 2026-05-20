<template>
  <div class="page-shell">
    <div class="container page-container--narrow ai-page">
      <div class="page-header ai-header">
        <div>
          <h1 class="page-title">小森助手</h1>
          <p class="page-subtitle">支持商品价格建议，也能根据你的需求推荐站内在售商品。</p>
        </div>
      </div>

      <el-tabs v-model="activeTab" class="section-card ai-tabs">
        <el-tab-pane label="商品推荐" name="chat">
          <div class="panel-block">
            <el-alert
              type="info"
              :closable="false"
              show-icon
              class="page-alert"
              title="AI 只会基于站内在售商品做推荐，返回推荐理由和商品链接，不会编造站外商品。"
            />

            <el-form
              ref="chatFormRef"
              :model="chatForm"
              :rules="chatRules"
              label-position="top"
              class="ai-form"
            >
              <el-form-item label="想买什么" prop="message">
                <el-input
                  v-model="chatForm.message"
                  type="textarea"
                  :rows="3"
                  maxlength="200"
                  show-word-limit
                  placeholder="例如：想找一台适合上课记笔记的二手 iPad，预算 2000 左右"
                />
              </el-form-item>

              <el-row :gutter="20">
                <el-col :span="8">
                  <el-form-item label="分类">
                    <el-select v-model="chatForm.category" clearable placeholder="不限" style="width: 100%">
                      <el-option label="数码产品" value="数码产品" />
                      <el-option label="图书教材" value="图书教材" />
                      <el-option label="生活用品" value="生活用品" />
                      <el-option label="服装配饰" value="服装配饰" />
                      <el-option label="运动户外" value="运动户外" />
                      <el-option label="其他" value="其他" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="成色">
                    <el-select v-model="chatForm.conditionLevel" clearable placeholder="不限" style="width: 100%">
                      <el-option label="全新" value="全新" />
                      <el-option label="几乎全新" value="几乎全新" />
                      <el-option label="轻微使用痕迹" value="轻微使用痕迹" />
                      <el-option label="明显使用痕迹" value="明显使用痕迹" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="推荐数量">
                    <el-input-number v-model="chatForm.limit" :min="1" :max="10" style="width: 100%" />
                  </el-form-item>
                </el-col>
              </el-row>

              <div class="form-actions">
                <el-button type="primary" :loading="chatLoading" @click="handleChatSubmit">获取推荐</el-button>
                <el-button @click="handleChatReset">重置</el-button>
              </div>
            </el-form>

            <div v-if="chatResult" class="result-card section-card nested-card">
              <div class="result-header">
                <h2>{{ chatResult.title || 'AI 商品推荐' }}</h2>
                <el-tag :type="chatResult.success ? 'success' : 'warning'">
                  {{ chatResult.success ? 'AI生成' : '兜底结果' }}
                </el-tag>
              </div>

              <el-alert
                v-if="chatResult.errorMessage"
                :title="chatResult.errorMessage"
                type="warning"
                :closable="false"
                show-icon
                class="result-alert"
              />

              <div v-if="chatResult.summary" class="summary-box">
                {{ chatResult.summary }}
              </div>

              <div class="answer-content">{{ chatResult.answer || '暂无推荐说明' }}</div>

              <div v-if="chatResult.products?.length" class="recommend-list">
                <div
                  v-for="item in chatResult.products"
                  :key="item.productId"
                  class="recommend-item"
                  @click="goToProduct(item.routePath)"
                >
                  <el-image :src="item.coverImage" fit="cover" class="recommend-cover">
                    <template #error>
                      <div class="recommend-cover recommend-cover--placeholder">暂无图片</div>
                    </template>
                  </el-image>
                  <div class="recommend-content">
                    <div class="recommend-title">{{ item.title || '未命名商品' }}</div>
                    <div class="recommend-price">￥{{ item.price ?? '--' }}</div>
                    <div class="recommend-reason">{{ item.reason || '适合你的当前需求' }}</div>
                    <el-link type="primary" @click.stop="goToProduct(item.routePath)">查看商品详情</el-link>
                  </div>
                </div>
              </div>
              <el-empty v-else description="暂无可推荐商品" />
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="价格建议" name="pricing">
          <div class="panel-block">
            <el-alert
              type="info"
              :closable="false"
              show-icon
              class="page-alert"
              title="输入商品信息后，AI 会结合站内相似商品给出建议发布价和说明。"
            />

            <el-form
              ref="pricingFormRef"
              :model="pricingForm"
              :rules="pricingRules"
              label-position="top"
              class="ai-form"
            >
              <el-form-item label="商品标题" prop="title">
                <el-input v-model="pricingForm.title" placeholder="例如：iPad Air 5 64G" maxlength="50" show-word-limit />
              </el-form-item>

              <el-form-item label="商品描述" prop="description">
                <el-input
                  v-model="pricingForm.description"
                  type="textarea"
                  placeholder="请尽量补充品牌、型号、购买时间、配件情况、使用痕迹等信息"
                  :rows="4"
                  maxlength="500"
                  show-word-limit
                />
              </el-form-item>

              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="分类" prop="category">
                    <el-select v-model="pricingForm.category" placeholder="请选择分类" style="width: 100%">
                      <el-option label="数码产品" value="数码产品" />
                      <el-option label="图书教材" value="图书教材" />
                      <el-option label="生活用品" value="生活用品" />
                      <el-option label="服装配饰" value="服装配饰" />
                      <el-option label="运动户外" value="运动户外" />
                      <el-option label="其他" value="其他" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="新旧程度" prop="conditionLevel">
                    <el-select v-model="pricingForm.conditionLevel" placeholder="请选择新旧程度" style="width: 100%">
                      <el-option label="全新" value="全新" />
                      <el-option label="几乎全新" value="几乎全新" />
                      <el-option label="轻微使用痕迹" value="轻微使用痕迹" />
                      <el-option label="明显使用痕迹" value="明显使用痕迹" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item label="原价" prop="originalPrice">
                <el-input-number v-model="pricingForm.originalPrice" :min="0.01" :precision="2" style="width: 100%" />
              </el-form-item>

              <div class="form-actions">
                <el-button type="primary" :loading="pricingLoading" @click="handlePricingSubmit">生成价格建议</el-button>
                <el-button @click="handlePricingReset">重置</el-button>
              </div>
            </el-form>

            <div v-if="pricingResult" class="result-card section-card nested-card">
              <div class="result-header">
                <h2>{{ pricingResult.title || '价格建议' }}</h2>
                <el-tag :type="pricingResult.success ? 'success' : 'warning'">
                  {{ pricingResult.success ? 'AI生成' : '规则兜底' }}
                </el-tag>
              </div>

              <el-alert
                v-if="pricingResult.errorMessage"
                :title="pricingResult.errorMessage"
                type="warning"
                :closable="false"
                show-icon
                class="result-alert"
              />

              <div v-if="pricingResult.summary" class="summary-box">
                {{ pricingResult.summary }}
              </div>

              <div class="answer-content">{{ pricingResult.suggestion }}</div>

              <div v-if="pricingResult.reason" class="result-reason">
                说明：{{ pricingResult.reason }}
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPricingSuggestion, getProductRecommendations } from '@/api/ai'

const router = useRouter()
const activeTab = ref('chat')

const chatFormRef = ref()
const pricingFormRef = ref()
const chatLoading = ref(false)
const pricingLoading = ref(false)
const chatResult = ref(null)
const pricingResult = ref(null)

const chatForm = reactive({
  message: '',
  category: '',
  conditionLevel: '',
  limit: 5
})

const pricingForm = reactive({
  title: '',
  description: '',
  category: '',
  conditionLevel: '',
  originalPrice: null
})

const chatRules = {
  message: [{ required: true, message: '请输入你的需求', trigger: 'blur' }]
}

const pricingRules = {
  title: [{ required: true, message: '请输入商品标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  conditionLevel: [{ required: true, message: '请选择新旧程度', trigger: 'change' }],
  originalPrice: [{ required: true, message: '请输入原价', trigger: 'blur' }]
}

const isTimeoutError = (error) => error?.code === 'ECONNABORTED' || String(error?.message || '').toLowerCase().includes('timeout')

const validateForm = async (formRef) => {
  if (!formRef?.value) {
    return false
  }
  try {
    await formRef.value.validate()
    return true
  } catch {
    return false
  }
}

const handleChatSubmit = async () => {
  const valid = await validateForm(chatFormRef)
  if (!valid) {
    return
  }

  chatLoading.value = true
  try {
    const res = await getProductRecommendations({ ...chatForm })
    if (res.code === 200) {
      chatResult.value = res.data
      ElMessage.success(res.data.success ? '已生成商品推荐' : '已返回站内兜底推荐')
    }
  } catch (error) {
    if (isTimeoutError(error)) {
      ElMessage.error('推荐请求超时，请稍后重试')
    } else {
      ElMessage.error(error.response?.data?.message || '获取商品推荐失败')
    }
  } finally {
    chatLoading.value = false
  }
}

const handlePricingSubmit = async () => {
  const valid = await validateForm(pricingFormRef)
  if (!valid) {
    return
  }

  pricingLoading.value = true
  try {
    const res = await getPricingSuggestion({ ...pricingForm })
    if (res.code === 200) {
      pricingResult.value = res.data
      ElMessage.success(res.data.success ? '价格建议生成成功' : '已返回规则估价结果')
    }
  } catch (error) {
    if (isTimeoutError(error)) {
      ElMessage.error('请求超时，请稍后重试；如果 AI 较慢，系统会返回兜底结果')
    } else {
      ElMessage.error(error.response?.data?.message || '生成价格建议失败')
    }
  } finally {
    pricingLoading.value = false
  }
}

const handleChatReset = () => {
  chatForm.message = ''
  chatForm.category = ''
  chatForm.conditionLevel = ''
  chatForm.limit = 5
  chatResult.value = null
  chatFormRef.value?.clearValidate()
}

const handlePricingReset = () => {
  pricingForm.title = ''
  pricingForm.description = ''
  pricingForm.category = ''
  pricingForm.conditionLevel = ''
  pricingForm.originalPrice = null
  pricingResult.value = null
  pricingFormRef.value?.clearValidate()
}

const goToProduct = (routePath) => {
  if (!routePath) {
    return
  }
  router.push(routePath)
}
</script>

<style scoped>
.ai-page {
  padding-bottom: 28px;
}

.ai-header {
  margin-bottom: 16px;
}

.page-subtitle {
  color: var(--text-secondary);
  margin-top: 6px;
}

.ai-tabs {
  padding: 20px;
}

.panel-block {
  padding-top: 6px;
}

.page-alert {
  margin-bottom: 20px;
}

.ai-form,
.nested-card {
  padding: 0;
}

.form-actions {
  display: flex;
  gap: 12px;
}

.result-card {
  margin-top: 20px;
}

.result-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.result-header h2 {
  margin: 0;
  font-size: 22px;
  color: var(--text-main);
}

.result-alert {
  margin-bottom: 16px;
}

.summary-box {
  padding: 14px 16px;
  border-radius: var(--radius-md);
  background: #fff6ef;
  border: 1px solid #ffd9c6;
  color: var(--brand-primary-dark);
  font-weight: 600;
  margin-bottom: 16px;
}

.answer-content {
  white-space: pre-wrap;
  line-height: 1.8;
  color: var(--text-main);
}

.result-reason {
  margin-top: 16px;
  color: var(--text-secondary);
}

.recommend-list {
  margin-top: 20px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.recommend-item {
  display: flex;
  gap: 14px;
  border: 1px solid var(--border-soft);
  border-radius: var(--radius-md);
  padding: 14px;
  background: var(--surface-soft);
  cursor: pointer;
}

.recommend-cover {
  width: 96px;
  height: 96px;
  border-radius: 12px;
  flex-shrink: 0;
  overflow: hidden;
}

.recommend-cover--placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f4f4f5;
  color: var(--text-muted);
  font-size: 12px;
}

.recommend-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.recommend-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-main);
}

.recommend-price {
  color: var(--brand-accent);
  font-size: 18px;
  font-weight: 700;
}

.recommend-reason {
  color: var(--text-secondary);
  line-height: 1.6;
}

@media (max-width: 768px) {
  .ai-tabs {
    padding: 16px;
  }

  .form-actions {
    flex-direction: column;
  }

  .result-header {
    align-items: flex-start;
    flex-direction: column;
  }

  .recommend-item {
    flex-direction: column;
  }
}
</style>
