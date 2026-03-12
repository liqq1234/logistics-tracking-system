import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: { title: '物流追踪', guest: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录', guest: true }
  },
  {
    path: '/trace/:id',
    name: 'TraceDetail',
    component: () => import('../views/TraceDetail.vue'),
    meta: { title: '运单详情', guest: true }
  },
  // 消费者路由
  {
    path: '/user',
    component: () => import('../layout/MainLayout.vue'),
    children: [
      {
        path: 'orders',
        name: 'UserOrders',
        component: () => import('../views/user/OrderList.vue'),
        meta: { title: '我的订单', role: 1 }
      }
    ]
  },
  // 快递员路由
  {
    path: '/courier',
    component: () => import('../layout/MainLayout.vue'),
    children: [
      {
        path: 'tasks',
        name: 'CourierTasks',
        component: () => import('../views/courier/TaskList.vue'),
        meta: { title: '任务列表', role: 2 }
      }
    ]
  },
  // 管理员路由
  {
    path: '/admin',
    component: () => import('../layout/MainLayout.vue'),
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/admin/Dashboard.vue'),
        meta: { title: '数据看板', role: 3 }
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('../views/admin/OrderManage.vue'),
        meta: { title: '全局订单管理', role: 3 }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('../views/admin/UserManage.vue'),
        meta: { title: '用户/网点维护', role: 3 }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：权限控制
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  document.title = to.meta.title ? `${to.meta.title} - 智流物流系统` : '智流物流系统'

  // 如果目标路由需要特定权限
  if (to.meta.role) {
    if (!userStore.isLoggedIn) {
      next('/login')
    } else if (Number(userStore.roleType) !== to.meta.role) {
      next('/') // 无权访问时退回首页
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router
