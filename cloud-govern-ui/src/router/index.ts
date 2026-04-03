import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router';
import { useUserStore } from '@/store/user';

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/pages/login/index.vue'),
    meta: { title: '登录', requiresAuth: false },
  },
  {
    path: '/',
    component: () => import('@/layouts/default.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/pages/dashboard/index.vue'),
        meta: { title: '首页', icon: 'home' },
      },
      {
        path: 'system',
        name: 'System',
        meta: { title: '系统管理', icon: 'setting' },
        children: [
          {
            path: 'user',
            name: 'User',
            component: () => import('@/pages/system/user/index.vue'),
            meta: { title: '用户管理', icon: 'user' },
          },
          {
            path: 'role',
            name: 'Role',
            component: () => import('@/pages/system/role/index.vue'),
            meta: { title: '角色管理', icon: 'user-group' },
          },
          {
            path: 'menu',
            name: 'Menu',
            component: () => import('@/pages/system/menu/index.vue'),
            meta: { title: '菜单管理', icon: 'menu' },
          },
        ],
      },
      {
        path: 'registry',
        name: 'Registry',
        meta: { title: '服务注册', icon: 'cloud' },
        children: [
          {
            path: 'service',
            name: 'ServiceRegistry',
            component: () => import('@/pages/registry/service/index.vue'),
            meta: { title: '服务管理', icon: 'server' },
          },
        ],
      },
      {
        path: 'config',
        name: 'ConfigCenter',
        meta: { title: '配置中心', icon: 'setting-1' },
        children: [
          {
            path: 'config',
            name: 'Config',
            component: () => import('@/pages/config/config/index.vue'),
            meta: { title: '配置管理', icon: 'file' },
          },
        ],
      },
      {
        path: 'monitor',
        name: 'Monitor',
        meta: { title: '服务监控', icon: 'location' },
        children: [
          {
            path: 'health',
            name: 'Health',
            component: () => import('@/pages/monitor/health/index.vue'),
            meta: { title: '健康监控', icon: 'heart' },
          },
          {
            path: 'alert-rule',
            name: 'AlertRule',
            component: () => import('@/pages/monitor/alert-rule/index.vue'),
            meta: { title: '告警规则', icon: 'notification' },
          },
          {
            path: 'alert-record',
            name: 'AlertRecord',
            component: () => import('@/pages/monitor/alert-record/index.vue'),
            meta: { title: '告警记录', icon: 'history' },
          },
        ],
      },
      {
        path: 'gateway',
        name: 'GatewayAdmin',
        meta: { title: '网关管理', icon: 'gateway' },
        children: [
          {
            path: 'route',
            name: 'GatewayRoute',
            component: () => import('@/pages/gateway/route/index.vue'),
            meta: { title: '路由管理', icon: 'route' },
          },
        ],
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/pages/error/404.vue'),
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

// 路由守卫
router.beforeEach((to, _from, next) => {
  // 设置页面标题
  document.title = `${to.meta.title || 'Cloud Govern'} - 微服务治理平台`;

  const userStore = useUserStore();

  // 不需要登录的页面
  if (to.meta.requiresAuth === false) {
    next();
    return;
  }

  // 检查登录状态
  if (!userStore.isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } });
    return;
  }

  next();
});

export default router;
