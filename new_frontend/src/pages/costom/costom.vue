<template>
  <div class="costom-layout">
    <!-- 固定的顶部菜单 - 始终为白色背景黑色文字 -->
    <div class="fixed-header">
      <div class="menu-container">
        <el-row :gutter="10" justify="center" align="middle">
          <!-- 普通菜单项 -->
          <el-col v-for="item in normalMenuItems" :key="item.id" :xs="8" :sm="6" :md="4" :lg="3" :xl="2">
            <div class="grid-content" @click="handleMenuClick(item)" :class="{ active: isActiveMenu(item.path) }">
              <span class="menu-text">{{ item.name }}</span>
            </div>
          </el-col>

          <!-- 合并的操作和设置菜单 -->
          <el-col :xs="8" :sm="6" :md="4" :lg="3" :xl="2">
            <div class="grid-content dropdown-container" @click="handleMoreClick">
              <span class="menu-text">更多</span>
              <el-icon class="dropdown-icon" :class="{ rotated: showCombinedMenu }">
                <ArrowDown />
              </el-icon>

              <!-- 合并的下拉菜单 -->
              <div v-if="showCombinedMenu" class="combined-dropdown-card" @click.stop>
                <div class="dropdown-section">
                  <div class="section-header">
                    <el-icon>
                      <Operation />
                    </el-icon>
                    <span>操作</span>
                  </div>
                  <div class="section-content">
                    <div class="dropdown-item" @click="handlePublishVehicle">
                      <el-icon>
                        <Plus />
                      </el-icon>
                      <span>发布我的车辆</span>
                    </div>
                    <div class="dropdown-item" @click="handlePublishPost">
                      <el-icon>
                        <Document />
                      </el-icon>
                      <span>发布我的帖子</span>
                    </div>
                  </div>
                </div>

                <div class="dropdown-divider"></div>

                <div class="dropdown-section">
                  <div class="section-header">
                    <el-icon>
                      <Setting />
                    </el-icon>
                    <span>设置</span>
                  </div>
                  <div class="section-content">
                    <div class="dropdown-item" @click="handlePersonalSettings">
                      <el-icon>
                        <User />
                      </el-icon>
                      <span>个人信息</span>
                    </div>
                    <div class="dropdown-item" @click="handleChangePassword">
                      <el-icon>
                        <User />
                      </el-icon>
                      <span>修改密码</span>
                    </div>
                    <div class="dropdown-item logout-item" @click="handleLogout">
                      <el-icon>
                        <SwitchButton />
                      </el-icon>
                      <span>退出登录</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>

    <!-- 主要内容区域 - 路由视图 -->
    <div class="main-content">
      <router-view></router-view>
    </div>
  </div>
</template>

<script>
import { defineComponent, ref, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import {
  ArrowDown,
  Plus,
  Document,
  User,
  SwitchButton,
  Operation,
  Setting
} from '@element-plus/icons-vue'

export default defineComponent({
  name: 'CostomLayout',
  components: {
    ArrowDown,
    Plus,
    Document,
    User,
    SwitchButton,
    Operation,
    Setting
  },

  setup() {
    // 响应式数据
    const showCombinedMenu = ref(false)
    const router = useRouter()
    const route = useRoute()

    // 计算属性：判断当前是否是首页
    const isHomePage = computed(() => {
      return route.path === '/costom/home' || route.path === '/costom'
    })

    // 菜单配置
    const normalMenuItems = ref([
      { id: 1, name: '首页', path: '/costom/home' },
      { id: 2, name: '汽车咨询', path: '/costom/zixun' },
      { id: 3, name: '服务商城', path: '/costom/supermarket' },
      { id: 4, name: '交流社区', path: '/costom/community' },
      { id: 5, name: '精彩活动', path: '/costom/activity' },
    ])

    // 检查菜单是否激活
    const isActiveMenu = (menuPath) => {
      return route.path === menuPath ||
        (menuPath === '/costom/home' && route.path === '/costom')
    }

    // 处理更多按钮点击
    const handleMoreClick = (event) => {
      event.stopPropagation()
      showCombinedMenu.value = !showCombinedMenu.value
      console.log('🔄 点击更多按钮，新状态:', showCombinedMenu.value)
    }

    // 关闭菜单
    const closeMenu = () => {
      if (showCombinedMenu.value) {
        showCombinedMenu.value = false
        console.log('🔒 关闭菜单')
      }
    }

    // 处理菜单点击
    const handleMenuClick = (menuItem) => {
      console.log('🔘 点击菜单:', menuItem.name)
      closeMenu()
      if (menuItem.path) {
        router.push(menuItem.path)
      }
    }

    // 发布车辆
    const handlePublishVehicle = () => {
      console.log('🚗 发布我的车辆')
      closeMenu()
      router.push('/costom/mycar')
    }

    // 发布帖子
    const handlePublishPost = () => {
      console.log('📝 发布我的帖子')
      closeMenu()
      router.push('/costom/myPort')
    }

    // 修改密码
    const handleChangePassword = () => {
      console.log('🔒 修改密码')
      closeMenu()
      router.push('/costom/changpassword')
    }

    // 个人设置
    const handlePersonalSettings = () => {
      console.log('⚙️ 个人设置')
      closeMenu()
      router.push('/costom/myInfo')
    }

    // 处理退出登录
    const handleLogout = async () => {
      console.log('🚪 退出登录')
      closeMenu()

      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '退出确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        ElMessage.success('退出登录成功')
        router.push('/login')
      } catch {
        ElMessage.info('取消退出登录')
      }
    }

    // 点击外部关闭菜单
    const handleClickOutside = (event) => {
      if (showCombinedMenu.value && !event.target.closest('.dropdown-container')) {
        closeMenu()
      }
    }

    // 生命周期
    onMounted(() => {
      document.addEventListener('click', handleClickOutside)
      console.log('🚀 布局组件已挂载')
    })

    onUnmounted(() => {
      document.removeEventListener('click', handleClickOutside)
      console.log('🧹 布局组件已卸载')
    })

    return {
      showCombinedMenu,
      normalMenuItems,
      isHomePage,
      isActiveMenu,
      handleMoreClick,
      handleMenuClick,
      handlePublishVehicle,
      handlePublishPost,
      handlePersonalSettings,
      handleLogout,
      handleChangePassword,
      closeMenu
    }
  }
})
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.costom-layout {
  position: relative;
  width: 100%;
  min-height: 100vh;
  overflow-x: hidden;
}

/* 固定的顶部菜单 - 始终为白色背景黑色文字 */
.fixed-header {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  padding: 20px 0;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.1);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  transition: all 0.3s ease;
}

.menu-container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

/* 下拉菜单容器 */
.dropdown-container {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  cursor: pointer;
  user-select: none;
}

.dropdown-icon {
  font-size: 12px;
  transition: transform 0.3s ease;
  opacity: 0.8;
  color: #333;
}

.dropdown-icon.rotated {
  transform: rotate(180deg);
}

/* 合并的下拉卡片样式 */
.combined-dropdown-card {
  position: absolute;
  top: 100%;
  left: 50%;
  transform: translateX(-50%);
  width: 240px;
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(20px);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2), 0 4px 16px rgba(255, 255, 255, 0.1);
  margin-top: 8px;
  z-index: 9999;
  overflow: visible;
  padding: 12px 0;
}

.dropdown-section {
  margin-bottom: 8px;
}

.dropdown-section:last-child {
  margin-bottom: 0;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 16px 8px;
  font-size: 14px;
  font-weight: 600;
  color: #7e57c2;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  margin-bottom: 8px;
}

.section-content {
  padding: 0 8px;
}

.dropdown-divider {
  height: 1px;
  background: rgba(0, 0, 0, 0.1);
  margin: 8px 0;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #333;
  user-select: none;
  border-radius: 6px;
  margin: 2px 0;
  position: relative;
  z-index: 10000;
}

.dropdown-item:hover {
  background: rgba(126, 87, 194, 0.1);
  color: #7e57c2;
  transform: translateX(3px);
}

.dropdown-item:active {
  background: rgba(126, 87, 194, 0.2);
  transform: translateX(3px) scale(0.98);
}

.logout-item {
  color: #f56c6c;
}

.logout-item:hover {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

/* 网格样式 - 始终为黑色文字 */
.grid-content {
  border-radius: 12px;
  min-height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #737373;
  transition: all 0.3s ease;
  cursor: pointer;
  font-weight: 500;
  backdrop-filter: none;
  border: none;
  background: none;
  box-shadow: none;
  margin: 0 2px;
}

.grid-content:hover {
  transform: translateY(-3px);
  background: none;
  border: none;
  box-shadow: none;
  color:#585858;
}

.grid-content.active {
  background: rgba(233, 233, 233, 0.9);
  border: none;
  box-shadow: 1px 1px 5px rgba(0, 0, 0, 0.1);
  color: #2a2a2a;
}

.menu-text {
  font-size: 16px;
  font-weight: 500;
  letter-spacing: 0.5px;
  transition: all 0.3s ease;
  color: #333;
}

/* 主要内容区域 */
.main-content {
  position: relative;
  z-index: 2;
  min-height: 100vh;
  margin-top: 100px; /* 为固定头部留出空间 */
}

/* 响应式设计 */
@media (max-width: 768px) {
  .fixed-header {
    padding: 15px 0;
  }

  .combined-dropdown-card {
    width: 200px;
  }

  .grid-content {
    min-height: 50px;
    margin-bottom: 8px;
  }

  .menu-text {
    font-size: 14px;
  }

  .dropdown-item {
    padding: 8px 10px;
  }

  .main-content {
    margin-top: 80px;
  }
}

@media (max-width: 480px) {
  .fixed-header {
    padding: 10px 0;
  }

  .combined-dropdown-card {
    width: 180px;
    left: 50%;
    transform: translateX(-50%);
  }

  .grid-content {
    min-height: 45px;
    border-radius: 8px;
  }

  .menu-text {
    font-size: 12px;
  }

  .menu-container {
    padding: 0 15px;
  }

  .dropdown-item {
    padding: 6px 8px;
  }

  .main-content {
    margin-top: 70px;
  }
}

/* 确保全屏显示 */
html,
body {
  margin: 0;
  padding: 0;
  width: 100%;
  height: 100%;
  overflow-x: hidden;
}

#app {
  width: 100%;
  height: 100%;
}
</style>