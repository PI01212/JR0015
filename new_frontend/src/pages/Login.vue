<script setup>
import { ref, reactive, watch } from 'vue'
import { User, Lock, Message } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { userLogin, userRegister } from '@/api/user'
import { CostomLogin, CostomRegister } from '@/api/costom'
import { useAuthStore } from '@/utils/auth'

// 是否处于注册模式
const isRegister = ref(false)
const router = useRouter()
const loading = ref(false)
const authStore = useAuthStore()

// 角色选项
const roleOptions = [
  { label: '用户', value: 'costom' },
  { label: '管理员', value: 'admin' }
]

// 统一表单
const form = reactive({
  id:'',
  username: '',
  account: '',
  password: '',
  confirmPassword: '',
  role: '' // 添加角色字段
})

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^\S{2,16}$/, message: '用户名长度为2-16位，不能包含空格', trigger: 'blur' }
  ],
  account: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { pattern: /^[\u4e00-\u9fa5a-zA-Z0-9]{2,10}$/, message: '账号长度为2-10位，可包含中文、字母、数字', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { pattern: /^\S{5,16}$/, message: '密码长度为5-16位，不能包含空格', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
}

const loginFormRef = ref(null)

// 处理注册 - 强制设置为用户角色，调用用户注册接口
const handleRegister = async () => {
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 注册时调用用户注册接口，传递基本类型参数
        const res = await CostomRegister(
          form.username,
          form.account,
          form.password
        )
        if (res.code === 200) {
          ElMessage.success('注册成功')
          isRegister.value = false
          // 重置表单
          resetForm()
        } else {
          ElMessage.error(res.msg || '注册失败')
        }
      } catch (error) {
        console.error('注册错误:', error)
        ElMessage.error('注册失败，请重试')
      } finally {
        loading.value = false
      }
    }
  })
}

// 处理登录 - 根据角色调用不同接口
const handleLogin = async () => {
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        let res
        
        // 根据角色选择调用不同的登录接口
        if (form.role === 'costom') {
          // 用户登录调用用户登录接口，传递基本类型参数
          res = await CostomLogin(
            form.account,
            form.password,
            form.role
          )
        } else if (form.role === 'admin') {
          // 管理员登录调用管理员登录接口，传递基本类型参数
          res = await userLogin(
            form.account,
            form.password,
            form.role
          )
        } else {
          ElMessage.error('请选择正确的角色')
          return
        }
        
        if (res.code === 200) {
          ElMessage.success('登录成功')
          console.log(res.data.token)
          // 存储 Token 和用户信息到 Pinia + LocalStorage
          authStore.login(res.data.token, res.data.userInfo)
          
          // 根据角色跳转到不同的页面
          if (form.role === 'costom') {
            // 用户登录跳转到用户首页
            await router.push('/costom/home')
          } else if (form.role === 'admin') {
            // 管理员登录跳转到管理员首页
            await router.push('/homepage/default')
          }
        } else {
          ElMessage.error(res.msg || '登录失败')
        }
      } catch (error) {
        console.error('登录错误:', error)
        ElMessage.error('登录失败，请检查账号密码')
      } finally {
        loading.value = false
      }
    }
  })
}

// 处理找回密码
const handleForgotPassword = () => {
  ElMessage.info('请联系管理员或通过邮箱找回密码')
}

// 处理第三方登录
const handleThirdPartyLogin = (type) => {
  ElMessage.info(`使用 ${type.toUpperCase()} 登录`)
}

// 重置表单
const resetForm = () => {
  form.id = ''
  form.username = ''
  form.account = ''
  form.password = ''
  form.confirmPassword = ''
  form.role = ''
}

// 切换注册/登录时重置表单
const toggleRegister = () => {
  isRegister.value = !isRegister.value
  resetForm()
}

// 监听注册模式变化，自动设置角色
watch(isRegister, (newVal) => {
  if (newVal) {
    // 注册模式下，自动设置为用户角色
    form.role = 'costom'
  } else {
    // 登录模式下，清空角色选择
    form.role = ''
  }
})
</script>

<template>
  <div class="login-container">
    <div class="theme-background">
      <div class="car-showroom"></div>
      <div class="tech-grid"></div>
      <div class="floating-cars">
        <div class="car car-1"></div>
        <div class="car car-2"></div>
        <div class="car car-3"></div>
      </div>
      <div class="particles"></div>
    </div>
    
    <el-card class="login-card" shadow="hover">
      <div class="header-section">
        <h1 class="system-title">数字化汽车销售营销平台</h1>
        <h2 class="login-title">{{ isRegister ? '用户注册' : '欢迎登录' }}</h2>
      </div>

      <el-form ref="loginFormRef" :model="form" :rules="rules" class="login-form" label-width="0">
        <el-form-item prop="account">
          <el-input 
            v-model="form.account" 
            placeholder="账号" 
            :prefix-icon="User" 
            clearable 
            class="custom-input"
          />
        </el-form-item>
        
        <el-form-item prop="username" v-if="isRegister">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            :prefix-icon="User"
            clearable
            class="custom-input"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            show-password
            clearable
            class="custom-input"
          />
        </el-form-item>

        <el-form-item v-if="isRegister" prop="confirmPassword">
          <el-input 
            v-model="form.confirmPassword" 
            type="password" 
            placeholder="确认密码" 
            :prefix-icon="Lock"
            show-password 
            clearable 
            class="custom-input"
          />
        </el-form-item>

        <!-- 角色选择 -->
        <el-form-item prop="role">
          <el-radio-group v-model="form.role" class="role-radio-group" :disabled="isRegister">
            <el-radio 
              v-for="option in roleOptions" 
              :key="option.value" 
              :label="option.value"
              class="role-radio"
            >
              {{ option.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- 注册时的提示信息 -->
        <div v-if="isRegister" class="register-tip">
          <el-alert
            title="注册说明"
            type="info"
            description="新注册的用户默认为普通用户角色，管理员权限需要联系系统管理员开通"
            :closable="false"
            show-icon
          />
        </div>

        <el-form-item class="button-container">
          <el-button 
            type="primary" 
            @click="isRegister ? handleRegister() : handleLogin()" 
            class="submit-button"
            :loading="loading"
          >
            {{ isRegister ? '注册' : '登录' }}
          </el-button>
        </el-form-item>

        <div class="operation-links">
          <el-link type="primary" @click="toggleRegister">
            {{ isRegister ? '已有账号？去登录' : '没有账号？去注册' }}
          </el-link>
          <el-link v-if="!isRegister" type="primary" @click="handleForgotPassword">
            忘记密码？
          </el-link>
        </div>

        <template v-if="!isRegister">
          <div class="divider">
            <span class="divider-text">其他登录方式</span>
          </div>

          <div class="third-party-login">
            <el-button @click="handleThirdPartyLogin('email')" class="third-party-button">
              <el-icon><Message /></el-icon>
            </el-button>
            <el-button @click="handleThirdPartyLogin('qq')" class="third-party-button">
              <el-icon><img src="@/assets/QQ.svg" alt="QQ" width="20" height="20" /></el-icon>
            </el-button>
            <el-button @click="handleThirdPartyLogin('wechat')" class="third-party-button">
              <el-icon><img src="@/assets/wechat-fill.svg" alt="WeChat" width="20" height="20" /></el-icon>
            </el-button>
          </div>
        </template>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
}

/* 主题背景 */
.theme-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
}

/* 汽车展厅效果 */
.car-showroom {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: 
    radial-gradient(circle at 20% 30%, rgba(64, 158, 255, 0.15) 0%, transparent 50%),
    radial-gradient(circle at 80% 70%, rgba(255, 99, 71, 0.1) 0%, transparent 50%);
  opacity: 0.8;
}

/* 科技网格 */
.tech-grid {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: 
    linear-gradient(rgba(255, 255, 255, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.05) 1px, transparent 1px);
  background-size: 50px 50px;
  animation: gridMove 20s linear infinite;
}

@keyframes gridMove {
  0% {
    transform: translate(0, 0);
  }
  100% {
    transform: translate(50px, 50px);
  }
}

/* 浮动汽车图标 */
.floating-cars {
  position: absolute;
  width: 100%;
  height: 100%;
}

.car {
  position: absolute;
  width: 60px;
  height: 30px;
  background-size: contain;
  background-repeat: no-repeat;
  opacity: 0.6;
  filter: drop-shadow(0 0 8px currentColor);
}

.car-1 {
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 512 512'%3E%3Cpath fill='%23409EFF' d='M499.99 176h-59.87l-16.64-41.6C406.38 110.88 365.6 96 319.5 96h-127c-46.1 0-86.88 14.88-103.99 38.4L71.87 176H12.01C4.2 176-1.53 183.34.37 190.91l6 24C7.7 220.25 12.5 224 18.01 224h20.07C24.65 235.73 16 252.78 16 272v48c0 16.12 6.16 30.67 16 41.93V416c0 17.67 14.33 32 32 32h32c17.67 0 32-14.33 32-32v-32h256v32c0 17.67 14.33 32 32 32h32c17.67 0 32-14.33 32-32v-54.07c9.84-11.26 16-25.81 16-41.93v-48c0-19.22-8.65-36.27-22.07-48H494c5.51 0 10.31-3.75 11.64-9.09l6-24c1.89-7.57-3.84-14.91-11.65-14.91zm-352.06-17.83c7.29-18.22 24.94-30.17 44.57-30.17h127c19.63 0 37.28 11.95 44.57 30.17L384 208H128l19.93-49.83zM96 319.8c-19.2 0-32-12.76-32-31.9S76.8 256 96 256s48 28.71 48 47.85-28.8 15.95-48 15.95zm320 0c-19.2 0-48 3.19-48-15.95S396.8 256 416 256s32 12.76 32 31.9-12.8 31.9-32 31.9z'/%3E%3C/svg%3E");
  top: 20%;
  left: 10%;
  animation: floatCar 25s linear infinite;
  color: #409EFF;
}

.car-2 {
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 512 512'%3E%3Cpath fill='%23FF6347' d='M499.99 176h-59.87l-16.64-41.6C406.38 110.88 365.6 96 319.5 96h-127c-46.1 0-86.88 14.88-103.99 38.4L71.87 176H12.01C4.2 176-1.53 183.34.37 190.91l6 24C7.7 220.25 12.5 224 18.01 224h20.07C24.65 235.73 16 252.78 16 272v48c0 16.12 6.16 30.67 16 41.93V416c0 17.67 14.33 32 32 32h32c17.67 0 32-14.33 32-32v-32h256v32c0 17.67 14.33 32 32 32h32c17.67 0 32-14.33 32-32v-54.07c9.84-11.26 16-25.81 16-41.93v-48c0-19.22-8.65-36.27-22.07-48H494c5.51 0 10.31-3.75 11.64-9.09l6-24c1.89-7.57-3.84-14.91-11.65-14.91zm-352.06-17.83c7.29-18.22 24.94-30.17 44.57-30.17h127c19.63 0 37.28 11.95 44.57 30.17L384 208H128l19.93-49.83zM96 319.8c-19.2 0-32-12.76-32-31.9S76.8 256 96 256s48 28.71 48 47.85-28.8 15.95-48 15.95zm320 0c-19.2 0-48 3.19-48-15.95S396.8 256 416 256s32 12.76 32 31.9-12.8 31.9-32 31.9z'/%3E%3C/svg%3E");
  top: 70%;
  left: 80%;
  animation: floatCar 20s linear infinite reverse;
  color: #FF6347;
}

.car-3 {
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 512 512'%3E%3Cpath fill='%2332CD32' d='M499.99 176h-59.87l-16.64-41.6C406.38 110.88 365.6 96 319.5 96h-127c-46.1 0-86.88 14.88-103.99 38.4L71.87 176H12.01C4.2 176-1.53 183.34.37 190.91l6 24C7.7 220.25 12.5 224 18.01 224h20.07C24.65 235.73 16 252.78 16 272v48c0 16.12 6.16 30.67 16 41.93V416c0 17.67 14.33 32 32 32h32c17.67 0 32-14.33 32-32v-32h256v32c0 17.67 14.33 32 32 32h32c17.67 0 32-14.33 32-32v-54.07c9.84-11.26 16-25.81 16-41.93v-48c0-19.22-8.65-36.27-22.07-48H494c5.51 0 10.31-3.75 11.64-9.09l6-24c1.89-7.57-3.84-14.91-11.65-14.91zm-352.06-17.83c7.29-18.22 24.94-30.17 44.57-30.17h127c19.63 0 37.28 11.95 44.57 30.17L384 208H128l19.93-49.83zM96 319.8c-19.2 0-32-12.76-32-31.9S76.8 256 96 256s48 28.71 48 47.85-28.8 15.95-48 15.95zm320 0c-19.2 0-48 3.19-48-15.95S396.8 256 416 256s32 12.76 32 31.9-12.8 31.9-32 31.9z'/%3E%3C/svg%3E");
  top: 40%;
  left: 70%;
  animation: floatCar 30s linear infinite;
  color: #32CD32;
}

@keyframes floatCar {
  0% {
    transform: translateX(-100px) translateY(0) rotate(0deg);
  }
  25% {
    transform: translateX(calc(100vw + 100px)) translateY(-50px) rotate(5deg);
  }
  26% {
    transform: translateX(calc(100vw + 100px)) translateY(-50px) rotate(5deg);
  }
  50% {
    transform: translateX(-100px) translateY(-100px) rotate(0deg);
  }
  75% {
    transform: translateX(calc(100vw + 100px)) translateY(-150px) rotate(-5deg);
  }
  76% {
    transform: translateX(calc(100vw + 100px)) translateY(-150px) rotate(-5deg);
  }
  100% {
    transform: translateX(-100px) translateY(0) rotate(0deg);
  }
}

/* 粒子效果 */
.particles {
  position: absolute;
  width: 100%;
  height: 100%;
}

.particles::before {
  content: '';
  position: absolute;
  width: 100%;
  height: 100%;
  background-image: 
    radial-gradient(circle at 10% 20%, rgba(64, 158, 255, 0.3) 0%, transparent 2%),
    radial-gradient(circle at 30% 40%, rgba(255, 99, 71, 0.3) 0%, transparent 2%),
    radial-gradient(circle at 50% 60%, rgba(50, 205, 50, 0.3) 0%, transparent 2%);
  background-size: 400px 400px;
  animation: particleFloat 15s linear infinite;
}

@keyframes particleFloat {
  0% {
    transform: translate(0, 0);
  }
  100% {
    transform: translate(200px, 200px);
  }
}

/* 登录卡片样式调整 */
.login-card {
  width: 450px;
  padding: 40px;
  border-radius: 16px;
  backdrop-filter: blur(15px);
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 
    0 8px 32px rgba(0, 0, 0, 0.2),
    0 0 30px rgba(64, 158, 255, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.2);
  animation: cardFloat 6s ease-in-out infinite;
  position: relative;
  z-index: 10;
}

@keyframes cardFloat {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

.login-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
}

/* 系统标题增强 */
.system-title {
  font-size: 36px;
  background: linear-gradient(120deg, #409EFF, #3a8ee6, #0066cc);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  font-weight: bold;
  margin-bottom: 16px;
  letter-spacing: 1px;
  text-shadow: 0 2px 10px rgba(64, 158, 255, 0.2);
  position: relative;
}

.system-title::after {
  content: '';
  position: absolute;
  bottom: -8px;
  left: 25%;
  width: 50%;
  height: 3px;
  background: linear-gradient(90deg, transparent, #409EFF, transparent);
  border-radius: 2px;
}

.login-title {
  font-size: 24px;
  color: #2c3e50;
  font-weight: 500;
  margin: 0;
}

.login-form {
  margin-top: 20px;
}

.custom-input :deep(.el-input__wrapper) {
  border-radius: 8px;
  height: 44px;
  box-shadow: 
    0 2px 6px rgba(0, 0, 0, 0.05),
    inset 0 1px 0 rgba(255, 255, 255, 0.5);
  border: 1px solid rgba(64, 158, 255, 0.2);
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.9);
}

.custom-input :deep(.el-input__wrapper:hover),
.custom-input :deep(.el-input__wrapper.is-focus) {
  border-color: #409EFF;
  box-shadow: 
    0 0 0 2px rgba(64, 158, 255, 0.2),
    0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 角色选择样式 */
.role-radio-group {
  width: 100%;
  display: flex;
  justify-content: space-around;
}

.role-radio {
  margin: 0 10px;
}

:deep(.role-radio .el-radio__label) {
  font-size: 14px;
  padding-left: 8px;
}

/* 注册提示信息 */
.register-tip {
  margin: 15px 0;
}

:deep(.register-tip .el-alert) {
  padding: 12px;
}

:deep(.register-tip .el-alert__description) {
  font-size: 12px;
  margin-top: 5px;
}

.button-container {
  margin-top: 30px;
}

/* 按钮增强 */
.submit-button {
  width: 100%;
  height: 44px;
  font-size: 16px;
  border-radius: 8px;
  background: linear-gradient(135deg, #409EFF 0%, #0066cc 100%);
  border: none;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  z-index: 1;
}

.submit-button::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.5s ease;
  z-index: -1;
}

.submit-button:hover::before {
  left: 100%;
}

.submit-button:hover {
  transform: translateY(-2px);
  box-shadow: 
    0 4px 20px rgba(64, 158, 255, 0.4),
    0 0 15px rgba(64, 158, 255, 0.2);
}

.operation-links {
  display: flex;
  justify-content: space-between;
  margin: 20px 0;
  padding: 0 10px;
}

.divider {
  position: relative;
  text-align: center;
  margin: 30px 0;
}

.divider::before,
.divider::after {
  content: '';
  position: absolute;
  top: 50%;
  width: 35%;
  height: 1px;
  background-color: #e0e0e0;
}

.divider::before {
  left: 0;
}

.divider::after {
  right: 0;
}

.divider-text {
  background-color: #fff;
  padding: 0 15px;
  color: #909399;
  font-size: 14px;
}

.third-party-login {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 20px;
}

.third-party-button {
  width: 44px;
  height: 44px;
  padding: 0;
  border-radius: 50%;
  transition: all 0.3s ease;
}

.third-party-button:hover {
  transform: translateY(-2px);
  background-color: #f5f7fa;
}

.third-party-button i {
  font-size: 20px;
}

.icon-QQ {
  color: #12B7F5;
}

.icon-weixin {
  color: #07C160;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .login-card {
    width: 90%;
    padding: 30px 20px;
  }
  
  .system-title {
    font-size: 28px;
  }
  
  .car {
    width: 40px;
    height: 20px;
  }
}
</style>