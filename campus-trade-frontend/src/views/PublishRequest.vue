<template>
  <div class="page-shell">
    <div class="container page-container--narrow">
      <div class="page-header">
        <h1 class="page-title">发布求购</h1>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="publish-form section-card">
        <el-form-item label="求购标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入求购标题" maxlength="50" show-word-limit />
        </el-form-item>

        <el-form-item label="需求描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            placeholder="请详细描述你的需求"
            :rows="4"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="预算最低价">
              <el-input-number v-model="form.budgetMin" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预算最高价">
              <el-input-number v-model="form.budgetMax" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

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

        <el-form-item label="期望交易地点">
          <el-input v-model="form.tradeLocation" placeholder="例如：宿舍楼、食堂、图书馆等" />
        </el-form-item>

        <el-form-item label="参考图片">
          <el-upload
            action="#"
            list-type="picture-card"
            :file-list="imageList"
            :auto-upload="false"
            accept=".jpg,.jpeg,.png,.webp,.gif,.bmp"
            :on-change="handleImageChange"
            :on-remove="handleImageRemove"
            :limit="6"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">最多上传6张图片，支持 JPG、JPEG、PNG、WEBP、GIF、BMP</div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit" size="large">
            发布求购
          </el-button>
          <el-button size="large" @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { publishRequest } from '@/api/request'
import { uploadImage } from '@/api/file'
import { ElMessage } from 'element-plus'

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

const form = reactive({
  title: '',
  description: '',
  budgetMin: null,
  budgetMax: null,
  category: '',
  tradeLocation: '',
  images: ''
})

const rules = {
  title: [
    { required: true, message: '请输入求购标题', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ]
}

const getFileExtension = (name = '') => {
  const index = name.lastIndexOf('.')
  return index >= 0 ? name.slice(index).toLowerCase() : ''
}

const isAcceptedImageFile = (file) => {
  const extension = getFileExtension(file?.name)
  return ACCEPTED_IMAGE_TYPES.has(file?.type) || ACCEPTED_IMAGE_EXTENSIONS.includes(extension)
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
      const res = await uploadImage(rawFile, 'request')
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
      const res = await publishRequest({
        ...form,
        images: JSON.stringify(imageList.value.map(item => item.url).filter(Boolean))
      })

      if (res.code === 200) {
        ElMessage.success('发布成功')
        router.push('/requests')
      }
    } catch (error) {
      ElMessage.error(error.response?.data?.message || error.message || '发布失败')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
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
