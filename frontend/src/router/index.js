import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/',
    component: () => import('../components/Layout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('../views/Home.vue'),
        meta: { title: '首页', icon: 'home' }
      },
      {
        path: 'sys/user',
        name: 'UserList',
        component: () => import('../views/user/UserList.vue'),
        meta: { title: '用户管理', icon: 'user', perm: 'user:list' }
      },
      {
        path: 'sys/role',
        name: 'RoleList',
        component: () => import('../views/role/RoleList.vue'),
        meta: { title: '角色管理', icon: 'team', perm: 'role:list' }
      },
      {
        path: 'sys/menu',
        name: 'MenuList',
        component: () => import('../views/menu/MenuList.vue'),
        meta: { title: '菜单管理', icon: 'menu', perm: 'menu:list' }
      },
      {
        path: 'sys/log',
        name: 'OperLog',
        component: () => import('../views/operlog/OperLog.vue'),
        meta: { title: '操作日志', icon: 'file-text', perm: 'log:list' }
      },
      {
        path: 'ticket/manage',
        name: 'TicketList',
        component: () => import('../views/ticket/TicketList.vue'),
        meta: { title: '票务管理', icon: 'ticket', perm: 'ticket:list' }
      },
      {
        path: 'ticket/shop',
        name: 'TicketShop',
        component: () => import('../views/ticket/TicketShop.vue'),
        meta: { title: '票务商城', icon: 'shopping' }
      },
      {
        path: 'ticket/order',
        name: 'OrderList',
        component: () => import('../views/order/OrderList.vue'),
        meta: { title: '订单管理', icon: 'file-done', perm: 'order:list' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const whiteList = ['Login', 'Register']

  if (!token && !whiteList.includes(to.name)) {
    next({ name: 'Login' })
  } else if (token && whiteList.includes(to.name)) {
    next({ name: 'Home' })
  } else {
    next()
  }
})

export default router
