<template>
  <div class="page-shell">
    <div class="container page-container--narrow">
      <div class="page-header">
        <h1 class="page-title">{{ isEdit ? '编辑商品' : '发布闲置' }}</h1>
      </div>

      <el-alert
        type="info"
        :closable="false"
        show-icon
        class="audit-alert"
        :title="isEdit ? '修改后将重新进入审核，审核通过后才会重新上架。' : '商品提交后将进入平台审核，审核通过后才会展示到闲置市场。'"
      />

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="publish-form section-card">
        <el-form-item label="商品标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入商品标题" maxlength="50" show-word-limit />
        </el-form-item>

        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            placeholder="请详细描述商品情况"
            :rows="4"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出售价格" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原价（选填）">
              <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类" prop="category">
              <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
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
              <el-select v-model="form.conditionLevel" placeholder="请选择新旧程度" style="width: 100%">
                <el-option label="全新" value="全新" />
                <el-option label="几乎全新" value="几乎全新" />
                <el-option label="轻微使用痕迹" value="轻微使用痕迹" />
                <el-option label="明显使用痕迹" value="明显使用痕迹" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="交易地点" prop="tradeLocation">
          <el-input v-model="form.tradeLocation" placeholder="例如：宿舍楼、食堂、图书馆等" />
        </el-form-item>

        <el-form-item label="商品图片">
          <el-upload
            action="#"
            list-type="picture-card"
            :file-list="imageList"
            :auto-upload="false"
            accept=".jpg,.jpeg,.png,.webp,.gif,.bmp"
            :on-change="handleImageChange"
            :on-remove="handleImageRemove"
            :limit="9"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">最多上传9张图片，支持 JPG、JPEG、PNG、WEBP、GIF、BMP，第一张将作为封面</div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit" size="large">
            {{ isEdit ? '保存并重新提交审核' : '提交审核' }}
          </el-button>
          <el-button size="large" @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { publishProduct, updateProduct, getProductDetail } from '@/api/product'
import { uploadImage } from '@/api/file'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const loading = ref(false)
const imageList = ref([])

const ACCEPTED_IMAGE_TYPES = new Set([
  'image/jpeg',
  'image/jpg',
  'image/png',
  'image/webp',
  'image/gif',
  'image/bmp'
])
const ACCEPTED_IMAGE_EXTENSIONS = ['.jpg', '.jpeg', '.png', '.webp', '.gif', '.bmp']
const MAX_IMAGE_SIZE_MB = 10

const productId = computed(() => route.query.id ? Number(route.query.id) : null)
const isEdit = computed(() => !!productId.value)

const form = reactive({
  title: '',
  description: '',
  price: null,
  originalPrice: null,
  category: '',
  conditionLevel: '',
  tradeLocation: ''
})

const rules = {
  title: [
    { required: true, message: '请输入商品标题', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  conditionLevel: [
    { required: true, message: '请选择新旧程度', trigger: 'change' }
  ],
  tradeLocation: [
    { required: true, message: '请输入交易地点', trigger: 'blur' }
  ]
}

const toUploadFileList = (images) => {
  if (!images) return []

  try {
    const urls = JSON.parse(images)
    if (!Array.isArray(urls)) return []

    return urls.filter(Boolean).map((url, index) => ({
      name: `image-${index + 1}`,
      url
    }))
  } catch {
    return []
  }
}

const getFileExtension = (name = '') => {
  const index = name.lastIndexOf('.')
  return index >= 0 ? name.slice(index).toLowerCase() : ''
}

const isAcceptedImageFile = (file) => {
  const extension = getFileExtension(file?.name)
  return ACCEPTED_IMAGE_TYPES.has(file?.type) || ACCEPTED_IMAGE_EXTENSIONS.includes(extension)
}

const loadProductDetail = async () => {
  if (!isEdit.value) return

  loading.value = true
  try {
    const res = await getProductDetail(productId.value)
    if (res.code === 200) {
      const product = res.data
      form.title = product.title || ''
      form.description = product.description || ''
      form.price = product.price
      form.originalPrice = product.originalPrice
      form.category = product.category || ''
      form.conditionLevel = product.conditionLevel || ''
      form.tradeLocation = product.tradeLocation || ''
      imageList.value = toUploadFileList(product.images)
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加载商品信息失败')
  } finally {
    loading.value = false
  }
}

const handleImageChange = async (file, fileList) => {
  const rawFile = file?.raw
  if (!rawFile) {
    imageList.value = fileList
    return
  }

  if (!isAcceptedImageFile(rawFile)) {
    ElMessage.error('仅支持 JPG、JPEG、PNG、WEBP、GIF、BMP 格式图片')
    imageList.value = fileList.filter(item => item.uid !== file.uid)
    return
  }

  if (rawFile.size > MAX_IMAGE_SIZE_MB * 1024 * 1024) {
    ElMessage.error(`单张图片大小不能超过 ${MAX_IMAGE_SIZE_MB}MB`)
    imageList.value = fileList.filter(item => item.uid !== file.uid)
    return
  }

  if (!file.url || String(file.url).startsWith('blob:') || String(file.url).startsWith('data:')) {
    try {
      const res = await uploadImage(rawFile, 'product')
      if (res.code !== 200 || !res.data?.url) {
        throw new Error(res.message || '图片上传失败')
      }
      file.url = res.data.url
    } catch (error) {
      ElMessage.error(error.message || error.response?.data?.message || '图片上传失败')
      imageList.value = fileList.filter(item => item.uid !== file.uid)
      return
    }
  }

  imageList.value = [...fileList]
}

const handleImageRemove = (file, fileList) => {
  void file
  imageList.value = fileList
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      const submitData = {
        ...form,
        images: JSON.stringify(imageList.value.map(item => item.url).filter(Boolean))
      }

      const res = isEdit.value
        ? await updateProduct(productId.value, submitData)
        : await publishProduct(submitData)

      if (res.code === 200) {
        ElMessage.success(isEdit.value ? '修改成功，已重新提交审核' : '提交成功，请等待审核')
        router.push('/my-products')
      }
    } catch (error) {
      ElMessage.error(error.response?.data?.message || (isEdit.value ? '修改失败' : '提交失败'))
    } finally {
      loading.value = false
    }
  })
}

onMounted(() => {
  loadProductDetail()
})
</script>

<style scoped>
.audit-alert {
  margin-bottom: 20px;
}

.publish-form {
  padding: 26px;
}

.upload-tip {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 8px;
}

@media (max-width: 768px) {
  .publish-form {
    padding: 18px;
  }
}
</style>
