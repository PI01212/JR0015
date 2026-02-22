<template>
  <div class="add-product-page">
    <div class="page-header">
      <h2>发布我的汽车</h2>
      <p>请填写汽车信息，带 * 号为必填项</p>
    </div>

    <el-card class="form-card">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px" class="product-form">
        <!-- 当前用户信息 -->
        <el-form-item label="发布用户" class="user-info-field">
          <div class="user-display">
            <div v-if="isLoggedIn" class="logged-in-user">
              <el-avatar :size="32" :src="userInfo?.avatar" class="user-avatar">
                {{ getUserInitial(userInfo) }}
              </el-avatar>
              <div class="user-details">
                <div class="user-name">{{ userInfo?.nickname || userInfo?.username || '用户' }}</div>
                <!-- <div class="user-id">ID: {{ formData.costomId || '加载中...' }}</div> -->
              </div>
            </div>
            <div v-else class="not-logged-in">
              <el-button type="primary" link @click="goToLogin">
                <el-icon><User /></el-icon>
                请先登录
              </el-button>
            </div>
          </div>
        </el-form-item>

        <!-- 品牌 -->
        <el-form-item label="品牌" prop="brand" required>
          <el-input v-model="formData.brand" placeholder="请输入商品品牌，如：Apple、Samsung" clearable
            style="width: 300px" maxlength="50" show-word-limit />
        </el-form-item>

        <!-- 型号 -->
        <el-form-item label="型号" prop="model" required>
          <el-input v-model="formData.model" placeholder="请输入具体型号" clearable style="width: 300px"
            maxlength="50" show-word-limit />
        </el-form-item>

        <!-- 价格 -->
        <el-form-item label="价格" prop="price" required>
          <el-input v-model="formData.price" placeholder="请输入价格" style="width: 200px" type="number" min="0"
            step="0.01" clearable>
            <template #prefix>¥</template>
            <template #append>元</template>
          </el-input>
          <span class="price-hint" v-if="formData.price">
            约 {{ (formData.price / 10000).toFixed(2) }} 万元
          </span>
        </el-form-item>

        <!-- 年份 -->
        <el-form-item label="年份" prop="year" required>
          <el-select v-model="formData.year" placeholder="请选择年份" style="width: 200px" clearable>
            <el-option v-for="year in yearOptions" :key="year" :label="year + '年'" :value="year" />
          </el-select>
        </el-form-item>

        <!-- 颜色 -->
        <el-form-item label="颜色" prop="color" required>
          <el-input v-model="formData.color" placeholder="请输入颜色，如：白色、黑色、红色、蓝色等" clearable style="width: 300px"
            maxlength="50" show-word-limit />
        </el-form-item>

        <!-- 库存 -->
        <el-form-item label="库存数量" prop="stockQuantity" required>
          <el-input-number v-model="formData.stockQuantity" :min="1" :max="1000" :step="1"
            controls-position="right" style="width: 120px" />
          <span class="stock-hint">件</span>
        </el-form-item>

        <!-- 图片上传 -->
        <el-form-item label="封面图片" prop="imageUrl" required>
          <div class="image-upload-container">
            <el-upload 
              class="avatar-uploader" 
              action="#" 
              :show-file-list="false"
              :before-upload="beforeUpload" 
              :http-request="handleImageUpload"
              :disabled="uploadLoading || !isLoggedIn"
              accept=".jpg,.jpeg,.png,.gif,.webp"
            >
              <!-- 未登录状态 -->
              <div v-if="!isLoggedIn" class="not-logged-in-upload">
                <el-icon><Lock /></el-icon>
                <div class="not-logged-text">请先登录后上传图片</div>
              </div>
              
              <!-- 上传中状态 -->
              <div v-else-if="uploadLoading" class="upload-loading-state">
                <div class="loading-spinner">
                  <el-icon class="spinner-icon"><Loading /></el-icon>
                </div>
                <div class="loading-text">上传中 {{ uploadProgress }}%</div>
                <div v-if="uploadFileInfo" class="file-info">
                  {{ uploadFileInfo.name }} ({{ formatFileSize(uploadFileInfo.size) }})
                </div>
              </div>
              
              <!-- 图片预览状态 -->
              <div v-else-if="formData.imageUrl" class="image-preview-wrapper">
                <div class="preview-container">
                  <el-image 
                    :src="formData.imageUrl" 
                    fit="cover" 
                    class="preview-image"
                    :preview-src-list="[formData.imageUrl]"
                    :hide-on-click-modal="true"
                  >
                    <template #error>
                      <div class="image-error-state">
                        <el-icon><Picture /></el-icon>
                        <div>图片加载失败</div>
                      </div>
                    </template>
                    <template #placeholder>
                      <div class="image-loading-state">
                        <el-icon class="loading-icon"><Loading /></el-icon>
                        <div>加载中...</div>
                      </div>
                    </template>
                  </el-image>
                  
                  <!-- 预览遮罩层 -->
                  <div class="preview-overlay" @click.stop>
                    <div class="overlay-content">
                      <el-button 
                        type="primary" 
                        size="small" 
                        @click.stop="handlePreviewImage"
                        class="preview-btn"
                      >
                        <el-icon><ZoomIn /></el-icon>
                        预览
                      </el-button>
                      <el-button 
                        type="info" 
                        size="small" 
                        @click.stop="triggerFileInput"
                        class="replace-btn"
                      >
                        <el-icon><Refresh /></el-icon>
                        更换
                      </el-button>
                      <el-button 
                        type="danger" 
                        size="small" 
                        @click.stop="removeImage"
                        class="delete-btn"
                      >
                        <el-icon><Delete /></el-icon>
                        删除
                      </el-button>
                    </div>
                  </div>
                </div>
              </div>
              
              <!-- 初始上传状态 -->
              <div v-else class="upload-placeholder">
                <div class="upload-icon-container">
                  <el-icon class="upload-icon"><Plus /></el-icon>
                </div>
                <div class="upload-text">点击上传封面图片</div>
                <div class="upload-subtext">或将图片拖拽到此处</div>
              </div>
            </el-upload>

            <div class="upload-tips">
              <div class="tip-item">
                <el-icon><InfoFilled /></el-icon>
                <span>建议尺寸：500×500像素，比例1:1</span>
              </div>
              <div class="tip-item">
                <el-icon><Check /></el-icon>
                <span>支持 JPG、PNG、GIF、WebP 格式</span>
              </div>
              <div class="tip-item">
                <el-icon><Warning /></el-icon>
                <span>大小不超过 2MB</span>
              </div>
            </div>
          </div>
        </el-form-item>
        
        <!-- 提交按钮 -->
        <el-form-item>
          <el-button 
            type="primary" 
            @click="handleSubmit" 
            :loading="submitting" 
            :disabled="!isLoggedIn"
            class="submit-btn"
          >
            {{ submitting ? '提交中...' : (isLoggedIn ? '发布我的汽车' : '请先登录') }}
          </el-button>
          <el-button @click="resetForm" :disabled="!isLoggedIn">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script lang="ts" setup>
import { ref, reactive, onMounted, nextTick, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules, type UploadProps } from 'element-plus'
import { 
  Plus, 
  Loading, 
  Picture, 
  ZoomIn, 
  Refresh, 
  Delete, 
  InfoFilled, 
  Check, 
  Warning,
  Lock,
  User
} from '@element-plus/icons-vue'
import { addProduct } from '@/api/carproduct'
import { uploadImage } from '@/api/upload1'
import { useAuthStore } from '@/utils/auth'  // 修改导入路径

// 定义表单数据类型
interface FormData {
  costomId: number | null
  brand: string
  model: string
  price: number | null
  year: number | null
  color: string
  stockQuantity: number
  imageUrl: string
  status: number
}

interface UploadFileInfo {
  name: string
  size: number
  type: string
}

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref<FormInstance>()
const submitting = ref(false)
const uploadLoading = ref(false)
const uploadProgress = ref(0)
const uploadFileInfo = ref<UploadFileInfo | null>(null)

// 计算属性
const isLoggedIn = computed(() => !!authStore.userToken)
const userInfo = computed(() => authStore.userInfo)

// 年份选项
const currentYear = new Date().getFullYear()
const yearOptions = Array.from({ length: 10 }, (_, i) => currentYear - i)

// 表单数据
const formData = reactive<FormData>({
  costomId: null,
  brand: '',
  model: '',
  price: null,
  year: null,
  color: '',
  stockQuantity: 1,
  imageUrl: '',
  status: 1
})

// 表单验证规则
const formRules: FormRules = {
  brand: [
    { required: true, message: '请输入品牌', trigger: 'blur' },
    { min: 1, max: 50, message: '品牌长度在1-50个字符', trigger: 'blur' }
  ],
  model: [
    { required: true, message: '请输入型号', trigger: 'blur' },
    { min: 1, max: 50, message: '型号长度在1-50个字符', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' },
    {
      validator: (_, value, callback) => {
        if (value === null || value === undefined) {
          callback(new Error('请输入价格'))
        } else if (value < 0) {
          callback(new Error('价格不能为负数'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  year: [
    { required: true, message: '请选择年份', trigger: 'change' }
  ],
  color: [
    { required: true, message: '请输入颜色', trigger: 'blur' }
  ],
  stockQuantity: [
    { required: true, message: '请输入库存数量', trigger: 'blur' },
    {
      validator: (_, value, callback) => {
        if (value < 1) {
          callback(new Error('库存数量至少为1'))
        } else if (value > 1000) {
          callback(new Error('库存数量不能超过1000'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  imageUrl: [
    { required: true, message: '请上传商品图片', trigger: 'blur' }
  ]
}

// 获取用户首字母
const getUserInitial = (user: any) => {
  if (!user) return '?'
  if (user.nickname) return user.nickname.charAt(0).toUpperCase()
  if (user.username) return user.username.charAt(0).toUpperCase()
  return 'U'
}

// 初始化，获取当前用户ID
onMounted(() => {
  updateUserId()
})

// 更新用户ID
const updateUserId = () => {
  if (isLoggedIn.value && userInfo.value) {
    // 根据你的用户信息结构调整
    formData.costomId = userInfo.value.id || userInfo.value.userId || null
  }
}

// 跳转到登录页
const goToLogin = () => {
  router.push('/login')
}

// 图片上传前校验
const beforeUpload: UploadProps['beforeUpload'] = (rawFile) => {
  // 检查登录状态
  if (!isLoggedIn.value) {
    ElMessage.error('请先登录后再上传图片')
    return false
  }
  
  // 重置上传状态
  uploadProgress.value = 0
  uploadFileInfo.value = {
    name: rawFile.name,
    size: rawFile.size,
    type: rawFile.type
  }
  
  // 验证文件类型
  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
  const maxSize = 2 * 1024 * 1024 // 2MB
  
  if (!allowedTypes.includes(rawFile.type)) {
    ElMessage.error('只能上传 JPG、PNG、GIF、WebP 格式的图片!')
    return false
  }
  
  if (rawFile.size > maxSize) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  
  return true
}

// 格式化文件大小
const formatFileSize = (bytes: number) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

// 图片上传处理
const handleImageUpload = async (options: any) => {
  const { file, onSuccess, onError } = options
  
  try {
    uploadLoading.value = true
    
    // 模拟上传进度（实际项目中应根据实际接口调整）
    const progressInterval = setInterval(() => {
      if (uploadProgress.value < 90) {
        uploadProgress.value += 10
      }
    }, 200)
    
    // 准备上传数据
    const formDataObj = new FormData()
    formDataObj.append('file', file)
    
    // 调用上传接口
    const response = await uploadImage(formDataObj)
    
    // 清除进度定时器
    clearInterval(progressInterval)
    uploadProgress.value = 100
    
    // 短暂延迟，让用户看到100%进度
    await new Promise(resolve => setTimeout(resolve, 300))
    
    if (response.code === 200) {
      // 根据接口返回的数据结构获取图片URL
      const imageUrl = response.data?.url || response.data
      if (imageUrl) {
        formData.imageUrl = imageUrl
        // 成功回调
        onSuccess({ url: imageUrl })
        ElMessage.success('图片上传成功')
      } else {
        throw new Error('上传成功但获取图片地址失败')
      }
    } else {
      throw new Error(response.msg || '上传失败')
    }
  } catch (error: any) {
    console.error('上传失败:', error)
    ElMessage.error(error.message || '上传失败，请重试')
    onError(error)
  } finally {
    uploadLoading.value = false
    uploadProgress.value = 0
    uploadFileInfo.value = null
    
    // 重置表单验证状态
    nextTick(() => {
      formRef.value?.validateField('imageUrl')
    })
  }
}

// 触发文件选择
const triggerFileInput = () => {
  const uploadInput = document.querySelector('.avatar-uploader input[type="file"]') as HTMLInputElement
  if (uploadInput) {
    uploadInput.click()
  }
}

// 预览图片
const handlePreviewImage = () => {
  if (formData.imageUrl) {
    const img = document.querySelector('.preview-image') as HTMLElement
    img?.click()
  }
}

// 删除图片
const removeImage = () => {
  ElMessageBox.confirm('确定要删除图片吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    confirmButtonClass: 'el-button--danger'
  }).then(() => {
    formData.imageUrl = ''
    ElMessage.success('图片已删除')
    
    // 重置表单验证状态
    nextTick(() => {
      formRef.value?.validateField('imageUrl')
    })
  }).catch(() => {
    // 用户取消
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    // 检查登录状态
    if (!isLoggedIn.value) {
      ElMessage.warning('请先登录后再提交表单')
      goToLogin()
      return
    }

    // 验证表单
    await formRef.value.validate()

    // 确保用户ID已正确设置
    if (!formData.costomId) {
      // 重新获取用户ID
      updateUserId()
      if (!formData.costomId) {
        ElMessage.error('无法获取用户信息，请重新登录')
        goToLogin()
        return
      }
    }

    // 检查图片是否已上传
    if (!formData.imageUrl) {
      ElMessage.warning('请上传商品图片')
      return
    }

    submitting.value = true

    // 准备提交数据 - 确保所有字段都有正确的值
    const productData = {
      costomId: formData.costomId,  // 当前登录用户的ID
      brand: formData.brand,
      model: formData.model,
      price: formData.price || 0,
      year: formData.year || currentYear,
      color: formData.color,
      stockQuantity: formData.stockQuantity || 1,
      imageUrl: formData.imageUrl,
      status: formData.status || 1
    }

    console.log('提交的商品数据:', productData)

    // 调用API
    const response = await addProduct(productData)

    if (response.code === 200) {
      ElMessage.success({
        message: '商品添加成功',
        duration: 3000
      })

      // 重置表单
      resetForm()
      
      // 可以选择跳转到商品列表页面
      // setTimeout(() => {
      //   router.push('/products')
      // }, 1000)
    } else {
      ElMessage.error(response.msg || '添加失败，请重试')
    }
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error('提交失败，请检查表单')
  } finally {
    submitting.value = false
  }
}

// 重置表单
const resetForm = () => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    return
  }

  ElMessageBox.confirm('确定要重置表单吗？所有已填写的内容将丢失。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    if (formRef.value) {
      formRef.value.resetFields()
      // 重新设置用户ID和默认值
      updateUserId()
      formData.color = ''
      formData.stockQuantity = 1
      formData.status = 1
      ElMessage.success('表单已重置')
    }
  }).catch(() => {
    // 用户取消
  })
}
</script>

<style scoped>
.add-product-page {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
  text-align: center;
}

.page-header h2 {
  margin: 0 0 8px 0;
  color: #333;
  font-size: 24px;
}

.page-header p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.form-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.product-form {
  padding: 24px;
}

/* 用户信息显示 */
.user-info-field {
  margin-bottom: 24px;
}

.user-display {
  display: flex;
  align-items: center;
}

.logged-in-user {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  background: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #e9ecef;
}

.user-avatar {
  background-color: #409eff;
  color: white;
  font-weight: bold;
}

.user-details {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-weight: 500;
  color: #333;
}

.user-id {
  font-size: 12px;
  color: #666;
  margin-top: 2px;
}

.not-logged-in {
  padding: 8px 0;
}

/* 价格提示 */
.price-hint {
  margin-left: 12px;
  font-size: 14px;
  color: #666;
}

.stock-hint {
  margin-left: 8px;
  color: #666;
}

/* 图片上传区域样式 */
.image-upload-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.avatar-uploader {
  width: 200px;
  height: 200px;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
  overflow: hidden;
  position: relative;
  transition: all 0.3s ease;
  background-color: #fafafa;
}

.avatar-uploader:hover {
  border-color: #409eff;
  background-color: #f0f7ff;
}

.avatar-uploader:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.avatar-uploader:disabled:hover {
  border-color: #dcdfe6;
  background-color: #fafafa;
}

/* 未登录上传状态 */
.not-logged-in-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  padding: 20px;
  color: #909399;
  text-align: center;
}

.not-logged-in-upload .el-icon {
  font-size: 32px;
  margin-bottom: 12px;
  color: #c0c4cc;
}

.not-logged-text {
  font-size: 14px;
  color: #666;
}

/* 上传中状态 */
.upload-loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  padding: 20px;
  color: #409eff;
  text-align: center;
}

.loading-spinner {
  margin-bottom: 12px;
}

.spinner-icon {
  font-size: 32px;
  animation: spin 1.5s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-text {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 8px;
}

.file-info {
  font-size: 12px;
  color: #666;
  background: rgba(0, 0, 0, 0.05);
  padding: 4px 8px;
  border-radius: 4px;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 图片预览容器 */
.image-preview-wrapper {
  width: 100%;
  height: 100%;
}

.preview-container {
  position: relative;
  width: 100%;
  height: 100%;
  border-radius: 6px;
  overflow: hidden;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

/* 预览遮罩层 */
.preview-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.preview-container:hover .preview-overlay {
  opacity: 1;
}

.overlay-content {
  display: flex;
  gap: 8px;
  padding: 8px;
}

.preview-btn, .replace-btn, .delete-btn {
  min-width: 60px;
}

/* 图片错误状态 */
.image-error-state,
.image-loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
  text-align: center;
  background: #f5f7fa;
}

.image-error-state .el-icon,
.image-loading-state .el-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.image-error-state div,
.image-loading-state div {
  font-size: 14px;
}

/* 初始上传状态 */
.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  padding: 20px;
  color: #909399;
  text-align: center;
}

.upload-icon-container {
  margin-bottom: 12px;
}

.upload-icon {
  font-size: 40px;
  color: #c0c4cc;
}

.upload-text {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 4px;
  color: #606266;
}

.upload-subtext {
  font-size: 12px;
  color: #909399;
}

/* 上传提示 */
.upload-tips {
  display: flex;
  flex-direction: column;
  gap: 8px;
  font-size: 12px;
  color: #909399;
}

.tip-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.tip-item .el-icon {
  font-size: 12px;
}

/* 提交按钮 */
.submit-btn {
  padding: 12px 32px;
  font-weight: 500;
}

/* 禁用状态样式 */
:deep(.el-button.is-disabled) {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>