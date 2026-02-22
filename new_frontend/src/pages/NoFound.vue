<!-- @/pages/NotFound.vue -->
<template>
  <div class="not-found">
    <h1>404 - 页面不存在</h1>
    <p>您访问的页面不存在或您没有权限访问。</p>
    <el-button type="primary" @click="goHome">返回首页</el-button>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/utils/auth'

const router = useRouter()
const authStore = useAuthStore()

const goHome = () => {
  const userRole = authStore.userInfo?.role
  if (userRole === 'costom') {
    router.push('/costom/home')
  } else if (userRole === 'admin') {
    router.push('/homepage/default')
  } else {
    router.push('/login')
  }
}
</script>

<style scoped>
.not-found {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  height: 100vh;
  text-align: center;
}

.not-found h1 {
  color: #f56c6c;
  margin-bottom: 20px;
}

.not-found p {
  margin-bottom: 30px;
  color: #606266;
}
</style>