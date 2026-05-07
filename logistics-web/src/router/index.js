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
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册', guest: true }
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
        path: 'address',
        name: 'UserAddress',
        component: () => import('../views/user/AddressBook.vue'),
        meta: { title: '地址簿', role: 1 }
      },
      {
        path: 'order/submit',
        name: 'UserOrderSubmit',
        component: () => import('../views/user/OrderSubmit.vue'),
        meta: { title: '我要寄件', role: 1 }
      },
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
        meta: { title: '我的派送', role: 2 }
      },
      {
        path: 'grab',
        name: 'CourierOrderGrab',
        component: () => import('../views/courier/OrderGrab.vue'),
        meta: { title: '抢单大厅', role: 2 }
      },
      {
        path: 'exceptions',
        name: 'CourierExceptions',
        component: () => import('../views/courier/ExceptionList.vue'),
        meta: { title: '异常工单', role: 2 }
      },
      {
        path: 'performance',
        name: 'CourierPerformance',
        component: () => import('../views/courier/Performance.vue'),
        meta: { title: '绩效看板', role: 2 }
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
        path: 'inventory',
        name: 'AdminInventory',
        component: () => import('../views/admin/StationInventory.vue'),
        meta: { title: '网点出入库', role: 3 }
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
      },
      {
        path: 'exceptions',
        name: 'AdminExceptions',
        component: () => import('../views/admin/ExceptionManage.vue'),
        meta: { title: '异常工单处理', role: 3 }
      },
      {
        path: 'performance',
        name: 'AdminPerformance',
        component: () => import('../views/admin/Performance.vue'),
        meta: { title: '网点绩效考核', role: 3 }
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

  // 设置当前页面的角色状态，确保侧边栏等组件能正确响应
  if (to.meta.role) {
    userStore.setCurrentRole(to.meta.role)
    if (!userStore.hasRole(to.meta.role)) {
      return next('/login?role=' + to.meta.role)
    }
  } else {
    userStore.setCurrentRole(null)
  }
  next()
})

export default router
