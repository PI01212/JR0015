<template>
  <div class="car-detail-page">
    <el-container>
      <el-header class="detail-header">
        <el-button 
          type="primary" 
          :icon="ArrowLeft" 
          @click="goBack"
          class="back-button"
        >
          返回
        </el-button>
        <!-- <h1 class="page-title">{{ currentCarData.carName }}详情</h1> -->
      </el-header>
      
      <el-main class="detail-main">
        <!-- 第一部分：汽车基本信息 -->
        <div class="section basic-info-section">
          <div class="section-title">
            <el-icon class="title-icon"><InfoFilled /></el-icon>
            <span>基本信息</span>
          </div>
          <div class="basic-info-container">
            <div class="car-main-image-container">
              <img 
                :src="currentCarData.imageURL" 
                :alt="currentCarData.carName"
                class="car-main-image"
                @load="handleImageLoad"
                @error="handleImageError"
                :style="{ opacity: imageLoaded ? 1 : 0 }"
              />
              <!-- 加载指示器 -->
              <div v-if="!imageLoaded" class="image-loading">
                <el-icon class="loading-icon"><Loading /></el-icon>
              </div>
            </div>
            <div class="car-info-text">
              <h2 class="car-name">{{ currentCarData.carName }}</h2>
              <div class="car-description">
                <!-- <h3>车辆描述</h3> -->
                <p>{{ currentCarData.description || '暂无描述' }}</p>
              </div>
              <div v-if="currentCarData.href" class="car-link">
                <el-icon><Link /></el-icon>
                <a :href="currentCarData.href" target="_blank" class="link-text">查看官方网站</a>
              </div>
            </div>
          </div>
        </div>

        <!-- 第二部分：销售数据柱状图 -->
        <div class="section sales-section" v-if="salesData.length > 0">
          <div class="section-title">
            <el-icon class="title-icon"><Histogram /></el-icon>
            <span>销售数据</span>
          </div>
          <div class="sales-chart-container">
            <div ref="chartRef" class="sales-chart"></div>
            <div v-if="!chartRendered && salesData.length > 0" class="chart-loading">
              <el-icon class="loading-icon"><Loading /></el-icon>
              <span>正在加载图表...</span>
            </div>
            <div v-else-if="salesData.length === 0" class="chart-empty">
              <el-empty description="暂无销售数据" />
            </div>
          </div>
        </div>

        <!-- 第三部分：帖子讨论 -->
        <div class="section posts-section">
          <div class="section-title">
            <el-icon class="title-icon"><ChatDotRound /></el-icon>
            <span>帖子讨论</span>
            <span v-if="postsData.length > 0" class="count-badge">{{ postsData.length }}</span>
          </div>
          
          <div v-if="postsData.length > 0" class="posts-container">
            <!-- 帖子讨论网格布局 -->
            <div class="posts-horizontal-grid">
              <div 
                v-for="(post, index) in postsData" 
                :key="post.id || index"
                class="post-horizontal-item"
                @click="handlePostClick(post)"
              >
                <div class="post-horizontal-image-container">
                  <img 
                    :src="post.imageURL" 
                    :alt="post.description"
                    class="post-horizontal-image"
                    @load="handlePostImageLoad(index)"
                    @error="handlePostImageError(index)"
                    :style="{ opacity: getPostImageLoadState(index) ? 1 : 0 }"
                  />
                  <!-- 加载指示器 -->
                  <div v-if="!getPostImageLoadState(index)" class="image-loading">
                    <el-icon class="loading-icon"><Loading /></el-icon>
                  </div>
                  <!-- 悬浮效果 -->
                  <div v-if="post.href" class="post-horizontal-overlay">
                    <el-button type="primary" size="small" round>
                      查看详情
                    </el-button>
                  </div>
                </div>
                <div class="post-horizontal-content">
                  <h4 class="post-horizontal-title">{{ post.description || '帖子讨论' }}</h4>
                  <div class="post-horizontal-meta">
                    <el-icon><Calendar /></el-icon>
                    <span class="meta-text">相关讨论</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 帖子讨论空状态 -->
          <div v-else-if="!loading" class="empty-state">
            <el-empty description="暂无相关帖子讨论" />
          </div>
        </div>

        <!-- 第四部分：商品推荐 -->
        <div class="section products-section">
          <div class="section-title">
            <el-icon class="title-icon"><Goods /></el-icon>
            <span>商品推荐</span>
            <span v-if="productsData.length > 0" class="count-badge">{{ productsData.length }}</span>
          </div>
          
          <div v-if="productsData.length > 0" class="products-container">
            <!-- 商品推荐网格布局 -->
            <div class="products-horizontal-grid">
              <div 
                v-for="(product, index) in productsData" 
                :key="product.id || index"
                class="product-horizontal-item"
                @click="handleProductClick(product)"
              >
                <div class="product-horizontal-image-container">
                  <img 
                    :src="product.imageURL" 
                    :alt="product.description"
                    class="product-horizontal-image"
                    @load="handleProductImageLoad(index)"
                    @error="handleProductImageError(index)"
                    :style="{ opacity: getProductImageLoadState(index) ? 1 : 0 }"
                  />
                  <!-- 加载指示器 -->
                  <div v-if="!getProductImageLoadState(index)" class="image-loading">
                    <el-icon class="loading-icon"><Loading /></el-icon>
                  </div>
                  <!-- 商品角标 -->
                  <div v-if="product.href" class="product-horizontal-badge">
                    <el-icon><Star /></el-icon>
                    <span>推荐</span>
                  </div>
                  <!-- 悬浮效果 -->
                  <div class="product-horizontal-overlay">
                    <el-button type="primary" size="small" round>
                      立即查看
                    </el-button>
                  </div>
                </div>
                <div class="product-horizontal-content">
                  <h4 class="product-horizontal-title">{{ product.description || '推荐商品' }}</h4>
                  <div class="product-horizontal-meta">
                    <el-icon><PriceTag /></el-icon>
                    <span class="meta-text">优质商品</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 商品推荐空状态 -->
          <div v-else-if="!loading" class="empty-state">
            <el-empty description="暂无相关商品推荐" />
          </div>
        </div>

        <!-- 空状态 -->
        <div v-if="!loading && !currentCarData.id" class="empty-state">
          <el-empty description="未找到汽车信息" />
        </div>

        <!-- 加载状态 -->
        <div v-if="loading" class="loading-state">
          <el-skeleton :rows="8" animated />
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import * as echarts from 'echarts'
import { getImageUrl } from '@/api/config'
import { ElMessage } from 'element-plus'
import { 
  ArrowLeft, 
  InfoFilled, 
  Histogram, 
  ChatDotRound, 
  Goods,
  Calendar,
  Link,
  PriceTag,
  Star,
  Loading,
  View
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

// 数据状态
const currentCarData = ref({})
const allCarData = ref([])
const salesData = ref([])
const postsData = ref([])
const productsData = ref([])
const loading = ref(true)

// 图片加载状态
const imageLoaded = ref(false)
const postImageStates = ref({})
const productImageStates = ref({})

// 图表相关
const chartRef = ref(null)
const chartInstance = ref(null)
const chartRendered = ref(false)

// 获取汽车详情数据
const fetchCarDetail = async () => {
  try {
    loading.value = true
    const currentId = Number(route.params.id)
    
    if (!currentId) {
      ElMessage.error('无效的ID参数')
      return
    }

    const response = await getImageUrl()
    
    if (response?.data) {
      // 保存所有数据
      allCarData.value = response.data
      
      // 1. 查找当前ID对应的汽车数据
      const currentItem = response.data.find(item => item.id === currentId)
      
      if (!currentItem) {
        ElMessage.error('未找到对应的汽车信息')
        return
      }
      
      // 设置当前汽车数据
      currentCarData.value = {
        id: currentItem.id,
        carName: currentItem.carName || `汽车 ${currentId}`,
        imageURL: currentItem.imageURL,
        description: currentItem.description,
        href: currentItem.href,
        carId: currentItem.carId,  // 保留carId用于关联
        sales_data: currentItem.sales_data || "{}"  // 注意这里是sales_data字段
      }
      
      // 初始化主图片加载状态
      imageLoaded.value = false
      
      // 2. 处理销售数据
      processSalesData(currentItem.sales_data)
      
      // 3. 获取帖子讨论数据 (type === "帖子讨论")
      postsData.value = response.data.filter(item => {
        // 只获取状态为1的帖子讨论
        if (item.type !== "帖子讨论" || item.status !== 1) {
          return false
        }
        
        // 如果没有关联字段，使用carName匹配
        if (currentItem.carName && item.carName) {
          return item.carName === currentItem.carName
        }
        
        // 如果没有匹配条件，返回所有帖子讨论
        return true
      }).map((item, index) => ({
        id: item.id || index + 1,
        imageURL: item.imageURL,
        description: item.description,
        href: item.href,
        carName: item.carName
      }))
      
      // 初始化帖子图片加载状态
      postsData.value.forEach((_, index) => {
        postImageStates.value[index] = false
      })
      
      // 4. 获取商品推荐数据 (type === "商品推荐")
      productsData.value = response.data.filter(item => {
        // 只获取状态为1的商品推荐
        if (item.type !== "商品推荐" || item.status !== 1) {
          return false
        }
        
        // 如果没有关联字段，使用carName匹配
        if (currentItem.carName && item.carName) {
          return item.carName === currentItem.carName
        }
        
        // 如果没有匹配条件，返回所有商品推荐
        return true
      }).map((item, index) => ({
        id: item.id || index + 1,
        imageURL: item.imageURL,
        description: item.description,
        href: item.href,
        carName: item.carName
      }))
      
      // 初始化商品图片加载状态
      productsData.value.forEach((_, index) => {
        productImageStates.value[index] = false
      })
      
      console.log('✅ 汽车详情数据加载成功')
      console.log('当前汽车数据:', currentCarData.value)
      console.log('销售数据:', salesData.value)
      console.log('帖子讨论数量:', postsData.value.length)
      console.log('商品推荐数量:', productsData.value.length)
      
    } else {
      ElMessage.warning('API返回数据格式异常')
    }
  } catch (error) {
    console.error('汽车详情数据加载失败:', error)
    ElMessage.error('数据加载失败')
  } finally {
    loading.value = false
    // 等待DOM更新后渲染图表
    nextTick(() => {
      if (salesData.value.length > 0) {
        renderChart()
      }
    })
  }
}

// 处理销售数据 - 修复sales_data是字符串的问题
const processSalesData = (salesDataStr) => {
  try {
    console.log('处理销售数据，原始数据:', salesDataStr)
    
    if (!salesDataStr) {
      salesData.value = []
      return
    }
    
    let salesDataObj = {}
    
    // 尝试解析JSON字符串
    if (typeof salesDataStr === 'string') {
      try {
        salesDataObj = JSON.parse(salesDataStr)
      } catch (parseError) {
        console.error('解析sales_data字符串失败:', parseError)
        // 尝试处理可能的格式问题
        const cleanedStr = salesDataStr.replace(/\\"/g, '"').replace(/'/g, '"')
        try {
          salesDataObj = JSON.parse(cleanedStr)
        } catch (e) {
          console.error('再次解析sales_data字符串失败:', e)
          salesData.value = []
          return
        }
      }
    } else if (typeof salesDataStr === 'object') {
      salesDataObj = salesDataStr
    } else {
      salesData.value = []
      return
    }
    
    // 将JSON对象转换为数组
    const processedData = Object.entries(salesDataObj).map(([year, sales]) => ({
      year: String(year),
      sales: typeof sales === 'number' ? sales : Number(sales) || 0
    })).sort((a, b) => {
      // 按年份排序
      return parseInt(a.year) - parseInt(b.year)
    })
    
    salesData.value = processedData
    console.log('处理后的销售数据:', salesData.value)
    
  } catch (error) {
    console.error('处理销售数据失败:', error)
    salesData.value = []
  }
}

// 渲染柱状图
const renderChart = () => {
  if (!chartRef.value || salesData.value.length === 0) {
    chartRendered.value = false
    return
  }
  
  try {
    // 销毁旧的图表实例
    if (chartInstance.value) {
      chartInstance.value.dispose()
    }
    
    // 初始化图表
    chartInstance.value = echarts.init(chartRef.value)
    
    // 准备数据
    const years = salesData.value.map(item => item.year + '年')
    const sales = salesData.value.map(item => item.sales)
    
    // 计算最大值，用于设置y轴
    const maxSales = Math.max(...sales)
    const yMax = Math.ceil(maxSales * 1.2)  // 增加20%的余量
    
    const option = {
      title: {
        text: `${currentCarData.value.carName} - 年度销售数据`,
        left: 'center',
        textStyle: {
          fontSize: 16,
          fontWeight: 'bold'
        }
      },
      tooltip: {
        trigger: 'axis',
        formatter: function(params) {
          const data = params[0]
          return `${data.name}<br/>销售量: ${data.value}辆`
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '12%',
        top: '15%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: years,
        axisLabel: {
          interval: 0,
          fontSize: 12
        },
        axisLine: {
          lineStyle: {
            color: '#999'
          }
        }
      },
      yAxis: {
        type: 'value',
        name: '销售量（辆）',
        min: 0,
        max: yMax,
        axisLabel: {
          formatter: '{value}'
        },
        splitLine: {
          lineStyle: {
            type: 'dashed',
            color: '#e0e0e0'
          }
        }
      },
      series: [
        {
          name: '销售量',
          type: 'bar',
          data: sales,
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#5470c6' },
              { offset: 0.5, color: '#5470c6' },
              { offset: 1, color: '#91cc75' }
            ]),
            borderRadius: [4, 4, 0, 0]
          },
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowColor: 'rgba(0, 0, 0, 0.3)'
            }
          },
          label: {
            show: true,
            position: 'top',
            formatter: '{c}',
            fontSize: 12,
            fontWeight: 'bold'
          }
        }
      ]
    }
    
    chartInstance.value.setOption(option)
    chartRendered.value = true
    
    // 响应式调整
    window.addEventListener('resize', handleChartResize)
    
  } catch (error) {
    console.error('图表渲染失败:', error)
    chartRendered.value = false
  }
}

// 图表响应式调整
const handleChartResize = () => {
  if (chartInstance.value) {
    chartInstance.value.resize()
  }
}

// 图片加载处理
const handleImageLoad = () => {
  imageLoaded.value = true
}

const handleImageError = () => {
  imageLoaded.value = true
  // 可以设置默认图片
  currentCarData.value.imageURL = '/default-car.jpg'
}

// 帖子图片加载处理
const getPostImageLoadState = (index) => {
  return postImageStates.value[index] || false
}

const handlePostImageLoad = (index) => {
  postImageStates.value[index] = true
}

const handlePostImageError = (index) => {
  postImageStates.value[index] = true
  if (postsData.value[index]) {
    postsData.value[index].imageURL = '/default-post.jpg'
  }
}

// 商品图片加载处理
const getProductImageLoadState = (index) => {
  return productImageStates.value[index] || false
}

const handleProductImageLoad = (index) => {
  productImageStates.value[index] = true
}

const handleProductImageError = (index) => {
  productImageStates.value[index] = true
  if (productsData.value[index]) {
    productsData.value[index].imageURL = '/default-product.jpg'
  }
}

// 点击事件处理
const handlePostClick = (post) => {
  if (post.href) {
    handleLinkClick(post.href)
  } else {
    ElMessage.warning('该帖子暂无详情链接')
  }
}

const handleProductClick = (product) => {
  if (product.href) {
    handleLinkClick(product.href)
  } else {
    ElMessage.warning('该商品暂无购买链接')
  }
}

const handleLinkClick = (href) => {
  if (!href) return
  
  if (href.startsWith('http')) {
    window.open(href, '_blank')
  } else {
    router.push(href)
  }
}

// 返回上一页
const goBack = () => {
  router.go(-1)
}

onMounted(() => {
  fetchCarDetail()
})

onUnmounted(() => {
  // 清理事件监听
  window.removeEventListener('resize', handleChartResize)
  
  // 销毁图表实例
  if (chartInstance.value) {
    chartInstance.value.dispose()
    chartInstance.value = null
  }
})
</script>

<style scoped>
/* 基础样式 */
.car-detail-page {
  min-height: 100vh;
  background-color: #f5f7fa;
}

/* 头部样式 */
.detail-header {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 0 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.back-button {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  margin-right: 20px;
}

.back-button:hover {
  background: rgba(255, 255, 255, 0.3);
}

.page-title {
  margin: 0;
  font-size: 1.8rem;
  font-weight: 600;
}

/* 主内容区域 */
.detail-main {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

/* 区域通用样式 */
.section {
  background: white;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.section-title {
  display: flex;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f0f2f5;
  color: #303133;
}

.title-icon {
  margin-right: 10px;
  font-size: 1.4rem;
  color: #409eff;
}

.section-title span {
  font-size: 1.4rem;
  font-weight: 600;
}

/* 第一部分：基本信息 */
.basic-info-container {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 30px;
}

.car-main-image-container {
  position: relative;
  width: 100%;
  height: 300px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.car-main-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
  transition: opacity 0.3s ease;
}

.car-info-text {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.car-name {
  font-size: 2.2rem;
  font-weight: 700;
  color: #303133;
  margin-bottom: 20px;
}

.car-description h3 {
  font-size: 1.3rem;
  color: #606266;
  margin-bottom: 10px;
}

.car-description p {
  font-size: 1.1rem;
  line-height: 1.6;
  color: #606266;
  margin-bottom: 20px;
}

.car-link {
  display: flex;
  align-items: center;
  color: #409eff;
  cursor: pointer;
  transition: color 0.3s;
}

.car-link:hover {
  color: #66b1ff;
}

.link-text {
  margin-left: 6px;
  text-decoration: none;
}

/* 第二部分：销售数据 */
.sales-chart-container {
  position: relative;
  width: 100%;
  height: 400px;
}

.sales-chart {
  width: 100%;
  height: 100%;
}

.chart-loading {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #909399;
}

.chart-loading .loading-icon {
  font-size: 2rem;
  margin-bottom: 10px;
  animation: spin 1s linear infinite;
}

/* 第三部分：帖子讨论 - 一行多列布局 */
.posts-container {
  width: 100%;
}

.posts-horizontal-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.post-horizontal-item {
  background: #f8f9fa;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
  cursor: pointer;
  border: 1px solid #e9ecef;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.post-horizontal-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.post-horizontal-image-container {
  position: relative;
  width: 100%;
  height: 150px;
  overflow: hidden;
}

.post-horizontal-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
  transition: transform 0.5s ease;
}

.post-horizontal-item:hover .post-horizontal-image {
  transform: scale(1.05);
}

.post-horizontal-overlay {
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

.post-horizontal-item:hover .post-horizontal-overlay {
  opacity: 1;
}

.post-horizontal-content {
  padding: 15px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.post-horizontal-title {
  font-size: 1rem;
  font-weight: 600;
  color: #303133;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.4;
}

.post-horizontal-meta {
  display: flex;
  align-items: center;
  color: #909399;
  font-size: 0.9rem;
  margin-top: auto;
}

/* 第四部分：商品推荐 - 一行多列布局 */
.products-container {
  width: 100%;
}

.products-horizontal-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.product-horizontal-item {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
  cursor: pointer;
  border: 1px solid #e9ecef;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.product-horizontal-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.product-horizontal-image-container {
  position: relative;
  width: 100%;
  height: 150px;
  overflow: hidden;
}

.product-horizontal-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
  transition: transform 0.5s ease;
}

.product-horizontal-item:hover .product-horizontal-image {
  transform: scale(1.05);
}

.product-horizontal-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a52 100%);
  color: white;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 0.8rem;
  display: flex;
  align-items: center;
  font-weight: 500;
  z-index: 2;
}

.product-horizontal-badge .el-icon {
  margin-right: 4px;
  font-size: 0.9rem;
}

.product-horizontal-overlay {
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

.product-horizontal-item:hover .product-horizontal-overlay {
  opacity: 1;
}

.product-horizontal-content {
  padding: 15px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.product-horizontal-title {
  font-size: 1rem;
  font-weight: 600;
  color: #303133;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.4;
}

.product-horizontal-meta {
  display: flex;
  align-items: center;
  color: #909399;
  font-size: 0.9rem;
  margin-top: auto;
}

/* 图片加载指示器 */
.image-loading {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  z-index: 1;
}

.loading-icon {
  font-size: 1.5rem;
  color: rgba(0, 0, 0, 0.3);
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 空状态 */
.empty-state {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 40px 20px;
  text-align: center;
}

.loading-state {
  background: white;
  border-radius: 12px;
  padding: 24px;
  margin-top: 20px;
}

.chart-empty {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 300px;
  background: #f8f9fa;
  border-radius: 8px;
}

.count-badge {
  margin-left: 10px;
  background: #409eff;
  color: white;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 0.8rem;
  font-weight: normal;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .basic-info-container {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .car-main-image-container {
    height: 250px;
  }
  
  .sales-chart-container {
    height: 350px;
  }
  
  .posts-horizontal-grid,
  .products-horizontal-grid {
    grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
    gap: 15px;
  }
}

@media (max-width: 768px) {
  .detail-main {
    padding: 16px;
  }
  
  .section {
    padding: 20px;
  }
  
  .car-name {
    font-size: 1.8rem;
  }
  
  .posts-horizontal-grid,
  .products-horizontal-grid {
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
    gap: 12px;
  }
  
  .post-horizontal-image-container,
  .product-horizontal-image-container {
    height: 120px;
  }
}

@media (max-width: 480px) {
  .detail-header {
    padding: 0 16px;
  }
  
  .page-title {
    font-size: 1.4rem;
  }
  
  .car-name {
    font-size: 1.5rem;
  }
  
  .posts-horizontal-grid,
  .products-horizontal-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
  }
  
  .post-horizontal-image-container,
  .product-horizontal-image-container {
    height: 100px;
  }
  
  .post-horizontal-content,
  .product-horizontal-content {
    padding: 10px;
  }
  
  .post-horizontal-title,
  .product-horizontal-title {
    font-size: 0.9rem;
  }
}
</style>