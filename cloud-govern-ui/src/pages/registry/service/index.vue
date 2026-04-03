<template>
  <div class="service-page">
    <!-- 搜索表单 -->
    <t-card class="search-card">
      <t-form :data="searchForm" layout="inline" @submit="handleSearch" @reset="handleReset">
        <t-form-item label="服务名" name="serviceNamePattern">
          <t-input v-model="searchForm.serviceNamePattern" placeholder="请输入服务名" clearable />
        </t-form-item>
        <t-form-item label="分组" name="groupNamePattern">
          <t-input v-model="searchForm.groupNamePattern" placeholder="请输入分组名" clearable />
        </t-form-item>
        <t-form-item>
          <t-button theme="primary" type="submit">查询</t-button>
          <t-button theme="default" type="reset" style="margin-left: 8px">重置</t-button>
        </t-form-item>
      </t-form>
    </t-card>

    <!-- 服务列表 -->
    <t-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>服务列表 (共 {{ totalCount }} 个服务)</span>
          <t-button theme="default" @click="loadData">
            <template #icon><t-icon name="refresh" /></template>
            刷新
          </t-button>
        </div>
      </template>

      <t-table
        :data="tableData"
        :columns="columns"
        :loading="loading"
        row-key="name"
        @row-click="handleRowClick"
      >
        <template #name="{ row }">
          <t-link theme="primary">{{ row.name }}</t-link>
        </template>
        <template #instanceStatus="{ row }">
          <t-space>
            <t-tag theme="success">{{ row.healthyInstanceCount || 0 }} 健康</t-tag>
            <t-tag v-if="(row.totalInstanceCount || 0) - (row.healthyInstanceCount || 0) > 0" theme="danger">
              {{ (row.totalInstanceCount || 0) - (row.healthyInstanceCount || 0) }} 不健康
            </t-tag>
          </t-space>
        </template>
        <template #operation="{ row }">
          <t-link theme="primary" @click.stop="showInstances(row)">查看实例</t-link>
        </template>
      </t-table>
    </t-card>

    <!-- 实例列表弹窗 -->
    <t-dialog
      v-model:visible="instanceDialogVisible"
      :header="`${currentService?.name || ''} - 实例列表`"
      width="900px"
      :footer="false"
    >
      <t-table
        :data="instanceList"
        :columns="instanceColumns"
        :loading="instanceLoading"
        row-key="instanceId"
        size="small"
      >
        <template #address="{ row }">
          <span>{{ row.ip }}:{{ row.port }}</span>
        </template>
        <template #healthy="{ row }">
          <t-tag :theme="row.healthy ? 'success' : 'danger'">
            {{ row.healthy ? '健康' : '不健康' }}
          </t-tag>
        </template>
        <template #enabled="{ row }">
          <t-tag :theme="row.enabled ? 'success' : 'warning'">
            {{ row.enabled ? '已上线' : '已下线' }}
          </t-tag>
        </template>
        <template #weight="{ row }">
          <t-input-number
            v-model="row.weight"
            :min="0.01"
            :max="10000"
            :step="1"
            size="small"
            style="width: 100px"
            @change="(value: number) => handleWeightChange(row, value)"
          />
        </template>
        <template #registerTime="{ row }">
          {{ formatTime(row.registerTime) }}
        </template>
        <template #operation="{ row }">
          <t-space>
            <t-popconfirm
              v-if="row.enabled"
              content="确定下线该实例吗？"
              @confirm="handleOffline(row)"
            >
              <t-link theme="warning">下线</t-link>
            </t-popconfirm>
            <t-popconfirm
              v-else
              content="确定上线该实例吗？"
              @confirm="handleOnline(row)"
            >
              <t-link theme="success">上线</t-link>
            </t-popconfirm>
          </t-space>
        </template>
      </t-table>
    </t-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import {
  Card as TCard,
  Form as TForm,
  FormItem as TFormItem,
  Input as TInput,
  InputNumber as TInputNumber,
  Button as TButton,
  Table as TTable,
  Tag as TTag,
  Space as TSpace,
  Link as TLink,
  Dialog as TDialog,
  Icon as TIcon,
  Popconfirm as TPopconfirm,
  MessagePlugin,
} from 'tdesign-vue-next';
import type { PrimaryTableCol } from 'tdesign-vue-next';
import {
  getServiceList,
  getInstanceList,
  onlineInstance,
  offlineInstance,
  updateInstanceWeight,
  type Service,
  type Instance,
  type ServiceQuery,
} from '@/api/registry';

// 搜索表单
const searchForm = reactive<ServiceQuery>({
  pageNo: 1,
  pageSize: 100,
  serviceNamePattern: '',
  groupNamePattern: '',
});

// 表格数据
const tableData = ref<Service[]>([]);
const totalCount = ref(0);
const loading = ref(false);

// 表格列配置
const columns: PrimaryTableCol[] = [
  { colKey: 'name', title: '服务名', width: 250, cell: 'name' },
  { colKey: 'groupName', title: '分组', width: 120 },
  { colKey: 'instanceStatus', title: '实例状态', width: 180, cell: 'instanceStatus' },
  { colKey: 'totalInstanceCount', title: '实例数', width: 80 },
  { colKey: 'operation', title: '操作', width: 120, cell: 'operation' },
];

// 实例列表弹窗
const instanceDialogVisible = ref(false);
const instanceLoading = ref(false);
const instanceList = ref<Instance[]>([]);
const currentService = ref<Service | null>(null);

// 实例表格列配置
const instanceColumns: PrimaryTableCol[] = [
  { colKey: 'address', title: '地址', width: 160, cell: 'address' },
  { colKey: 'clusterName', title: '集群', width: 100 },
  { colKey: 'healthy', title: '健康状态', width: 100, cell: 'healthy' },
  { colKey: 'enabled', title: '启用状态', width: 100, cell: 'enabled' },
  { colKey: 'weight', title: '权重', width: 120, cell: 'weight' },
  { colKey: 'registerTime', title: '注册时间', width: 160, cell: 'registerTime' },
  { colKey: 'operation', title: '操作', width: 100, cell: 'operation' },
];

// 加载数据
async function loadData() {
  loading.value = true;
  try {
    const result = await getServiceList(searchForm);
    tableData.value = result.services || [];
    totalCount.value = result.count || 0;
  } catch {
    // 错误已在拦截器中处理
  } finally {
    loading.value = false;
  }
}

// 搜索
function handleSearch() {
  loadData();
}

// 重置
function handleReset() {
  searchForm.serviceNamePattern = '';
  searchForm.groupNamePattern = '';
  loadData();
}

// 点击行
function handleRowClick({ row }: { row: Service }) {
  showInstances(row);
}

// 显示实例列表
async function showInstances(service: Service) {
  currentService.value = service;
  instanceDialogVisible.value = true;
  instanceLoading.value = true;

  try {
    const result = await getInstanceList({
      serviceName: service.name,
      groupName: service.groupName,
    });
    instanceList.value = result.hosts || [];
  } catch {
    instanceList.value = [];
  } finally {
    instanceLoading.value = false;
  }
}

// 格式化时间
function formatTime(timestamp: number): string {
  if (!timestamp) return '-';
  return new Date(timestamp).toLocaleString();
}

// 修改权重（带防抖）
let weightChangeTimer: ReturnType<typeof setTimeout> | null = null;
async function handleWeightChange(instance: Instance, weight: number) {
  if (!currentService.value) return;

  // 清除之前的定时器
  if (weightChangeTimer) {
    clearTimeout(weightChangeTimer);
  }

  // 500ms 防抖
  weightChangeTimer = setTimeout(async () => {
    try {
      await updateInstanceWeight({
        serviceName: currentService.value!.name,
        groupName: currentService.value!.groupName,
        ip: instance.ip,
        port: instance.port,
        cluster: instance.clusterName,
        weight,
      });
      MessagePlugin.success('权重修改成功');
    } catch {
      // 失败后重新加载实例列表
      showInstances(currentService.value!);
    }
  }, 500);
}

// 上线实例
async function handleOnline(instance: Instance) {
  if (!currentService.value) return;

  try {
    await onlineInstance({
      serviceName: currentService.value.name,
      groupName: currentService.value.groupName,
      ip: instance.ip,
      port: instance.port,
      cluster: instance.clusterName,
    });
    MessagePlugin.success('实例已上线');
    instance.enabled = true;
  } catch {
    // 错误已在拦截器中处理
  }
}

// 下线实例
async function handleOffline(instance: Instance) {
  if (!currentService.value) return;

  try {
    await offlineInstance({
      serviceName: currentService.value.name,
      groupName: currentService.value.groupName,
      ip: instance.ip,
      port: instance.port,
      cluster: instance.clusterName,
    });
    MessagePlugin.success('实例已下线');
    instance.enabled = false;
  } catch {
    // 错误已在拦截器中处理
  }
}

onMounted(() => {
  loadData();
});
</script>

<style scoped lang="less">
.service-page {
  .search-card {
    margin-bottom: 16px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
