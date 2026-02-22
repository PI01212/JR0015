<template>
    <div class="article-container">
        <el-card class="form-card">
            <template #header>
                <div class="card-header">
                    <span>添加新帖子</span>
                    <el-button type="primary" @click="handlePreview">预览</el-button>
                </div>
            </template>

            <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
                <el-form-item label="标题" prop="title">
                    <el-input v-model="formData.title" style="width: 400px" maxlength="50" placeholder="请输入标题"
                        show-word-limit type="text" />
                </el-form-item>

                <el-form-item label="作者" class="author-field">
                    <div class="author-info">
                        <el-avatar :size="32" :src="userInfo?.avatar" class="author-avatar">
                            {{ userInfo?.nickname?.charAt(0) || userInfo?.username?.charAt(0) || 'U' }}
                        </el-avatar>
                        <div class="author-details">
                            <div class="author-name">{{ userInfo?.nickname || userInfo?.username || '未登录用户' }}</div>
                        </div>
                    </div>
                    <el-button v-if="!isLoggedIn" type="primary" link @click="goToLogin">
                        请先登录
                    </el-button>
                </el-form-item>

                <el-form-item label="摘要" prop="summary">
                    <el-input v-model="formData.summary" style="width: 400px" maxlength="100" placeholder="请输入摘要"
                        show-word-limit word-limit-position="outside" type="textarea" :rows="3" />
                </el-form-item>

                <el-form-item label="封面图片" prop="coverImage">
                    <div class="image-upload-container">
                        <el-upload class="avatar-uploader" action="#" :show-file-list="false"
                            :before-upload="beforeUpload" :http-request="handleImageUpload"
                            :disabled="uploadLoading">
                            <div v-if="formData.coverImage" class="image-preview-wrapper">
                                <el-image :src="formData.coverImage" fit="cover" class="preview-image"
                                    :preview-src-list="[formData.coverImage]">
                                    <template #error>
                                        <div class="image-error">
                                            <i class="el-icon-picture-outline"></i>
                                            <div>图片加载失败</div>
                                        </div>
                                    </template>
                                </el-image>
                                <div class="image-overlay">
                                    <div class="image-actions">
                                        <el-button type="text" size="small" @click.stop="handleReplaceImage"
                                            icon="el-icon-refresh">
                                            替换
                                        </el-button>
                                        <el-button type="text" size="small" @click.stop="removeImage"
                                            icon="el-icon-delete">
                                            删除
                                        </el-button>
                                    </div>
                                </div>
                            </div>

                            <div v-else class="upload-area">
                                <div v-if="uploadLoading" class="upload-loading">
                                    <i class="el-icon-loading"></i>
                                    <div>上传中...</div>
                                </div>
                                <div v-else class="upload-placeholder">
                                    <i class="el-icon-plus"></i>
                                    <div>点击上传封面图片</div>
                                </div>
                            </div>
                        </el-upload>

                        <div class="upload-tips">
                            <div>建议尺寸：500x500像素</div>
                            <div>支持 JPG、PNG 格式，大小不超过 2MB</div>
                        </div>
                    </div>
                </el-form-item>

                <el-form-item label="内容" prop="description">
                    <el-input v-model="formData.description" style="width: 500px" maxlength="1000" placeholder="请输入帖子内容"
                        show-word-limit word-limit-position="outside" type="textarea" :rows="6" />
                </el-form-item>

                <el-form-item>
                    <el-button type="primary" :loading="submitting" @click="handleSubmit" :disabled="!isLoggedIn">
                        {{ isLoggedIn ? '提交' : '请先登录' }}
                    </el-button>
                    <el-button @click="resetForm" :disabled="!isLoggedIn">重置</el-button>
                </el-form-item>
            </el-form>
        </el-card>

        <!-- 预览对话框 -->
        <el-dialog v-model="previewVisible" title="帖子预览" width="800px" destroy-on-close>
            <div class="preview-content">
                <div class="preview-header">
                    <h2 class="preview-title">{{ formData.title || '标题' }}</h2>
                    <div class="preview-meta">
                        <div class="preview-author">
                            <el-avatar :size="32" :src="userInfo?.avatar" class="preview-avatar">
                                {{ userInfo?.nickname?.charAt(0) || userInfo?.username?.charAt(0) || 'U' }}
                            </el-avatar>
                            <div class="preview-author-info">
                                <div class="preview-author-name">{{ userInfo?.nickname || userInfo?.username || '未登录用户'
                                    }}</div>
                                <div class="preview-time">发布时间: {{ previewTime }}</div>
                            </div>
                        </div>
                    </div>
                </div>

                <div v-if="formData.coverImage" class="preview-cover">
                    <el-image :src="formData.coverImage" fit="cover" class="preview-image" />
                </div>
                <div v-else class="preview-no-cover">
                    <el-icon>
                        <Picture />
                    </el-icon>
                    <span>无封面图片</span>
                </div>

                <div v-if="formData.summary" class="preview-summary">
                    <h3>摘要</h3>
                    <p>{{ formData.summary }}</p>
                </div>

                <div class="preview-description">
                    <h3>内容</h3>
                    <div class="description-content" style="white-space: pre-wrap;">
                        {{ formData.description || '暂无内容' }}
                    </div>
                </div>
            </div>

            <template #footer>
                <el-button @click="previewVisible = false">关闭</el-button>
                <el-button type="primary" @click="handleSubmitFromPreview" :disabled="!isLoggedIn">
                    {{ isLoggedIn ? '确认提交' : '请先登录' }}
                </el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script lang="ts" setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules, type UploadProps } from 'element-plus'
import { Picture, Plus } from '@element-plus/icons-vue'
import { addArticle } from '@/api/article'
import { uploadImage } from '@/api/upload1'
import { useAuthStore } from '@/utils/auth'

interface FormData {
    title: string
    authorCustomId: number | null
    summary: string
    coverImage: string
    description: string
}

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref<FormInstance>()
const previewVisible = ref(false)
const submitting = ref(false)
const uploadLoading = ref(false) // 新增上传加载状态

const formData = reactive<FormData>({
    title: '',
    authorCustomId: null,
    summary: '',
    coverImage: '',
    description: ''
})

const formRules: FormRules = {
    title: [
        { required: true, message: '请输入标题', trigger: 'blur' },
        { min: 1, max: 50, message: '标题长度在 1 到 50 个字符', trigger: 'blur' }
    ],
    summary: [
        { max: 100, message: '摘要不能超过 100 个字符', trigger: 'blur' }
    ],
    description: [
        { required: true, message: '请输入内容', trigger: 'blur' },
        { min: 10, message: '内容至少需要 10 个字符', trigger: 'blur' }
    ]
}

// 计算属性
const isLoggedIn = computed(() => !!authStore.userToken)
const userInfo = computed(() => authStore.userInfo)
const previewTime = computed(() => {
    return new Date().toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    })
})

// 初始化作者ID
onMounted(() => {
    if (isLoggedIn.value && userInfo.value) {
        formData.authorCustomId = userInfo.value.id || userInfo.value.userId || null
    }
})

// 去登录
const goToLogin = () => {
    router.push('/login')
}

// 图片上传前校验
const beforeUpload: UploadProps['beforeUpload'] = (rawFile) => {
    const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
    const maxSize = 2 * 1024 * 1024 // 2MB

    if (!allowedTypes.includes(rawFile.type)) {
        ElMessage.error('只能上传 JPG/PNG/GIF/WebP 格式的图片!')
        return false
    }

    if (rawFile.size > maxSize) {
        ElMessage.error('图片大小不能超过 2MB!')
        return false
    }

    return true
}

// 图片上传处理
const handleImageUpload = async (options: any) => {
    const { file, onSuccess, onError } = options

    try {
        if (!isLoggedIn.value) {
            ElMessage.error('请先登录后再上传图片')
            onError(new Error('未登录'))
            return
        }

        uploadLoading.value = true

        const formDataObj = new FormData()
        formDataObj.append('file', file)

        const response = await uploadImage(formDataObj)

        if (response.code === 200) {
            const imageUrl = response.data?.url || response.data
            if (imageUrl) {
                formData.coverImage = imageUrl
                onSuccess({ url: imageUrl })
                ElMessage.success('上传成功')
            } else {
                throw new Error('上传成功但获取图片地址失败')
            }
        } else {
            throw new Error(response.msg || '上传失败')
        }
    } catch (error) {
        console.error('上传失败:', error)
        ElMessage.error('上传失败，请重试')
        onError(error)
    } finally {
        uploadLoading.value = false
    }
}

// 替换图片
const handleReplaceImage = () => {
    // 触发文件选择
    const uploadInput = document.querySelector('.avatar-uploader input[type="file"]') as HTMLInputElement
    if (uploadInput) {
        uploadInput.click()
    }
}

// 删除图片
const removeImage = () => {
    formData.coverImage = ''
    ElMessage.info('已删除封面图片')
}

// 预览
const handlePreview = () => {
    if (!isLoggedIn.value) {
        ElMessage.warning('请先登录后再预览')
        goToLogin()
        return
    }

    formRef.value?.validate((valid) => {
        if (valid) {
            previewVisible.value = true
        }
    })
}

// 从预览提交
const handleSubmitFromPreview = () => {
    previewVisible.value = false
    handleSubmit()
}

// 提交表单
const handleSubmit = async () => {
    if (!isLoggedIn.value) {
        ElMessage.warning('请先登录后再提交')
        goToLogin()
        return
    }

    if (!formRef.value) return

    try {
        await formRef.value.validate()

        submitting.value = true

        // 确保作者ID存在
        if (!formData.authorCustomId && userInfo.value) {
            formData.authorCustomId = userInfo.value.id || userInfo.value.userId || null
        }

        if (!formData.authorCustomId) {
            ElMessage.error('无法获取作者信息，请重新登录')
            return
        }

        const dto = {
            ...formData,
            authorCustomId: formData.authorCustomId
        }

        const response = await addArticle(dto)

        if (response.code === 200) {
            ElMessage.success('帖子添加成功')
            resetForm()
        } else {
            ElMessage.error(response.msg || '添加失败')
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
    if (formRef.value) {
        formRef.value.resetFields()
        formData.coverImage = ''
        // 重置后重新设置作者ID
        if (isLoggedIn.value && userInfo.value) {
            formData.authorCustomId = userInfo.value.id || userInfo.value.userId || null
        }
    }
}
</script>

<style scoped>
.article-container {
    padding: 20px;
    max-width: 1200px;
    margin: 0 auto;
}

.form-card {
    margin-bottom: 20px;
}

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.author-field {
    :deep(.el-form-item__content) {
        display: flex;
        align-items: center;
        justify-content: space-between;
    }
}

.author-info {
    display: flex;
    align-items: center;
    gap: 12px;
}

.author-avatar {
    background-color: #409eff;
    color: white;
}

.author-details {
    display: flex;
    flex-direction: column;
}

.author-name {
    font-weight: 500;
    color: var(--el-text-color-primary);
}

/* 图片上传样式优化 */
.image-upload-container {
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.avatar-uploader {
    width: 300px;
    height: 200px;
    border: 2px dashed var(--el-border-color);
    border-radius: 8px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    background-color: var(--el-fill-color-lighter);
    transition: border-color 0.3s;
}

.avatar-uploader:hover {
    border-color: var(--el-color-primary);
}

.image-preview-wrapper {
    position: relative;
    width: 100%;
    height: 100%;
}

.image-overlay {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    display: flex;
    align-items: center;
    justify-content: center;
    opacity: 0;
    transition: opacity 0.3s;
}

.image-preview-wrapper:hover .image-overlay {
    opacity: 1;
}

.image-actions {
    display: flex;
    gap: 10px;
}

.preview-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.upload-area {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 100%;
}

.upload-loading {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: var(--el-color-primary);
}

.upload-placeholder {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 100%;
    color: var(--el-text-color-secondary);
    text-align: center;
    padding: 20px;
}

.upload-placeholder i {
    font-size: 48px;
    margin-bottom: 12px;
    color: var(--el-text-color-placeholder);
}

.upload-tips {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    margin-top: 5px;
}

.image-error {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 100%;
    color: var(--el-color-danger);
}

/* 预览样式 */
.preview-content {
    padding: 20px;
}

.preview-header {
    margin-bottom: 24px;
    padding-bottom: 20px;
    border-bottom: 1px solid var(--el-border-color);
}

.preview-title {
    margin: 0 0 16px 0;
    color: var(--el-text-color-primary);
    font-size: 28px;
    line-height: 1.3;
}

.preview-author {
    display: flex;
    align-items: center;
    gap: 12px;
}

.preview-avatar {
    background-color: #409eff;
    color: white;
}

.preview-author-info {
    display: flex;
    flex-direction: column;
}

.preview-author-name {
    font-weight: 500;
    color: var(--el-text-color-primary);
}

.preview-time {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    margin-top: 2px;
}

.preview-cover {
    margin: 24px 0;
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.preview-image {
    width: 100%;
    height: 300px;
}

.preview-no-cover {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 200px;
    border: 2px dashed var(--el-border-color);
    border-radius: 8px;
    color: var(--el-text-color-secondary);
    margin: 24px 0;
    background-color: var(--el-fill-color-lighter);
}

.preview-no-cover .el-icon {
    font-size: 64px;
    margin-bottom: 12px;
}

.preview-summary {
    margin: 24px 0;
    padding: 20px;
    background-color: var(--el-fill-color-light);
    border-radius: 8px;
    border-left: 4px solid var(--el-color-primary);
}

.preview-summary h3 {
    margin-top: 0;
    margin-bottom: 12px;
    color: var(--el-text-color-primary);
    font-size: 18px;
}

.preview-summary p {
    margin: 0;
    line-height: 1.6;
    color: var(--el-text-color-regular);
}

.preview-description {
    margin-top: 32px;
}

.preview-description h3 {
    margin-top: 0;
    margin-bottom: 16px;
    color: var(--el-text-color-primary);
    font-size: 20px;
    padding-bottom: 8px;
    border-bottom: 2px solid var(--el-border-color);
}

.description-content {
    line-height: 1.8;
    font-size: 16px;
    color: var(--el-text-color-regular);
    padding: 8px 0;
}
</style>