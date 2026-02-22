<template>
  <div>
    <el-container>
      <el-header class="header-container">
        <!-- 轮播图区域 -->
        <div class="banner-section">
          <div class="banner-carousel" v-if="bannerImages.length > 0">
            <el-carousel :interval="4000" :autoplay="true" arrow="always" :height="bannerHeight"
              indicator-position="outside" @change="handleBannerChange">
              <el-carousel-item v-for="(item, index) in bannerImages" :key="item.id || index">
                <div class="banner-item" @click="handleBannerClick(item)">
                  <img :src="item.imageURL" :alt="item.description" class="banner-image"
                    @load="handleImageLoad('banner', index)" @error="handleImageError('banner', index)"
                    :style="{ opacity: getImageLoadState('banner', index) ? 1 : 0 }" />
                  <!-- 加载指示器 -->
                  <div v-if="!getImageLoadState('banner', index)" class="image-loading">
                    <el-icon class="loading-icon">
                      <Loading />
                    </el-icon>
                  </div>
                  <!-- 轮播图遮罩层 -->
                  <div class="banner-overlay">
                    <h3 class="banner-title">{{ item.description }}</h3>
                  </div>
                </div>
              </el-carousel-item>
            </el-carousel>
          </div>

          <!-- 轮播图加载状态 -->
          <div v-else-if="bannerLoading" class="banner-loading">
            <el-skeleton style="width: 100%; height: 400px" animated />
          </div>

          <!-- 轮播图空状态 -->
          <div v-else class="banner-empty">
            <el-empty description="暂无轮播图数据" />
          </div>
        </div>
      </el-header>

      <el-main class="main-container">
        <!-- 汽车图片展示区域 -->
        <div class="cars-section">
          <div class="cars-container" v-if="carImages.length > 0">
            <div class="cars-grid">
              <div class="car-item" v-for="(item, index) in carImages" :key="item.id" @click="handleCarClick(item)">
                <div class="car-image-container">
                  <img :src="item.imageURL" :alt="item.carName" class="car-image" @load="handleImageLoad('car', index)"
                    @error="handleImageError('car', index)"
                    :style="{ opacity: getImageLoadState('car', index) ? 1 : 0 }" />
                  <!-- 加载指示器 -->
                  <div v-if="!getImageLoadState('car', index)" class="image-loading">
                    <el-icon class="loading-icon">
                      <Loading />
                    </el-icon>
                  </div>
                  <!-- 汽车名称 -->
                  <div class="car-name">{{ item.carName }}</div>
                  <!-- 点击提示 -->
                  <div v-if="item.href" class="click-hint">
                    <el-icon class="hint-icon">
                      <Link />
                    </el-icon>
                    <span>点击查看详情</span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 汽车图片加载状态 -->
          <div v-else-if="carLoading" class="cars-loading">
            <el-skeleton :rows="6" animated />
          </div>

          <!-- 汽车图片空状态 -->
          <div v-else class="cars-empty">
            <el-empty description="暂无汽车图片数据" />
          </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { getImageUrl } from '@/api/config'
import { ElMessage } from 'element-plus'
import { Loading, Link } from '@element-plus/icons-vue'

export default {
  name: 'InformationCenter',
  components: {
    Loading,
    Link
  },
  setup() {
    const router = useRouter()

    // 轮播图数据
    const bannerImages = ref([])
    const bannerLoading = ref(false)
    const currentBannerIndex = ref(0)
    const bannerHeight = ref('400px')

    // 汽车图片数据
    const carImages = ref([])
    const carLoading = ref(false)

    // 图片加载状态 - 使用对象存储
    const imageLoadStates = ref({
      banner: {},
      car: {}
    })

    // 获取图片加载状态
    const getImageLoadState = (type, index) => {
      return imageLoadStates.value[type][index] || false
    }

    // 设置图片加载状态
    const setImageLoadState = (type, index, value) => {
      imageLoadStates.value[type][index] = value
    }

    // 加载轮播图数据
    const loadBannerImages = async () => {
      try {
        bannerLoading.value = true
        const response = await getImageUrl()

        if (response?.data) {
          // 过滤条件：type === "资讯中心封面图" 且 status === 1
          bannerImages.value = response.data.filter(item =>
            item.type === "资讯中心封面图" && item.status === 1
          ).map((item, index) => ({
            id: item.id || index + 1,
            imageURL: item.imageURL,
            description: item.description || '轮播图',
            href: item.href
          })).filter(item => item.imageURL)

          // 初始化加载状态
          bannerImages.value.forEach((_, index) => {
            setImageLoadState('banner', index, false)
          })

          console.log('✅ 轮播图加载成功，数量:', bannerImages.value.length)
        } else {
          ElMessage.warning('API返回数据格式异常')
        }
      } catch (err) {
        console.error('轮播图加载失败:', err)
        ElMessage.error('轮播图加载失败')
      } finally {
        bannerLoading.value = false
      }
    }

    // 加载汽车图片数据
    const loadCarImages = async () => {
      try {
        carLoading.value = true
        const response = await getImageUrl()

        if (response?.data) {
          // 过滤条件：type === "资讯中心汽车图" 且 status === 1
          carImages.value = response.data.filter(item =>
            item.type === "资讯中心汽车图" && item.status === 1
          ).map((item, index) => ({
            id: item.id || index + 1,
            imageURL: item.imageURL,
            carName: item.carName || `汽车 ${index + 1}`,
            href: item.href
          })).filter(item => item.imageURL)

          // 初始化加载状态
          carImages.value.forEach((_, index) => {
            setImageLoadState('car', index, false)
          })

          console.log('✅ 汽车图片加载成功，数量:', carImages.value.length)
        } else {
          ElMessage.warning('API返回数据格式异常')
        }
      } catch (err) {
        console.error('汽车图片加载失败:', err)
        ElMessage.error('汽车图片加载失败')
      } finally {
        carLoading.value = false
      }
    }

    // 处理轮播图切换
    const handleBannerChange = (currentIndex) => {
      currentBannerIndex.value = currentIndex
    }

    // 处理轮播图点击
    const handleBannerClick = (item) => {
      if (item.href) {
        handleLinkClick(item.href)
      } else {
        ElMessage.warning('该轮播图暂无跳转链接')
      }
    }

    // InformationCenter.vue 中的 handleCarClick 函数
    const handleCarClick = (item) => {
      if (item.id) {
        // 跳转到汽车详情页，传递id参数
        router.push({
          name: 'CarDetailPage',
          params: { id: item.id }
        })
      } else if (item.href) {
        handleLinkClick(item.href)
      } else {
        ElMessage.warning('该汽车暂无详情信息')
      }
    }

    // 处理链接点击
    const handleLinkClick = (href) => {
      // 判断是内部路由还是外部链接
      if (href.startsWith('http')) {
        // 外部链接，新窗口打开
        window.open(href, '_blank')
      } else {
        // 内部路由，使用router跳转
        router.push(href)
      }
      console.log('🖱️ 点击图片，跳转到:', href)
    }

    // 处理图片加载成功
    const handleImageLoad = (type, index) => {
      setImageLoadState(type, index, true)
    }

    // 处理图片加载失败
    const handleImageError = (type, index) => {
      console.error(`${type}图片加载失败:`, index)
      setImageLoadState(type, index, true)

      // 可以设置默认图片
      if (type === 'banner') {
        bannerImages.value[index].imageURL = '/default-banner.jpg'
      } else if (type === 'car') {
        carImages.value[index].imageURL = '/default-car.jpg'
      }
    }

    // 处理窗口大小变化
    const handleResize = () => {
      const width = window.innerWidth
      if (width < 768) {
        bannerHeight.value = '300px'
      } else if (width < 1024) {
        bannerHeight.value = '350px'
      } else {
        bannerHeight.value = '400px'
      }
    }

    onMounted(() => {
      // 加载轮播图和汽车图片数据
      loadBannerImages()
      loadCarImages()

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
      bannerImages,
      bannerLoading,
      currentBannerIndex,
      carImages,
      carLoading,
      bannerHeight,
      getImageLoadState,
      handleBannerChange,
      handleBannerClick,
      handleCarClick,
      handleImageLoad,
      handleImageError
    }
  }
}
</script>

<style scoped>
/* 重置和基础样式 */
* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

/* 容器样式 */
.header-container {
  padding: 0;
  height: auto;
}

.main-container {
  padding: 0;
  max-width: 1200px;
  margin: 0 auto;
}

/* 轮播图区域样式 */
.banner-section {
  width: 100%;
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.banner-carousel {
  width: 100%;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.banner-item {
  position: relative;
  width: 100%;
  height: 100%;
  cursor: pointer;
  overflow: hidden;
}

.banner-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
  display: block;
  transition: opacity 0.3s ease, transform 0.5s ease;
}

.banner-item:hover .banner-image {
  transform: scale(1.05);
}

.banner-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.7));
  padding: 2rem 1.5rem 1.5rem;
  text-align: left;
  color: white;
}

.banner-title {
  font-size: 1.5rem;
  font-weight: 600;
  margin-bottom: 0.5rem;
  text-shadow: 1px 1px 3px rgba(0, 0, 0, 0.8);
}

/* 汽车图片区域样式 */
.cars-section {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.cars-container {
  width: 100%;
}

.cars-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.car-item {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  cursor: pointer;
}

.car-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.car-image-container {
  position: relative;
  width: 100%;
  height: 250px;
  overflow: hidden;
}

.car-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
  display: block;
  transition: opacity 0.3s ease, transform 0.5s ease;
}

.car-item:hover .car-image {
  transform: scale(1.05);
}

.car-name {
  position: absolute;
  top: 15px;
  left: 15px;
  background: rgba(255, 255, 255, 0.9);
  padding: 8px 15px;
  border-radius: 20px;
  font-weight: 600;
  font-size: 1rem;
  color: #383838;
  box-shadow: none;
  backdrop-filter: blur(5px);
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
}

.car-item:hover .click-hint {
  opacity: 1;
}

.hint-icon {
  font-size: 0.9rem;
}

/* 加载和空状态样式 */
.banner-loading,
.banner-empty,
.cars-loading,
.cars-empty {
  width: 100%;
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.banner-empty,
.cars-empty {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 40px 20px;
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
  0% {
    transform: rotate(0deg);
  }

  100% {
    transform: rotate(360deg);
  }
}

/* Element Plus 轮播图样式重写 */
:deep(.el-carousel) {
  border-radius: 12px;
}

:deep(.el-carousel__container) {
  border-radius: 12px;
}

:deep(.el-carousel__indicators) {
  padding-bottom: 20px;
}

:deep(.el-carousel__arrow) {
  background: rgba(255, 255, 255, 0.8);
  color: #333;
}

:deep(.el-carousel__arrow:hover) {
  background: rgba(255, 255, 255, 0.9);
}

:deep(.el-carousel__indicator) {
  padding: 8px 4px;
}

:deep(.el-carousel__button) {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

/* 响应式设计 */
@media (max-width: 1024px) {

  .banner-section,
  .cars-section {
    max-width: 100%;
  }

  .cars-grid {
    gap: 15px;
  }

  .car-image-container {
    height: 220px;
  }
}

@media (max-width: 768px) {
  .banner-section {
    margin: 15px auto;
    padding: 0 15px;
  }

  .cars-section {
    padding: 15px;
  }

  .cars-grid {
    grid-template-columns: 1fr;
    gap: 15px;
  }

  .car-image-container {
    height: 200px;
  }

  .banner-overlay {
    padding: 1.5rem 1rem 1rem;
  }

  .banner-title {
    font-size: 1.2rem;
  }

  .click-hint {
    opacity: 1;
    /* 在移动端始终显示点击提示 */
    font-size: 0.7rem;
    padding: 4px 8px;
  }
}

@media (max-width: 480px) {
  .banner-section {
    margin: 10px auto;
    padding: 0 10px;
  }

  .cars-section {
    padding: 10px;
  }

  .car-image-container {
    height: 180px;
  }

  .car-name {
    top: 10px;
    left: 10px;
    padding: 6px 12px;
    font-size: 0.9rem;
  }
}

/* 触摸设备优化 */
@media (hover: none) and (pointer: coarse) {
  .banner-item:hover .banner-image {
    transform: none;
  }

  .car-item:hover {
    transform: none;
  }

  .car-item:hover .car-image {
    transform: none;
  }

  .click-hint {
    opacity: 1;
    /* 在触摸设备上始终显示点击提示 */
  }
}
</style>