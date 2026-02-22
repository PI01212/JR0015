import { createRouter, createWebHistory } from 'vue-router'

// 登录 & 主页
import Login from '@/pages/Login.vue'
import HomePage from '@/pages/HomePage.vue'
import { useAuthStore } from '@/utils/auth'
import defaultPage from '@/pages/default.vue'

const routes = [
  { path: '/', redirect: '/login' },  // 默认跳转到登录页
  { path: '/login', name: 'Login', component: Login },

  // 客户路由
  {
    path: '/costom',
    component: () => import('@/pages/costom/costom.vue'),
    meta: {
      requiresAuth: true,
      role: 'costom'
    },
    children: [
      {
        path: '',
        name: 'CostomHome',  // 给默认子路由命名
        component: () => import('@/pages/costom/son/HomeContent.vue'),
        meta: {
          requiresAuth: true,
          role: 'costom'
        }
      },
      {
        path: 'home',
        name: 'CostomHomeRedirect',
        redirect: { name: 'CostomHome' }
      },
      {
        path: 'zixun',
        name: 'Zixun',
        component: () => import('@/pages/costom/son/zixun.vue'),
        meta: {
          requiresAuth: true,
          role: 'costom'
        }
      },
      {
        path: 'supermarket',
        name: 'Supermarket',
        component: () => import('@/pages/costom/son/supermarket.vue'),
        meta: {
          requiresAuth: true,
          role: 'costom'
        }
      },
      {
        path: 'community',
        name: 'Community',
        component: () => import('@/pages/costom/son/community.vue'),
        meta: {
          requiresAuth: true,
          role: 'costom'
        }
      },
      {
        path: 'activity',
        name: 'Activity',
        component: () => import('@/pages/costom/son/activity.vue'),
        meta: {
          requiresAuth: true,
          role: 'costom'
        }
      },
      {
        path: 'myPort',
        name: 'myPort',
        component: () => import('@/pages/costom/son/operation/myPort.vue'),
        meta: {
          requiresAuth: true,
          role: 'costom'
        }
      },
      {
        path: 'mycar',
        name: 'mycar',
        component: () => import('@/pages/costom/son/operation/mycar.vue'),
        meta: {
          requiresAuth: true,
          role: 'costom'
        }
      },
      {
        path: 'changpassword',
        name: 'changpassword',
        component: () => import('@/pages/costom/son/setting/changpassword.vue'),
        meta: {
          requiresAuth: true,
          role: 'costom'
        }
      },
      {
        path: 'myinfo',
        name: 'myinfo',
        component: () => import('@/pages/costom/son/setting/myInfo.vue'),
        meta: {
          requiresAuth: true,
          role: 'costom'
        }
      },
      {
        path: 'detail',
        name: 'ArticleDetailPage',
        component: () => import('@/pages/costom/son/ArticleDetailPage.vue'),
        meta: {
          requiresAuth: true,
          role: 'costom'
        }
      },
      {
        path: 'zixunDetail',
        name: 'ZixunDetailPage',
        component: () => import('@/pages/costom/son/zixunDetail.vue'),
        meta: {
          requiresAuth: true,
          role: 'costom'
        }
      },
            {
        path: 'carDetail/:id',
        name: 'CarDetailPage',
        component: () => import('@/pages/costom/son/carDetail.vue'),
        meta: {
          requiresAuth: true,
          role: 'costom'
        }
      },
      {
        path: 'goodsdetail/:id',
        name: 'GoodsDetailPage',
        component: () => import('@/pages/costom/son/goodsDetail.vue'),
        meta: {
          requiresAuth: true,
          role: 'costom'
        }
      },
    ]
  },

  // 管理员路由
  {
    path: '/homepage',
    component: HomePage,  // 使用导入的 HomePage 组件
    meta: {
      requiresAuth: true,
      role: 'admin'
    },
    children: [
      {
        path: 'default',
        name: 'AdminDefault',
        component: defaultPage,  // 使用导入的 defaultPage 组件
        meta: {
          requiresAuth: true,
          role: 'admin'
        }
      },
      {
        path: 'activity',
        name: 'AdminActivity',
        component: () => import('@/pages/Users/Activity.vue'),
        meta: {
          requiresAuth: true,
          role: 'admin'
        }
      },
      {
        path: 'carinfo',
        name: 'AdminCarInfo',
        component: () => import('@/pages/Users/CarInfo.vue'),
        meta: {
          requiresAuth: true,
          role: 'admin'
        }
      },
      {
        path: 'goods',
        name: 'AdminGoods',
        component: () => import('@/pages/Users/Goods.vue'),
        meta: {
          requiresAuth: true,
          role: 'admin'
        }
      },
      {
        path: 'info',
        name: 'AdminInfo',
        component: () => import('@/pages/Users/Info.vue'),
        meta: {
          requiresAuth: true,
          role: 'admin'
        }
      },
      {
        path: 'order',
        name: 'AdminOrder',
        component: () => import('@/pages/Users/Order.vue'),
        meta: {
          requiresAuth: true,
          role: 'admin'
        }
      },
      {
        path: 'changepassword',
        name: 'AdminChangePassword',
        component: () => import('@/pages/Settings/ChangePassword.vue'),
        meta: {
          requiresAuth: true,
          role: 'admin'
        }
      },
      {
        path: 'profile',
        name: 'AdminProfile',
        component: () => import('@/pages/Settings/Profile.vue'),
        meta: {
          requiresAuth: true,
          role: 'admin'
        }
      },
      {
        path: 'config',
        name: 'Config',
        component: () => import('@/pages/Users/config.vue'),
        meta: {
          requiresAuth: true,
          role: 'admin'
        }
      },
      // 可以添加更多管理员子路由
      {
        path: '',
        redirect: { name: 'AdminDefault' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局前置守卫
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  console.log('🔍 当前路由:', to.path)
  console.log('🛡️ 用户 Token:', authStore.userToken)
  console.log('👤 用户角色:', authStore.userInfo?.role)

  // 检查是否需要认证 - 从所有匹配的路由记录中检查
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const requiredRole = to.matched.find(record => record.meta.role)?.meta.role

  console.log('🔐 需要认证:', requiresAuth)
  console.log('🎯 需要的角色:', requiredRole)

  // 不需要认证的页面直接放行
  if (!requiresAuth) {
    return next()
  }

  // 检查是否登录
  if (!authStore.userToken) {
    console.log('🚨 未登录，跳转至 /login')
    return next('/login')
  }

  // 检查角色权限
  const userRole = authStore.userInfo?.role

  if (requiredRole && userRole !== requiredRole) {
    console.log('🚫 权限不足，用户角色:', userRole, '需要的角色:', requiredRole)

    // 根据用户角色跳转到对应的首页
    if (userRole === 'costom') {
      return next('/costom') // 跳转到客户首页
    } else if (userRole === 'admin') {
      return next('/homepage/default')
    } else {
      return next('/login')
    }
  }

  console.log('✅ 权限验证通过，允许访问')
  next()
})

export default router