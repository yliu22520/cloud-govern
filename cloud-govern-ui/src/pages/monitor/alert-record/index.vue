<template>
  <div class="alert-record-page">
    <t-card title="告警记录" :bordered="false">
      <!-- 搜索栏 -->
      <t-form :data="searchForm" layout="inline" class="search-form">
        <t-form-item label="服务名称">
          <t-input v-model="searchForm.serviceName" placeholder="请输入服务名称" clearable />
        </t-form-item>
        <t-form-item label="告警级别">
          <t-select v-model="searchForm.severity" placeholder="请选择" clearable>
            <t-option value="INFO" label="INFO" />
            <t-option value="WARNING" label="WARNING" />
            <t-option value="ERROR" label="ERROR" />
            <t-option value="CRITICAL" label="CRITICAL" />
          </t-select>
        </t-form-item>
        <t-form-item>
          <t-button theme="primary" @click="handleSearch">搜索</t-button>
          <t-button theme="default" @click="handleReset">重置</t-button>
        </t-form-item>
      </t-form>

      <!-- 数据表格 -->
      <t-table
        :data="tableData"
        :columns="columns"
        :loading="loading"
        :pagination="pagination"
        row-key="id"
        @page-change="handlePageChange"
      >
        <template #severity="{ row }">
          <t-tag :theme="getSeverityTheme(row.severity)">{{ row.severity }}</t-tag>
        </template>
        <template #status="{ row }">
          <t-tag :theme="row.status === 'SENT' ? 'success' : row.status === 'FAILED' ? 'danger' : 'warning'">
            {{ getStatusText(row.status) }}
          </t-tag>
        </template>
        <template #message="{ row }">
          <t-ellipsis :max-width="300" :tooltip-props="{ placement: 'mouse' }">
            {{ row.message }}
          </t-ellipsis>
        </template>
        <template #createTime="{ row }">
          {{ formatTime(row.createTime) }}
        </template>
        <template #op="{ row }">
          <t-link theme="primary" @click="handleView(row)">详情</t-link>
        </template>
      </t-table>
    </t-card>

    <!-- 详情弹窗 -->
    <t-dialog v-model:visible="detailVisible" header="告警详情" width="600px" :footer="false">
      <t-descriptions :column="1" bordered v-if="currentRecord">
        <t-descriptions-item label="规则名称">{{ currentRecord.ruleName }}</t-descriptions-item>
        <t-descriptions-item label="服务名称">{{ currentRecord.serviceName }}</t-descriptions-item>
        <t-descriptions-item label="告警类型">{{ currentRecord.alertType }}</t-descriptions-item>
        <t-descriptions-item label="告警级别">
          <t-tag :theme="getSeverityTheme(currentRecord.severity)">{{ currentRecord.severity }}</t-tag>
        </t-descriptions-item>
        <t-descriptions-item label="告警消息">{{ currentRecord.message }}</t-descriptions-item>
        <t-descriptions-item label="通知状态">
          <t-tag :theme="currentRecord.status === 'SENT' ? 'success' : currentRecord.status === 'FAILED' ? 'danger' : 'warning'">
            {{ getStatusText(currentRecord.status) }}
          </t-tag>
        </t-descriptions-item>
        <t-descriptions-item label="创建时间">{{ formatTime(currentRecord.createTime) }}</t-descriptions-item>
        <t-descriptions-item label="通知时间" v-if="currentRecord.notifyTime">{{ formatTime(currentRecord.notifyTime) }}</t-descriptions-item>
        <t-descriptions-item label="错误信息" v-if="currentRecord.errorMsg">{{ currentRecord.errorMsg }}</t-descriptions-item>
      </t-descriptions>
    </t-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { MessagePlugin } from 'tdesign-vue-next';
import { getAlertRecordList } from '@/api/monitor';
import type { AlertRecord } from '@/api/monitor';

const loading = ref(false);
const tableData = ref<AlertRecord[]>([]);
const searchForm = reactive({ serviceName: '', severity: '' });
const pagination = reactive({ current: 1, pageSize: 10, total: 0 });

const columns = [
  { colKey: 'serviceName', title: '服务名称', width: 120 },
  { colKey: 'ruleName', title: '规则名称', width: 150 },
  { colKey: 'message', title: '告警消息', cell: 'message' },
  { colKey: 'severity', title: '级别', width: 80, cell: 'severity' },
  { colKey: 'status', title: '状态', width: 80, cell: 'status' },
  { colKey: 'createTime', title: '时间', width: 180, cell: 'createTime' },
  { colKey: 'op', title: '操作', width: 80, cell: 'op', fixed: 'right' },
];

const detailVisible = ref(false);
const currentRecord = ref<AlertRecord | null>(null);

const loadData = async () => {
  loading.value = true;
  try {
    const res = await getAlertRecordList({
      pageNum: pagination.current,
      pageSize: pagination.pageSize,
      serviceName: searchForm.serviceName || undefined,
      severity: searchForm.severity || undefined,
    });
    tableData.value = res.data.list;
    pagination.total = res.data.total;
  } catch (error) {
    MessagePlugin.error('加载数据失败');
  } finally {
    loading.value = false;
  }
};

const handleSearch = () => { pagination.current = 1; loadData(); };
const handleReset = () => { searchForm.serviceName = ''; searchForm.severity = ''; pagination.current = 1; loadData(); };
const handlePageChange = (pageInfo: any) => { pagination.current = pageInfo.current; pagination.pageSize = pageInfo.pageSize; loadData(); };

const handleView = (row: AlertRecord) => {
  currentRecord.value = row;
  detailVisible.value = true;
};

const getSeverityTheme = (severity: string) => {
  switch (severity) {
    case 'CRITICAL': return 'danger';
    case 'ERROR': return 'danger';
    case 'WARNING': return 'warning';
    default: return 'primary';
  }
};

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    PENDING: '待发送',
    SENT: '已发送',
    FAILED: '发送失败',
  };
  return map[status] || status;
};

const formatTime = (time: string) => {
  if (!time) return '-';
  return new Date(time).toLocaleString('zh-CN');
};

onMounted(() => { loadData(); });
</script>

<style scoped>
.alert-record-page { padding: 16px; }
.search-form { margin-bottom: 16px; }
</style>
