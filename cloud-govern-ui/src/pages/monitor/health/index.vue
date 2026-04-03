<template>
  <div class="monitor-health-page">
    <!-- 服务健康概览 -->
    <t-card title="服务健康监控" :bordered="false">
      <template #actions>
        <t-button theme="primary" @click="loadData">
          <template #icon><refresh-icon /></template>
          刷新
        </t-button>
      </template>

      <t-row :gutter="[16, 16]">
        <t-col :span="6" v-for="service in healthList" :key="service.serviceName">
          <t-card :bordered="true" class="service-card">
            <template #header>
              <div class="service-header">
                <span class="service-name">{{ service.serviceName }}</span>
                <t-tag :theme="service.status === 'UP' ? 'success' : 'danger'">
                  {{ service.status }}
                </t-tag>
              </div>
            </template>
            
            <div class="service-stats">
              <div class="stat-item">
                <div class="stat-value">{{ service.totalInstances }}</div>
                <div class="stat-label">总实例数</div>
              </div>
              <div class="stat-item">
                <div class="stat-value text-success">{{ service.healthyInstances }}</div>
                <div class="stat-label">健康实例</div>
              </div>
              <div class="stat-item">
                <div class="stat-value" :class="getHealthRateClass(service)">
                  {{ service.healthRate?.toFixed(1) }}%
                </div>
                <div class="stat-label">健康率</div>
              </div>
            </div>

            <t-progress
              :percentage="service.healthRate || 0"
              :color="getProgressColor(service.healthRate)"
              :stroke-width="8"
            />
          </t-card>
        </t-col>
      </t-row>

      <t-empty v-if="healthList.length === 0 && !loading" description="暂无服务数据" />
    </t-card>

    <!-- 最近告警 -->
    <t-card title="最近告警" :bordered="false" class="mt-16">
      <t-table
        :data="recentAlerts"
        :columns="alertColumns"
        :loading="alertLoading"
        row-key="id"
        max-height="300"
      >
        <template #severity="{ row }">
          <t-tag :theme="getSeverityTheme(row.severity)">
            {{ row.severity }}
          </t-tag>
        </template>
        <template #status="{ row }">
          <t-tag :theme="row.status === 'SENT' ? 'success' : row.status === 'FAILED' ? 'danger' : 'warning'">
            {{ row.status }}
          </t-tag>
        </template>
        <template #createTime="{ row }">
          {{ formatTime(row.createTime) }}
        </template>
      </t-table>
    </t-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue';
import { MessagePlugin } from 'tdesign-vue-next';
import { RefreshIcon } from 'tdesign-icons-vue-next';
import { getServiceHealthList, getRecentAlertRecords } from '@/api/monitor';
import type { ServiceHealth, AlertRecord } from '@/api/monitor';

const loading = ref(false);
const healthList = ref<ServiceHealth[]>([]);
const alertLoading = ref(false);
const recentAlerts = ref<AlertRecord[]>([]);

let refreshTimer: ReturnType<typeof setInterval> | null = null;

const alertColumns = [
  { colKey: 'serviceName', title: '服务名称', width: 150 },
  { colKey: 'ruleName', title: '规则名称', width: 150 },
  { colKey: 'message', title: '告警消息' },
  { colKey: 'severity', title: '级别', width: 80, cell: 'severity' },
  { colKey: 'status', title: '状态', width: 80, cell: 'status' },
  { colKey: 'createTime', title: '时间', width: 180, cell: 'createTime' },
];

const loadData = async () => {
  loading.value = true;
  try {
    const res = await getServiceHealthList();
    healthList.value = res.data || [];
  } catch (error) {
    MessagePlugin.error('加载服务健康状态失败');
  } finally {
    loading.value = false;
  }
};

const loadAlerts = async () => {
  alertLoading.value = true;
  try {
    const res = await getRecentAlertRecords(10);
    recentAlerts.value = res.data || [];
  } catch (error) {
    // 静默失败
  } finally {
    alertLoading.value = false;
  }
};

const getHealthRateClass = (service: ServiceHealth) => {
  if (service.healthRate >= 90) return 'text-success';
  if (service.healthRate >= 70) return 'text-warning';
  return 'text-danger';
};

const getProgressColor = (rate?: number) => {
  if (!rate) return '#dcdcdc';
  if (rate >= 90) return '#00a870';
  if (rate >= 70) return '#ed7b2f';
  return '#e34d59';
};

const getSeverityTheme = (severity: string) => {
  switch (severity) {
    case 'CRITICAL': return 'danger';
    case 'ERROR': return 'danger';
    case 'WARNING': return 'warning';
    default: return 'primary';
  }
};

const formatTime = (time: string) => {
  if (!time) return '-';
  return new Date(time).toLocaleString('zh-CN');
};

onMounted(() => {
  loadData();
  loadAlerts();
  
  // 每30秒自动刷新
  refreshTimer = setInterval(() => {
    loadData();
    loadAlerts();
  }, 30000);
});

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer);
  }
});
</script>

<style scoped>
.monitor-health-page {
  padding: 16px;
}

.mt-16 {
  margin-top: 16px;
}

.service-card {
  height: 100%;
}

.service-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.service-name {
  font-weight: 600;
  font-size: 16px;
}

.service-stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 16px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
}

.stat-label {
  font-size: 12px;
  color: #666;
  margin-top: 4px;
}

.text-success {
  color: #00a870;
}

.text-warning {
  color: #ed7b2f;
}

.text-danger {
  color: #e34d59;
}
</style>
