<template>
  <t-layout class="app-layout">
    <t-aside class="app-aside">
      <div class="logo">
        <h1>Cloud Govern</h1>
      </div>
      <t-menu theme="dark" :value="activeMenu" :expanded="expandedMenu" @expand="handleMenuExpand">
        <t-menu-item value="dashboard" @click="router.push('/dashboard')">
          <template #icon>
            <t-icon name="home" />
          </template>
          首页
        </t-menu-item>
        <t-submenu value="system">
          <template #icon>
            <t-icon name="setting" />
          </template>
          <template #title>系统管理</template>
          <t-menu-item value="user" @click="router.push('/system/user')">用户管理</t-menu-item>
          <t-menu-item value="role" @click="router.push('/system/role')">角色管理</t-menu-item>
          <t-menu-item value="menu" @click="router.push('/system/menu')">菜单管理</t-menu-item>
        </t-submenu>
        <t-submenu value="registry">
          <template #icon>
            <t-icon name="cloud" />
          </template>
          <template #title>服务注册</template>
          <t-menu-item value="service" @click="router.push('/registry/service')">服务管理</t-menu-item>
        </t-submenu>
        <t-submenu value="config">
          <template #icon>
            <t-icon name="setting-1" />
          </template>
          <template #title>配置中心</template>
          <t-menu-item value="config" @click="router.push('/config/config')">配置管理</t-menu-item>
        </t-submenu>
        <t-submenu value="monitor">
          <template #icon>
            <t-icon name="location" />
          </template>
          <template #title>服务监控</template>
          <t-menu-item value="health" @click="router.push('/monitor/health')">健康监控</t-menu-item>
          <t-menu-item value="alert-rule" @click="router.push('/monitor/alert-rule')">告警规则</t-menu-item>
          <t-menu-item value="alert-record" @click="router.push('/monitor/alert-record')">告警记录</t-menu-item>
        </t-submenu>
        <t-submenu value="gateway">
          <template #icon>
            <t-icon name="gateway" />
          </template>
          <template #title>网关管理</template>
          <t-menu-item value="route" @click="router.push('/gateway/route')">路由管理</t-menu-item>
        </t-submenu>
      </t-menu>
    </t-aside>

    <t-layout>
      <t-header class="app-header">
        <div class="header-left">
          <t-breadcrumb>
            <t-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
              {{ item.title }}
            </t-breadcrumb-item>
          </t-breadcrumb>
        </div>
        <div class="header-right">
          <t-dropdown :options="userOptions" @click="handleUserClick">
            <t-button variant="text">
              <template #icon>
                <t-icon name="user-circle" />
              </template>
              {{ userStore.userInfo?.nickname || userStore.userInfo?.username || '用户' }}
              <t-icon name="chevron-down" />
            </t-button>
          </t-dropdown>
        </div>
      </t-header>

      <t-content class="app-content">
        <router-view />
      </t-content>
    </t-layout>
  </t-layout>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import {
  Layout as TLayout,
  Aside as TAside,
  Header as THeader,
  Content as TContent,
  Menu as TMenu,
  MenuItem as TMenuItem,
  Submenu as TSubmenu,
  Icon as TIcon,
  Breadcrumb as TBreadcrumb,
  BreadcrumbItem as TBreadcrumbItem,
  Dropdown as TDropdown,
  Button as TButton,
} from 'tdesign-vue-next';
import type { DropdownOption } from 'tdesign-vue-next';
import { useUserStore } from '@/store/user';

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();

const expandedMenu = ref<string[]>([]);

const activeMenu = computed(() => {
  const path = route.path;
  if (path.startsWith('/dashboard')) return 'dashboard';
  if (path.startsWith('/system/user')) return 'user';
  if (path.startsWith('/system/role')) return 'role';
  if (path.startsWith('/system/menu')) return 'menu';
  if (path.startsWith('/registry/service')) return 'service';
  if (path.startsWith('/config/config')) return 'config';
  if (path.startsWith('/monitor/health')) return 'health';
  if (path.startsWith('/monitor/alert-rule')) return 'alert-rule';
  if (path.startsWith('/monitor/alert-record')) return 'alert-record';
  if (path.startsWith('/gateway/route')) return 'route';
  return '';
});

const breadcrumbs = computed(() => {
  const matched = route.matched.filter((item) => item.meta?.title);
  const result = [{ path: '/dashboard', title: '首页' }];
  matched.forEach((item) => {
    if (item.meta?.title && item.meta.title !== '首页') {
      result.push({ path: item.path, title: item.meta.title as string });
    }
  });
  return result;
});

const userOptions = [
  { content: '个人中心', value: 'profile' },
  { content: '退出登录', value: 'logout' },
];

function handleMenuExpand(value: (string | number)[]) {
  expandedMenu.value = value.map(String);
}

async function handleUserClick(dropdownItem: DropdownOption) {
  if (dropdownItem.value === 'logout') {
    await userStore.logoutAction();
    router.push('/login');
  }
}

onMounted(() => {
  if (!userStore.userInfo) {
    userStore.fetchUserInfo();
  }
  // 自动展开当前菜单的父级
  if (route.path.startsWith('/system')) {
    expandedMenu.value = ['system'];
  } else if (route.path.startsWith('/registry')) {
    expandedMenu.value = ['registry'];
  } else if (route.path.startsWith('/config')) {
    expandedMenu.value = ['config'];
  } else if (route.path.startsWith('/monitor')) {
    expandedMenu.value = ['monitor'];
  } else if (route.path.startsWith('/gateway')) {
    expandedMenu.value = ['gateway'];
  }
});
</script>

<style scoped lang="less">
.app-layout {
  height: 100vh;
}

.app-aside {
  width: 220px;
  background: #001529;

  .logo {
    height: 64px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(255, 255, 255, 0.1);

    h1 {
      margin: 0;
      color: #fff;
      font-size: 18px;
      font-weight: 600;
    }
  }
}

.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.app-content {
  padding: 24px;
  background: #f5f5f5;
  overflow: auto;
}
</style>
