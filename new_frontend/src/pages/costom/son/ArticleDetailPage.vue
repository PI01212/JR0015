<template>
  <div class="article-detail-page">
    <div class="detail-container">
      <!-- 返回按钮 -->
      <div class="back-button">
        <el-button type="primary" text @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          返回文章列表
        </el-button>
      </div>
      
      <!-- 文章内容 -->
      <div class="article-detail" v-if="article">
        <h1 class="article-title">{{ article.title }}</h1>
        
        <div class="article-meta">
          <div class="meta-left">
            <span class="author">
              <el-icon><User /></el-icon>
              作者：{{ article.authorName }}
            </span>
            <span class="publish-time">
              <el-icon><Clock /></el-icon>
              发布时间：{{ formatDate(article.createTime) }}
            </span>
          </div>
        </div>
        
        <!-- 文章摘要 -->
        <div class="article-summary" v-if="article.summary">
          <el-alert
            :title="article.summary"
            type="info"
            :closable="false"
            show-icon
          />
        </div>
        
        <!-- 封面图片 -->
        <div class="cover-image" v-if="article.coverImage">
          <img 
            :src="article.coverImage" 
            :alt="article.title" 
          />
        </div>
        
        <!-- 文章正文 -->
        <div class="article-content">
          <div class="content-text">
            <p>{{ article.description }}</p>
          </div>
        </div>
        
        <!-- 操作按钮 -->
        <div class="article-actions">
          <el-button type="primary" @click="shareArticle">
            <el-icon><Share /></el-icon>
            分享文章
          </el-button>
          <el-button @click="goBack">
            <el-icon><ArrowLeft /></el-icon>
            返回列表
          </el-button>
        </div>
      </div>

      <!-- 评论区域 -->
      <div class="comments-section" v-if="article">
        <div class="comments-header">
          <h2 class="comments-title">
            <el-icon><ChatDotRound /></el-icon>
            评论 ({{ comments.length }})
          </h2>
        </div>

        <!-- 发布评论表单 -->
        <div class="comment-form">
          <div class="form-header">
            <h3>发表评论</h3>
            <div v-if="!isLoggedIn" class="login-tip">
              <el-alert
                title="请先登录后发表评论"
                type="warning"
                :closable="false"
                show-icon
                :center="true"
              />
            </div>
          </div>
          
          <el-form 
            :model="commentForm" 
            :rules="commentRules" 
            ref="commentFormRef"
            class="comment-form-content"
          >
            <el-form-item prop="description">
              <el-input
                v-model="commentForm.description"
                type="textarea"
                :rows="4"
                placeholder="请输入评论内容..."
                :maxlength="500"
                show-word-limit
                :disabled="!isLoggedIn || submitting"
              />
            </el-form-item>
            
            <el-form-item>
              <el-button 
                type="primary" 
                @click="submitComment"
                :loading="submitting"
                :disabled="!isLoggedIn"
              >
                <el-icon><Promotion /></el-icon>
                发布评论
              </el-button>
              <el-button @click="resetCommentForm" :disabled="submitting">
                重置
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 评论加载状态 -->
        <div v-if="commentsLoading" class="comments-loading">
          <div v-for="n in 3" :key="n" class="comment-skeleton">
            <el-skeleton :animated="true">
              <template #template>
                <div style="display: flex; align-items: center; gap: 12px;">
                  <el-skeleton-item variant="circle" style="width: 40px; height: 40px" />
                  <div style="flex: 1">
                    <el-skeleton-item variant="h3" style="width: 30%" />
                    <el-skeleton-item variant="text" style="width: 50%" />
                    <el-skeleton-item variant="text" />
                  </div>
                </div>
              </template>
            </el-skeleton>
          </div>
        </div>

        <!-- 评论列表 -->
        <div v-else class="comments-list">
          <div 
            v-for="comment in comments" 
            :key="comment.id"
            class="comment-item"
          >
            <div class="comment-avatar">
              <el-avatar 
                :size="40" 
                :src="comment.avatar" 
                :alt="comment.userName"
              >
                <span v-if="!comment.avatar">{{ comment.userName?.charAt(0) }}</span>
              </el-avatar>
            </div>
            <div class="comment-content">
              <div class="comment-header">
                <span class="comment-author">{{ comment.userName }}</span>
                <span class="comment-time">{{ formatDate(comment.createTime) }}</span>
              </div>
              <div class="comment-text">
                {{ comment.description }}
              </div>
            </div>
          </div>

          <!-- 空评论状态 -->
          <div v-if="comments.length === 0" class="no-comments">
            <el-empty description="暂无评论，快来抢沙发吧~" />
          </div>
        </div>
      </div>
    </div>
    
    <!-- 文章加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :animated="true">
        <template #template>
          <el-skeleton-item variant="h1" style="width: 60%" />
          <el-skeleton-item variant="text" style="width: 40%" />
          <el-skeleton-item variant="h3" style="width: 30%" />
          <el-skeleton-item variant="text" />
          <el-skeleton-item variant="text" />
          <el-skeleton-item variant="text" style="width: 80%" />
        </template>
      </el-skeleton>
    </div>
  </div>
</template>

<script>
import { defineComponent, ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, User, Clock, Share, ChatDotRound, Promotion } from '@element-plus/icons-vue'
import { getArticleDetail } from '@/api/article'
import { getCommentFromArticle, addComment } from '@/api/comment'
import { useAuthStore } from '@/utils/auth'

export default defineComponent({
  name: 'ArticleDetailPage',
  components: {
    ArrowLeft,
    User,
    Clock,
    Share,
    ChatDotRound,
    Promotion
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const authStore = useAuthStore()
    
    // 响应式数据
    const article = ref(null)
    const comments = ref([])
    const loading = ref(false)
    const commentsLoading = ref(false)
    const submitting = ref(false)
    const commentFormRef = ref(null)
    
    // 评论表单数据
    const commentForm = ref({
      description: ''
    })
    
    // 表单验证规则
    const commentRules = {
      description: [
        { required: true, message: '请输入评论内容', trigger: 'blur' },
        { min: 1, max: 500, message: '评论内容长度在 1 到 500 个字符', trigger: 'blur' }
      ]
    }
    
    // 计算属性：检查用户是否登录
    const isLoggedIn = computed(() => {
      return !!authStore.userToken && !!authStore.userInfo
    })
    
    // 获取文章详情
    const fetchArticleDetail = async () => {
      try {
        loading.value = true
        const articleId = route.query.id
        
        if (!articleId) {
          ElMessage.error('文章ID不存在')
          return
        }
        
        const response = await getArticleDetail(articleId)
        
        if (response?.data) {
          article.value = response.data
          // 获取文章详情后，获取评论
          await fetchComments(articleId)
        } else {
          ElMessage.error('文章不存在或已被删除')
        }
      } catch (error) {
        console.error('获取文章详情失败:', error)
        ElMessage.error('文章加载失败')
      } finally {
        loading.value = false
      }
    }
    
    // 获取评论列表
    const fetchComments = async (articleId) => {
      try {
        commentsLoading.value = true
        const response = await getCommentFromArticle(articleId)
        
        console.log('评论响应:', response) // 调试日志
        
        if (response?.code === 200 && response?.data) {
          // 根据实际API响应结构调整
          if (Array.isArray(response.data)) {
            comments.value = response.data
          } else if (response.data.list && Array.isArray(response.data.list)) {
            comments.value = response.data.list
          } else if (response.data.records && Array.isArray(response.data.records)) {
            comments.value = response.data.records
          } else {
            comments.value = [response.data]
          }
        } else {
          comments.value = []
        }
      } catch (error) {
        console.error('获取评论失败:', error)
        ElMessage.error('评论加载失败')
        comments.value = []
      } finally {
        commentsLoading.value = false
      }
    }
    
    // 提交评论
    const submitComment = async () => {
      // 验证表单
      if (!commentFormRef.value) return
      
      try {
        const valid = await commentFormRef.value.validate()
        if (!valid) return
        
        // 检查登录状态
        if (!isLoggedIn.value) {
          ElMessage.warning('请先登录后再发表评论')
          return
        }
        
        submitting.value = true
        
        const commentData = {
          costomId: authStore.userInfo.id, // 从 authStore 获取用户ID
          articleId: route.query.id, // 从路由参数获取文章ID
          description: commentForm.value.description
        }
        
        console.log('提交评论数据:', commentData)
        
        const response = await addComment(commentData)
        
        if (response?.code === 200) {
          ElMessage.success('评论发布成功')
          // 重置表单
          resetCommentForm()
          // 重新加载评论列表
          await fetchComments(route.query.id)
        } else {
          ElMessage.error(response?.msg || '评论发布失败')
        }
      } catch (error) {
        console.error('发布评论失败:', error)
        if (error.response?.status === 401) {
          ElMessage.error('登录已过期，请重新登录')
          // 可以在这里触发登出
          authStore.logout()
        } else {
          ElMessage.error('评论发布失败: ' + (error.message || '未知错误'))
        }
      } finally {
        submitting.value = false
      }
    }
    
    // 重置评论表单
    const resetCommentForm = () => {
      commentForm.value.description = ''
      if (commentFormRef.value) {
        commentFormRef.value.clearValidate()
      }
    }
    
    // 返回上一页
    const goBack = () => {
      router.back()
    }
    
    // 格式化日期
    const formatDate = (dateInput) => {
      if (!dateInput) return '未知时间'
      
      try {
        let date
        
        // 处理不同类型的日期输入
        if (dateInput instanceof Date) {
          date = dateInput
        } else if (typeof dateInput === 'string') {
          date = new Date(dateInput)
        } else if (typeof dateInput === 'number') {
          date = new Date(dateInput)
        } else {
          date = new Date(dateInput)
        }
        
        // 检查日期是否有效
        if (isNaN(date.getTime())) {
          console.warn('无效的日期:', dateInput)
          return '无效日期'
        }
        
        return date.toLocaleDateString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit'
        })
      } catch (error) {
        console.error('日期格式化错误:', error, '输入:', dateInput)
        return '日期错误'
      }
    }
    
    // 分享文章
    const shareArticle = async () => {
      try {
        const url = window.location.href
        await navigator.clipboard.writeText(url)
        ElMessage.success('文章链接已复制到剪贴板')
      } catch (err) {
        ElMessage.warning('请手动复制文章链接')
      }
    }
    
    onMounted(() => {
      fetchArticleDetail()
    })
    
    return {
      article,
      comments,
      loading,
      commentsLoading,
      submitting,
      commentForm,
      commentFormRef,
      commentRules,
      isLoggedIn,
      goBack,
      formatDate,
      shareArticle,
      submitComment,
      resetCommentForm
    }
  }
})
</script>

<style scoped>
.article-detail-page {
  padding: 0 5%;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.detail-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 40px 0;
}

.back-button {
  margin-bottom: 20px;
}

.article-detail {
  background: white;
  border-radius: 12px;
  padding: 40px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.article-title {
  font-size: 2.5rem;
  font-weight: 700;
  color: #303133;
  margin-bottom: 20px;
  line-height: 1.3;
  text-align: center;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e4e7ed;
}

.meta-left {
  display: flex;
  gap: 30px;
}

.author, .publish-time {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #909399;
}

.article-summary {
  margin-bottom: 30px;
}

.cover-image {
  display: flex;
  justify-content: center;
  margin: 40px 0;
}

.cover-image img {
  max-width: 100%;
  max-height: 500px;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.article-content {
  margin: 40px 0;
  line-height: 1.8;
  color: #303133;
}

.content-text p {
  margin-bottom: 1.5em;
  text-align: justify;
  font-size: 16px;
  line-height: 1.8;
}

.article-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 40px;
  padding-top: 30px;
  border-top: 1px solid #e4e7ed;
}

/* 评论区域样式 */
.comments-section {
  background: white;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.comments-header {
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 2px solid #409eff;
}

.comments-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #303133;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 评论表单样式 */
.comment-form {
  margin-bottom: 40px;
  padding: 24px;
  background: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
}

.form-header {
  margin-bottom: 20px;
}

.form-header h3 {
  font-size: 1.2rem;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.login-tip {
  margin-bottom: 16px;
}

.comment-form-content {
  margin-top: 16px;
}

/* 评论加载状态 */
.comments-loading {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-skeleton {
  padding: 16px;
  border-radius: 8px;
  background: #f8f9fa;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  display: flex;
  gap: 16px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.comment-item:hover {
  background: #e6f7ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.comment-avatar {
  flex-shrink: 0;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.comment-author {
  font-weight: 600;
  color: #303133;
  font-size: 14px;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.comment-text {
  color: #606266;
  line-height: 1.6;
  font-size: 14px;
}

.no-comments {
  padding: 40px 0;
}

.loading-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 40px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .article-detail-page {
    padding: 0;
  }
  
  .detail-container {
    padding: 20px 0;
  }
  
  .article-detail {
    padding: 20px;
    border-radius: 0;
  }
  
  .comments-section {
    padding: 20px;
    border-radius: 0;
  }
  
  .comment-form {
    padding: 16px;
  }
  
  .article-title {
    font-size: 2rem;
  }
  
  .article-meta {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
  
  .meta-left {
    flex-direction: column;
    gap: 10px;
  }
  
  .article-actions {
    flex-direction: column;
    gap: 10px;
  }
  
  .comment-item {
    padding: 16px;
  }
  
  .comment-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }
  
  .comment-time {
    margin-left: 0;
  }
}
</style>