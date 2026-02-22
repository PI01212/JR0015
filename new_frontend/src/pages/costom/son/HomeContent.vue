<template>
  <div class="home-content" :class="{ 'full-screen': isHomePage, 'normal-content': !isHomePage }">
    <!-- 欢迎信息 - 整合轮播图背景 -->
    <section class="welcome-section sliding-section">
      <!-- 轮播图背景 -->
      <div class="carousel-background" v-if="backgroundImages.length > 0">
        <el-carousel 
          :interval="4000" 
          :autoplay="true" 
          arrow="never"
          :indicator-position="'inside'" 
          :height="'100vh'"
          @change="handleSlideChange"
        >
          <el-carousel-item v-for="(item, index) in backgroundImages" :key="item.id || index">
            <div class="background-image-container">
              <img 
                :src="item.url" 
                :alt="item.title" 
                class="background-image"
                @load="handleImageLoad('background', index)"
                @error="handleImageError('background', index)"
                :style="{ opacity: imageLoadStates.background[index] ? 1 : 0 }"
              />
              <div class="image-overlay"></div>
              <!-- 加载指示器 -->
              <div v-if="!imageLoadStates.background[index]" class="image-loading">
                <el-icon class="loading-icon"><Loading /></el-icon>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
      </div>

      <!-- 加载状态 -->
      <div v-else-if="backgroundLoading" class="loading-background">
        <el-skeleton style="width: 100%; height: 100%" animated />
      </div>

      <!-- 欢迎内容 -->
      <div class="welcome-content">
        <h1 class="welcome-title">新款汽车资讯全方位了解</h1>
        <p class="welcome-subtitle">精准服务每一位中国车主</p>
        <el-button round class="detail-btn">了解详情</el-button>
        
        <!-- 滚动指示器 -->
        <div class="scroll-indicator">
          <el-icon class="scroll-icon">
            <ArrowDown />
          </el-icon>
        </div>
      </div>
    </section>

    <!-- 汽车展示轮播图区域 -->
    <section class="sliding-section section-1">
      <div class="section-content">
        <!-- 汽车名字导航 -->
        <div class="car-names-nav" v-if="carouselImages.length > 0">
          <div 
            v-for="(item, index) in carouselImages" 
            :key="`nav-${item.id}`"
            class="car-name-item"
            :class="{ active: currentCarouselIndex === index }"
            @click="goToSlide(index)"
          >
            {{ item.carName || `汽车 ${index + 1}` }}
          </div>
        </div>
        
        <!-- 轮播图容器 -->
        <div class="carousel-container" v-if="carouselImages.length > 0">
          <el-carousel 
            ref="carouselRef"
            :interval="4000" 
            :autoplay="true" 
            :loop="true"
            :height="carouselHeight"
            indicator-position="none"
            @change="handleCarouselChange"
          >
            <el-carousel-item v-for="(item, index) in carouselImages" :key="item.id">
              <div class="carousel-item" @click="handleImageClick(item)">
                <img 
                  :src="item.imageURL" 
                  :alt="item.description" 
                  class="carousel-image"
                  @load="handleImageLoad('carousel', index)"
                  @error="handleImageError('carousel', index)"
                  :style="{ opacity: imageLoadStates.carousel[index] ? 1 : 0 }"
                />
                <!-- 加载指示器 -->
                <div v-if="!imageLoadStates.carousel[index]" class="image-loading">
                  <el-icon class="loading-icon"><Loading /></el-icon>
                </div>
                <div class="carousel-overlay">
                  <!-- <h3 class="carousel-title">{{ item.description }}</h3> -->
                </div>
              </div>
            </el-carousel-item>
          </el-carousel>
        </div>

        <!-- 加载状态 -->
        <div v-else-if="carouselLoading" class="carousel-loading">
          <el-skeleton :rows="5" animated />
        </div>

        <!-- 空状态 -->
        <div v-else class="carousel-empty">
          <el-empty description="暂无汽车展示数据" />
        </div>
      </div>
    </section>

    <!-- 资讯中心区域 -->
    <section class="sliding-section section-2">
      <div class="section-content">
        <h2 class="section-title">资讯中心</h2>
        <p class="section-desc">
          探索最新汽车资讯，获取专业知识，为您的驾驶决策提供支持。
        </p>
        <div class="information-center-container">
          <!-- 加载状态 -->
          <div v-if="informationCenterLoading" class="information-center-loading">
            <el-skeleton :rows="6" animated />
          </div>
          
          <!-- 空状态 -->
          <div v-else-if="informationCenterImages.length === 0" class="information-center-empty">
            <el-empty description="暂无资讯中心数据" />
          </div>
          
          <!-- 资讯中心内容 -->
          <div v-else class="information-center-list">
            <div 
              class="information-item" 
              v-for="(item, index) in informationCenterImages" 
              :key="item.id"
              @click="handleInformationClick(item)"
            >
              <div class="information-image-container">
                <img 
                  :src="item.imageURL" 
                  :alt="item.description" 
                  class="information-image"
                  @load="handleImageLoad('information', index)"
                  @error="handleImageError('information', index)"
                  :style="{ opacity: imageLoadStates.information[index] ? 1 : 0 }"
                />
                <!-- 加载指示器 -->
                <div v-if="!imageLoadStates.information[index]" class="image-loading">
                  <el-icon class="loading-icon"><Loading /></el-icon>
                </div>
                <!-- 点击提示 -->
                <div v-if="item.href" class="click-hint">
                  <el-icon class="hint-icon"><Link /></el-icon>
                  <span>点击查看详情</span>
                </div>
              </div>
              <div class="information-content">
                <p class="information-desc">{{ item.description }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script>
import { defineComponent, ref, computed, onMounted, onUnmounted } from 'vue'
import { getImageUrl } from '@/api/config'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Star,
  ArrowDown,
  Loading,
  Link
} from '@element-plus/icons-vue'

export default defineComponent({
  name: 'HomeContent',
  components: {
    Star,
    ArrowDown,
    Loading,
    Link
  },

  setup() {
    const route = useRoute()
    const router = useRouter()
    
    // 计算属性：判断当前是否是首页
    const isHomePage = computed(() => {
      return route.path === '/costom/home' || route.path === '/costom'
    })

    // 背景轮播图相关数据
    const backgroundImages = ref([])
    const backgroundLoading = ref(false)
    const currentBackgroundIndex = ref(0)

    // 内容轮播图相关数据
    const carouselImages = ref([])
    const carouselLoading = ref(false)
    const currentCarouselIndex = ref(0)
    const carouselRef = ref(null)

    // 资讯中心数据
    const informationCenterImages = ref([])
    const informationCenterLoading = ref(false)

    // 响应式轮播图高度
    const carouselHeight = ref('600px')

    // 图片加载状态管理
    const imageLoadStates = ref({
      background: {},
      carousel: {},
      information: {}
    })

    // 图片加载成功处理
    const handleImageLoad = (type, index) => {
      imageLoadStates.value[type][index] = true
    }

    // 图片加载失败处理
    const handleImageError = (type, index) => {
      console.error(`${type}图片加载失败:`, index)
      imageLoadStates.value[type][index] = true // 仍然设置为true以隐藏加载指示器
      
      // 可以设置默认图片
      if (type === 'background') {
        backgroundImages.value[index].url = '/default-background.jpg'
      } else if (type === 'carousel') {
        carouselImages.value[index].imageURL = '/default-car.jpg'
      } else if (type === 'information') {
        informationCenterImages.value[index].imageURL = '/default-information.jpg'
      }
    }

    // 加载背景轮播图数据
    const loadBackgroundImages = async () => {
      try {
        backgroundLoading.value = true
        const response = await getImageUrl()

        if (response?.data) {
          // 过滤条件：type === "首页轮播图" 且 status === 1
          backgroundImages.value = response.data.filter(item => 
            item.type === "首页轮播图" && item.status === 1
          ).map((item, index) => ({
            id: item.id || index + 1,
            url: item.imageURL,
            title: `背景图片 ${item.id || index + 1}`,
            description: `第 ${item.id || index + 1} 张背景图片`
          })).filter(item => item.url)
          
          // 初始化加载状态
          backgroundImages.value.forEach((_, index) => {
            imageLoadStates.value.background[index] = false
          })
          
          console.log('✅ 背景轮播图加载成功，数量:', backgroundImages.value.length)
        } else {
          ElMessage.warning('API返回数据格式异常')
        }
      } catch (err) {
        console.error('背景轮播图加载失败:', err)
        ElMessage.error('背景轮播图加载失败')
      } finally {
        backgroundLoading.value = false
      }
    }

    // 加载内容轮播图数据
    const loadCarouselImages = async () => {
      try {
        carouselLoading.value = true
        const response = await getImageUrl()

        if (response?.data) {
          // 过滤条件：type === "汽车展示图" 且 status === 1
          carouselImages.value = response.data.filter(item => 
            item.type === "汽车展示图" && item.status === 1
          ).map(item => ({
            id: item.id,
            imageURL: item.imageURL,
            description: item.description,
            href: item.href,
            carName: item.carName
          }))
          
          // 初始化加载状态
          carouselImages.value.forEach((_, index) => {
            imageLoadStates.value.carousel[index] = false
          })
          
          console.log('✅ 汽车展示轮播图加载成功，数量:', carouselImages.value.length)
        } else {
          ElMessage.warning('API返回数据格式异常')
        }
      } catch (err) {
        console.error('轮播图加载失败:', err)
        ElMessage.error('轮播图加载失败')
      } finally {
        carouselLoading.value = false
      }
    }

    // 加载资讯中心数据
    const loadInformationCenterImages = async () => {
      try {
        informationCenterLoading.value = true
        const response = await getImageUrl()

        if (response?.data) {
          // 过滤条件：type === "资讯中心封面图" 且 status === 1
          informationCenterImages.value = response.data.filter(item => 
            item.type === "资讯中心封面图" && item.status === 1
          ).map((item, index) => ({
            id: item.id || index + 1,
            imageURL: item.imageURL,
            description: item.description || '暂无描述',
            title: item.title || `资讯 ${index + 1}`,
            href: item.href // 保留href字段用于跳转
          })).filter(item => item.imageURL)
          
          // 初始化加载状态
          informationCenterImages.value.forEach((_, index) => {
            imageLoadStates.value.information[index] = false
          })
          
          console.log('✅ 资讯中心图片加载成功，数量:', informationCenterImages.value.length)
        } else {
          ElMessage.warning('API返回数据格式异常')
        }
      } catch (err) {
        console.error('资讯中心图片加载失败:', err)
        ElMessage.error('资讯中心图片加载失败')
      } finally {
        informationCenterLoading.value = false
      }
    }

    // 处理背景轮播图切换
    const handleSlideChange = (currentIndex) => {
      currentBackgroundIndex.value = currentIndex
    }

    // 处理内容轮播图切换
    const handleCarouselChange = (currentIndex) => {
      currentCarouselIndex.value = currentIndex
    }

    // 跳转到指定幻灯片
    const goToSlide = (index) => {
      if (carouselRef.value && index >= 0 && index < carouselImages.value.length) {
        carouselRef.value.setActiveItem(index)
        currentCarouselIndex.value = index
      }
    }

    // 处理汽车轮播图图片点击
    const handleImageClick = (item) => {
      if (item.href) {
        // 判断是内部路由还是外部链接
        if (item.href.startsWith('http')) {
          // 外部链接，新窗口打开
          window.open(item.href, '_blank')
        } else {
          // 内部路由，使用router跳转
          router.push(item.href)
        }
        console.log('🖱️ 点击轮播图，跳转到:', item.href)
      } else {
        ElMessage.warning('该图片暂无跳转链接')
      }
    }

    // 处理资讯中心图片点击
    const handleInformationClick = (item) => {
      if (item.href) {
        // 判断是内部路由还是外部链接
        if (item.href.startsWith('http')) {
          // 外部链接，新窗口打开
          window.open(item.href, '_blank')
        } else {
          // 内部路由，使用router跳转
          router.push(item.href)
        }
        console.log('🖱️ 点击资讯中心图片，跳转到:', item.href)
      } else {
        ElMessage.warning('该资讯暂无详情链接')
      }
    }

    // 处理窗口大小变化
    const handleResize = () => {
      const width = window.innerWidth
      if (width < 768) {
        carouselHeight.value = '400px'
      } else if (width < 1024) {
        carouselHeight.value = '500px'
      } else {
        carouselHeight.value = '600px'
      }
    }

    onMounted(() => {
      // 加载背景、内容和资讯中心轮播图数据
      loadBackgroundImages()
      loadCarouselImages()
      loadInformationCenterImages()
      
      // 初始化轮播图高度
      handleResize()
      
      // 添加窗口大小变化监听
      window.addEventListener('resize', handleResize)
    })

    onUnmounted(() => {
      // 清理事件监听
      window.removeEventListener('resize', handleResize)
    })

    return {
      backgroundImages,
      backgroundLoading,
      currentBackgroundIndex,
      carouselImages,
      carouselLoading,
      currentCarouselIndex,
      carouselRef,
      carouselHeight,
      informationCenterImages,
      informationCenterLoading,
      isHomePage,
      imageLoadStates,
      handleSlideChange,
      handleCarouselChange,
      goToSlide,
      handleImageClick,
      handleInformationClick,
      handleImageLoad,
      handleImageError
    }
  }
})
</script>

<style scoped>
/* 重置和基础样式 */
* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

/* 首页全屏样式 */
.home-content.full-screen {
  width: 100%;
  min-height: 100vh;
  overflow-x: hidden;
}

.home-content.full-screen::-webkit-scrollbar {
  display: none;
}

.home-content.full-screen {
  -ms-overflow-style: none;
  scrollbar-width: none;
}

/* 普通页面样式 */
.home-content.normal-content {
  width: 100%;
  min-height: 100vh;
  background: #ffffff;
}

/* 统一的滑动区域样式 */
.sliding-section {
  width: 100%;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  padding: 20px 0;
  background: rgb(255, 255, 255);
}

.home-content.normal-content .sliding-section {
  min-height: auto;
  padding: 60px 0;
}

.section-content {
  width: 100%;
  max-width: 1400px;
  padding: 0 20px;
  text-align: center;
}

/* 欢迎区域样式 - 整合轮播图背景 */
.welcome-section {
  background: none;
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

/* 轮播图背景容器 - 优化控制样式 */
.carousel-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  /* 添加容器控制 */
  overflow: hidden;
  border-radius: 0; /* 可根据需要调整圆角 */
}

.background-image-container {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  /* 添加容器内控制 */
  border-radius: inherit; /* 继承父容器圆角 */
}

.background-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
  display: block;
  min-width: 100%;
  min-height: 100%;
  flex-shrink: 0;
  position: absolute;
  top: 0;
  left: 0;
  transition: opacity 0.3s ease;
  /* 确保图片在容器内 */
  border-radius: inherit;
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(to bottom,
      rgba(0, 0, 0, 0.5) 0%,
      rgba(0, 0, 0, 0.3) 30%,
      rgba(0, 0, 0, 0.2) 50%,
      rgba(0, 0, 0, 0.4) 100%);
  z-index: 1;
  /* 确保遮罩层也在容器内 */
  border-radius: inherit;
}

.loading-background {
  width: 100%;
  height: 100%;
  background: #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 欢迎内容 - 置于轮播图上方 */
.welcome-content {
  position: relative;
  z-index: 2;
  text-align: center;
  color: white;
  max-width: 800px;
  padding: 0 20px;
}

.welcome-title {
  font-size: clamp(2.5rem, 5vw, 4rem);
  color: white;
  margin-bottom: 1.5rem;
  text-shadow: 2px 2px 8px rgba(0, 0, 0, 0.7);
  font-weight: 700;
  line-height: 1.2;
}

.welcome-subtitle {
  font-size: clamp(1.2rem, 3vw, 1.8rem);
  color: rgba(255, 255, 255, 0.9);
  text-shadow: 1px 1px 4px rgba(0, 0, 0, 0.5);
  margin-bottom: 3rem;
}

.detail-btn {
  font-size: clamp(0.9rem, 2vw, 1rem);
  padding: clamp(10px, 2vw, 15px) clamp(20px, 4vw, 30px);
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
}

.detail-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
}

/* 滚动指示器 */
.scroll-indicator {
  position: absolute;
  bottom: 40px;
  left: 50%;
  transform: translateX(-50%);
  animation: bounce 2s infinite;
}

.home-content.normal-content .scroll-indicator {
  display: none;
}

.scroll-icon {
  font-size: clamp(1.5rem, 3vw, 2rem);
  color: rgba(255, 255, 255, 0.8);
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateX(-50%) translateY(0);
  }
  40% {
    transform: translateX(-50%) translateY(-10px);
  }
  60% {
    transform: translateX(-50%) translateY(-5px);
  }
}

/* 汽车名字导航样式 */
.car-names-nav {
  display: flex;
  justify-content: center;
  gap: clamp(16px, 3vw, 32px);
  margin-bottom: clamp(20px, 4vw, 30px);
  flex-wrap: wrap;
}

.car-name-item {
  padding: clamp(8px, 2vw, 10px) clamp(20px, 4vw, 40px);
  background: none;
  border-radius: 25px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #c1c1c1;
  font-weight: 500;
  font-size: clamp(1rem, 2.5vw, 1.5rem);
  border: none;
  backdrop-filter: blur(10px);
  white-space: nowrap;
}

.car-name-item:hover {
  background: none;
  color: #7c7c7c;
  transform: translateY(-3px);
  box-shadow: none;
}

.car-name-item.active {
  background: none;
  color: rgb(39, 39, 39);
  border-color: transparent;
  box-shadow: none;
  transform: translateY(-2px);
}

/* 轮播图容器样式 */
.carousel-container {
  width: 100%;
  max-width: min(1200px, 90vw);
  margin: 0 auto;
  position: relative;
}

/* 轮播图项样式 */
.carousel-item {
  position: relative;
  width: 100%;
  height: 100%;
  cursor: pointer;
  border-radius: clamp(8px, 2vw, 16px);
  overflow: hidden;
  transition: transform 0.3s ease;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.carousel-item:hover {
  transform: scale(1.02);
}

.carousel-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
  display: block;
  min-width: 100%;
  min-height: 100%;
  border-radius: clamp(8px, 2vw, 16px);
  transition: opacity 0.3s ease;
  position: absolute;
  top: 0;
  left: 0;
}

.carousel-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.8));
  padding: clamp(1.5rem, 3vw, 3rem) clamp(1rem, 2vw, 2rem) clamp(1rem, 2vw, 2rem);
  text-align: left;
  color: white;
  z-index: 2;
}

.carousel-title {
  font-size: clamp(1.2rem, 2.5vw, 1.8rem);
  font-weight: 600;
  margin-bottom: 0.5rem;
  text-shadow: 1px 1px 3px rgba(0, 0, 0, 0.8);
}

/* 加载和空状态样式 */
.carousel-loading {
  width: 100%;
  max-width: min(1200px, 90vw);
  margin: 0 auto;
}

.carousel-empty {
  width: 100%;
  max-width: min(1200px, 90vw);
  margin: 0 auto;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 40px 20px;
}

/* 资讯中心区域样式 */
.section-2 {
  background: rgb(243, 243, 243);
}

.section-title {
  font-size: clamp(2rem, 4vw, 3rem);
  color: #333;
  margin-bottom: 1rem;
  font-weight: 600;
}

.section-desc {
  font-size: clamp(1rem, 2vw, 1.2rem);
  color: #666;
  margin-bottom: clamp(2rem, 4vw, 3rem);
  max-width: 600px;
  margin-left: auto;
  margin-right: auto;
  line-height: 1.6;
}

/* 资讯中心容器 */
.information-center-container {
  width: 100%;
  max-width: min(1200px, 90vw);
  margin: 0 auto;
}

.information-center-loading {
  width: 100%;
  margin: 0 auto;
}

.information-center-empty {
  width: 100%;
  margin: 0 auto;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 40px 20px;
}

/* 资讯中心列表样式 */
.information-center-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(300px, 100%), 1fr));
  gap: clamp(2rem, 4vw, 3rem);
  margin-top: clamp(1.5rem, 3vw, 2rem);
}

.information-item {
  background: white;
  border-radius: clamp(12px, 2vw, 20px);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  transition: all 0.3s ease;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(0, 0, 0, 0.05);
  cursor: pointer;
  position: relative;
}

.information-item:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
}

.information-image-container {
  width: 100%;
  height: clamp(200px, 30vw, 250px);
  overflow: hidden;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f8f9fa;
}

.information-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
  display: block;
  min-width: 100%;
  min-height: 100%;
  transition: transform 0.3s ease, opacity 0.3s ease;
  position: absolute;
  top: 0;
  left: 0;
}

.information-item:hover .information-image {
  transform: scale(1.05);
}

.information-content {
  padding: clamp(1.5rem, 3vw, 2rem);
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  text-align: center;
}

.information-desc {
  color: #333;
  font-size: clamp(0.95rem, 1.8vw, 1.1rem);
  line-height: 1.6;
  margin: 0;
  font-weight: 500;
}

/* 点击提示样式 */
.click-hint {
  position: absolute;
  bottom: 10px;
  right: 10px;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 0.8rem;
  display: flex;
  align-items: center;
  gap: 5px;
  opacity: 0;
  transition: opacity 0.3s ease;
  z-index: 3;
}

.information-item:hover .click-hint {
  opacity: 1;
}

.hint-icon {
  font-size: 0.9rem;
}

/* 图片加载指示器 */
.image-loading {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  z-index: 2;
}

.loading-icon {
  font-size: 2rem;
  color: rgba(0, 0, 0, 0.3);
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* Element Plus 轮播图样式重写 - 优化指示器居中 */
:deep(.welcome-section .el-carousel) {
  border-radius: inherit;
  height: 100%;
}

:deep(.welcome-section .el-carousel__container) {
  border-radius: inherit;
  height: 100vh !important;
  position: relative;
}

/* 指示点样式 - 居中显示 */
:deep(.welcome-section .el-carousel__indicators) {
  position: absolute;
  bottom: 30px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  z-index: 10;
  background: rgba(0, 0, 0, 0.3);
  padding: 8px 16px;
  border-radius: 20px;
  backdrop-filter: blur(5px);
}

:deep(.welcome-section .el-carousel__indicator) {
  padding: 0;
  margin: 0;
  width: 12px;
  height: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

:deep(.welcome-section .el-carousel__button) {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.6);
  border: none;
  transition: all 0.3s ease;
}

:deep(.welcome-section .el-carousel__indicator.is-active .el-carousel__button) {
  background-color: #fff;
  width: 12px;
  height: 12px;
}

:deep(.welcome-section .el-carousel__indicator:hover .el-carousel__button) {
  background-color: rgba(255, 255, 255, 0.9);
}

:deep(.welcome-section .el-carousel__arrow) {
  display: none; /* 保持隐藏箭头 */
}

/* 其他轮播图样式 */
:deep(.el-carousel) {
  border-radius: 0;
}

:deep(.el-carousel__container) {
  border-radius: 0;
  position: relative;
  height: v-bind(carouselHeight);
}

:deep(.el-carousel__indicators) {
  display: none;
}

:deep(.el-carousel__arrow) {
  display: none;
}

/* 确保轮播图容器在flex布局中正确显示 */
:deep(.carousel-background .el-carousel__item) {
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .sliding-section {
    min-height: 100vh;
    padding: 40px 0;
  }
  
  .home-content.normal-content .sliding-section {
    padding: 40px 0;
    min-height: auto;
  }
  
  .car-names-nav {
    gap: 12px;
  }
  
  .car-name-item {
    padding: 8px 16px;
    font-size: 1rem;
  }
  
  .information-center-list {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }
  
  .home-content.normal-content {
    padding: 15px;
  }
  
  :deep(.el-carousel__container) {
    height: 400px;
  }
  
  .click-hint {
    opacity: 1; /* 在移动端始终显示点击提示 */
    font-size: 0.7rem;
    padding: 4px 8px;
  }
  
  /* 响应式指示器调整 */
  :deep(.welcome-section .el-carousel__indicators) {
    bottom: 20px;
    gap: 8px;
    padding: 6px 12px;
  }
  
  :deep(.welcome-section .el-carousel__indicator) {
    width: 10px;
    height: 10px;
  }
  
  :deep(.welcome-section .el-carousel__button) {
    width: 6px;
    height: 6px;
  }
  
  :deep(.welcome-section .el-carousel__indicator.is-active .el-carousel__button) {
    width: 10px;
    height: 10px;
  }
}

@media (max-width: 480px) {
  .sliding-section {
    min-height: 100vh;
    padding: 30px 0;
  }
  
  .home-content.normal-content .sliding-section {
    padding: 30px 0;
    min-height: auto;
  }
  
  .car-names-nav {
    flex-direction: column;
    align-items: center;
    gap: 10px;
  }
  
  .car-name-item {
    width: 90%;
    text-align: center;
    padding: 8px 12px;
  }
  
  .information-center-list {
    gap: 1rem;
  }
  
  .home-content.normal-content {
    padding: 10px;
  }
  
  :deep(.el-carousel__container) {
    height: 300px;
  }
  
  /* 响应式指示器调整 */
  :deep(.welcome-section .el-carousel__indicators) {
    bottom: 15px;
    gap: 6px;
    padding: 4px 10px;
  }
  
  :deep(.welcome-section .el-carousel__indicator) {
    width: 8px;
    height: 8px;
  }
  
  :deep(.welcome-section .el-carousel__button) {
    width: 4px;
    height: 4px;
  }
  
  :deep(.welcome-section .el-carousel__indicator.is-active .el-carousel__button) {
    width: 8px;
    height: 8px;
  }
}

/* 超小屏幕设备 */
@media (max-width: 320px) {
  .section-content {
    padding: 0 10px;
  }
  
  .welcome-title {
    font-size: 2rem;
  }
  
  .welcome-subtitle {
    font-size: 1rem;
  }
  
  .car-name-item {
    font-size: 0.9rem;
    padding: 6px 10px;
  }
}

/* 超大屏幕设备 */
@media (min-width: 1920px) {
  .section-content {
    max-width: 1600px;
  }
  
  .carousel-container {
    max-width: 1400px;
  }
  
  .information-center-container {
    max-width: 1200px;
  }
}

/* 平滑滚动 */
html {
  scroll-behavior: smooth;
}

/* 触摸设备优化 */
@media (hover: none) and (pointer: coarse) {
  .carousel-item:hover {
    transform: none;
  }
  
  .information-item:hover {
    transform: none;
  }
  
  .car-name-item:hover {
    transform: none;
  }
  
  .information-item:hover .information-image {
    transform: none;
  }
  
  .click-hint {
    opacity: 1; /* 在触摸设备上始终显示点击提示 */
  }
}
</style>