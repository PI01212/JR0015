<template>
  <div class="common-layout">
    <el-container class="layout-container">
      <el-aside width="300px" class="article-aside">
        <div class="aside-content">
          <div class="article-list">
            <div 
              v-for="article in articleList" 
              :key="article.id"
              class="article-item"
              :class="{ active: currentArticle?.id === article.id }"
              @click="selectArticle(article)"
            >
              <h3 class="article-title">{{ article.title }}</h3>
              <p class="article-summary">{{ article.summary }}</p>
              <div class="article-meta">
                <span class="author">{{ article.authorName }}</span>
                <span class="date">{{ formatDate(article.create_time) }}</span>
              </div>
            </div>
          </div>
          <div v-if="loading" class="loading-state">
            <el-skeleton :rows="5" animated />
          </div>
          <div v-if="articleList.length === 0 && !loading" class="empty-state">
            <el-empty description="暂无文章" />
          </div>
        </div>
      </el-aside>
      <el-container>
        <el-header class="article-header">
          <div v-if="headerImage" class="header-image">
            <img :src="headerImage" alt="文章顶部图" />
          </div>
          <div v-else class="header-placeholder">
            <el-skeleton style="width: 100%; height: 100%" animated />
          </div>
        </el-header>
        <el-main class="article-main">
          <div v-if="currentArticle" class="article-content">
            <h1 class="main-title">{{ currentArticle.title }}</h1>
            <div class="article-info">
              <span class="author">作者：{{ currentArticle.authorName }}</span>
              <span class="publish-date">发布时间：{{ formatDate(currentArticle.create_time) }}</span>
            </div>
            <div class="article-description">
              <p>{{ currentArticle.description.slice(0, 200) }}...</p>
            </div>
            <div v-if="currentArticle.cover_image" class="cover-image">
              <img :src="currentArticle.cover_image" :alt="currentArticle.title" />
            </div>
            <div class="read-more">
              <el-button type="primary" size="large" @click="goToArticleDetail(currentArticle.id)">
                阅读全文
              </el-button>
            </div>
          </div>
          <div v-else class="no-article">
            <el-empty description="请选择一篇文章" />
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { defineComponent, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getArticle } from '@/api/article'
import { getImageUrl } from '@/api/config'
import { ElMessage } from 'element-plus'

export default defineComponent({
  name: 'ArticleListPage',
  setup() {
    const router = useRouter()
    
    // 响应式数据
    const articleList = ref([])
    const currentArticle = ref(null)
    const headerImage = ref('')
    const loading = ref(false)
    
    // 获取文章列表
    const fetchArticles = async () => {
      try {
        loading.value = true
        const response = await getArticle()
        
        console.log('文章列表响应:', response)
        
        if (response?.code === 200 && response?.data) {
          articleList.value = response.data
          console.log('处理后的文章列表:', articleList.value)
          
          if (articleList.value.length > 0) {
            currentArticle.value = articleList.value[0]
            console.log('当前选中文章:', currentArticle.value)
          }
        } else {
          ElMessage.warning('暂无文章数据')
        }
      } catch (error) {
        console.error('获取文章列表失败:', error)
        ElMessage.error('文章列表加载失败')
      } finally {
        loading.value = false
      }
    }
    
    // 获取头部图片
    const fetchHeaderImage = async () => {
      try {
        const response = await getImageUrl()
        
        if (response?.data) {
          // 筛选符合条件的图片：status === 1, type === "文章顶部图"
          const headerImages = response.data.filter(item => 
            item.status === 1 && item.type === "文章顶部图"
          )
          
          if (headerImages.length > 0) {
            headerImage.value = headerImages[0].imageURL
          }
        }
      } catch (error) {
        console.error('获取头部图片失败:', error)
      }
    }
    
    // 选择文章
    const selectArticle = (article) => {
      currentArticle.value = article
    }
    
    // 格式化日期 - 修复版本
    const formatDate = (dateString) => {
      if (!dateString) return '未知时间'
      
      try {
        const date = new Date(dateString)
        
        // 检查日期是否有效
        if (isNaN(date.getTime())) {
          console.warn('无效的日期:', dateString)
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
        console.error('日期格式化错误:', error, '输入:', dateString)
        return '日期错误'
      }
    }
    
    // 跳转到文章详情
    const goToArticleDetail = (articleId) => {
      router.push({
        path: '/costom/detail',
        query: { id: articleId }
      })
    }
    
    onMounted(() => {
      fetchArticles()
      fetchHeaderImage()
    })
    
    return {
      articleList,
      currentArticle,
      headerImage,
      loading,
      selectArticle,
      formatDate,
      goToArticleDetail
    }
  }
})
</script>

<style scoped>
.common-layout {
  padding: 0 5%;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.layout-container {
  height: 100vh;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.1);
  border-radius: 8px;
  overflow: hidden;
}

/* Aside 样式 */
.article-aside {
  background-color: #fff;
  border-right: 1px solid #e4e7ed;
  overflow-y: auto;
}

.aside-content {
  padding: 20px;
}

.aside-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409eff;
}

.article-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.article-item {
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.article-item:hover {
  background: #e6f7ff;
  border-color: #91d5ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.article-item.active {
  background: #e6f7ff;
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.article-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
  line-height: 1.4;
}

.article-summary {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
}

.loading-state, .empty-state {
  padding: 20px 0;
}

/* Header 样式 */
.article-header {
  padding: 0 0 20px ;
  height: 250px !important;
}

.header-image {
  width: 100%;
  height: 100%;
}

.header-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.header-placeholder {
  width: 100%;
  height: 100%;
  background: #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* Main 样式 */
.article-main {
  padding: 40px;
  background-color: #fff;
}

.article-content {
  max-width: 800px;
  margin: 0 auto;
}

.main-title {
  font-size: 2.5rem;
  font-weight: 700;
  color: #303133;
  margin-bottom: 20px;
  line-height: 1.3;
}

.article-info {
  display: flex;
  gap: 30px;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e4e7ed;
}

.author, .publish-date {
  font-size: 14px;
  color: #909399;
}

.article-description {
  margin-bottom: 30px;
}

.article-description p {
  font-size: 16px;
  line-height: 1.8;
  color: #303133;
  text-align: justify;
}

.cover-image {
  display: flex;
  justify-content: center;
  margin: 40px 0;
}

.cover-image img {
  max-width: 100%;
  max-height: 400px;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.read-more {
  display: flex;
  justify-content: center;
  margin-top: 40px;
  padding-top: 30px;
  border-top: 1px solid #e4e7ed;
}

.no-article {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 400px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .common-layout {
    padding: 0;
  }
  
  .article-aside {
    width: 100% !important;
    height: auto;
    max-height: 300px;
  }
  
  .article-main {
    padding: 20px;
  }
  
  .main-title {
    font-size: 2rem;
  }
  
  .article-info {
    flex-direction: column;
    gap: 10px;
  }
}
</style>