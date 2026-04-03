<template>
  <div class="alert-rule-page">
    <t-card title="告警规则管理" :bordered="false">
      <template #actions>
        <t-button theme="primary" @click="handleAdd">
          <template #icon><add-icon /></template>
          新增规则
        </t-button>
      </template>

      <!-- 搜索栏 -->
      <t-form :data="searchForm" layout="inline" class="search-form">
        <t-form-item label="规则名称">
          <t-input v-model="searchForm.ruleName" placeholder="请输入规则名称" clearable />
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
        <template #alertType="{ row }">
          <t-tag variant="light">{{ getAlertTypeText(row.alertType) }}</t-tag>
        </template>
        <template #severity="{ row }">
          <t-tag :theme="getSeverityTheme(row.severity)">{{ row.severity }}</t-tag>
        </template>
        <template #status="{ row }">
          <t-tag :theme="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </t-tag>
        </template>
        <template #condition="{ row }">
          <t-link theme="primary" @click="handleViewCondition(row)">查看</t-link>
        </template>
        <template #op="{ row }">
          <t-space>
            <t-link theme="primary" @click="handleEdit(row)">编辑</t-link>
            <t-link :theme="row.status === 1 ? 'warning' : 'success'" @click="handleToggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </t-link>
            <t-popconfirm content="确定删除该规则吗？" @confirm="handleDelete(row)">
              <t-link theme="danger">删除</t-link>
            </t-popconfirm>
          </t-space>
        </template>
      </t-table>
    </t-card>

    <!-- 编辑弹窗 -->
    <t-dialog
      v-model:visible="dialogVisible"
      :header="dialogTitle"
      width="700px"
      :confirm-btn-props="{ loading: submitLoading }"
      @confirm="handleSubmit"
    >
      <t-form ref="formRef" :data="formData" :rules="rules" label-width="100px">
        <t-form-item label="规则名称" name="ruleName">
          <t-input v-model="formData.ruleName" placeholder="请输入规则名称" />
        </t-form-item>
        <t-form-item label="服务名称" name="serviceName">
          <t-input v-model="formData.serviceName" placeholder="请输入服务名称" />
        </t-form-item>
        <t-form-item label="告警类型" name="alertType">
          <t-select v-model="formData.alertType" placeholder="请选择告警类型">
            <t-option value="HEALTH" label="健康检查" />
            <t-option value="INSTANCE_COUNT" label="实例数量" />
            <t-option value="HEALTH_RATE" label="健康率" />
          </t-select>
        </t-form-item>
        <t-form-item label="告警条件" name="condition">
          <t-textarea v-model="formData.condition" :rows="3" placeholder='如：{"minInstances": 2} 或 {"minRate": 80}' />
        </t-form-item>
        <t-form-item label="告警级别" name="severity">
          <t-select v-model="formData.severity" placeholder="请选择告警级别">
            <t-option value="INFO" label="INFO" />
            <t-option value="WARNING" label="WARNING" />
            <t-option value="ERROR" label="ERROR" />
            <t-option value="CRITICAL" label="CRITICAL" />
          </t-select>
        </t-form-item>
        <t-form-item label="通知方式" name="notifyType">
          <t-select v-model="formData.notifyType" placeholder="请选择通知方式">
            <t-option value="WEBHOOK" label="Webhook" />
            <t-option value="EMAIL" label="邮件" />
            <t-option value="SMS" label="短信" />
          </t-select>
        </t-form-item>
        <t-form-item label="通知配置" name="notifyConfig">
          <t-textarea v-model="formData.notifyConfig" :rows="3" placeholder='如：{"url": "https://example.com/webhook"}' />
        </t-form-item>
        <t-form-item label="状态" name="status">
          <t-radio-group v-model="formData.status">
            <t-radio :value="1">启用</t-radio>
            <t-radio :value="0">禁用</t-radio>
          </t-radio-group>
        </t-form-item>
      </t-form>
    </t-dialog>

    <!-- 条件查看弹窗 -->
    <t-dialog v-model:visible="conditionVisible" header="告警条件" width="500px" :footer="false">
      <pre class="condition-content">{{ currentCondition }}</pre>
    </t-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { MessagePlugin } from 'tdesign-vue-next';
import { AddIcon } from 'tdesign-icons-vue-next';
import {
  getAlertRuleList,
  createAlertRule,
  updateAlertRule,
  deleteAlertRule,
  enableAlertRule,
  disableAlertRule,
} from '@/api/monitor';
import type { AlertRule } from '@/api/monitor';

const loading = ref(false);
const tableData = ref<AlertRule[]>([]);
const searchForm = reactive({ ruleName: '' });
const pagination = reactive({ current: 1, pageSize: 10, total: 0 });

const columns = [
  { colKey: 'ruleName', title: '规则名称', width: 150 },
  { colKey: 'serviceName', title: '服务名称', width: 150 },
  { colKey: 'alertType', title: '告警类型', width: 100, cell: 'alertType' },
  { colKey: 'condition', title: '条件', width: 80, cell: 'condition' },
  { colKey: 'severity', title: '级别', width: 80, cell: 'severity' },
  { colKey: 'notifyType', title: '通知方式', width: 100 },
  { colKey: 'status', title: '状态', width: 80, cell: 'status' },
  { colKey: 'op', title: '操作', width: 180, cell: 'op', fixed: 'right' },
];

const dialogVisible = ref(false);
const dialogTitle = ref('新增告警规则');
const submitLoading = ref(false);
const formRef = ref();
const formData = reactive<AlertRule>({
  ruleName: '',
  serviceName: '',
  alertType: 'HEALTH',
  condition: '',
  severity: 'WARNING',
  notifyType: 'WEBHOOK',
  notifyConfig: '',
  status: 1,
});

const rules = {
  ruleName: [{ required: true, message: '请输入规则名称', type: 'error' }],
  serviceName: [{ required: true, message: '请输入服务名称', type: 'error' }],
  alertType: [{ required: true, message: '请选择告警类型', type: 'error' }],
  severity: [{ required: true, message: '请选择告警级别', type: 'error' }],
};

const conditionVisible = ref(false);
const currentCondition = ref('');

const loadData = async () => {
  loading.value = true;
  try {
    const res = await getAlertRuleList({
      pageNum: pagination.current,
      pageSize: pagination.pageSize,
      ruleName: searchForm.ruleName || undefined,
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
const handleReset = () => { searchForm.ruleName = ''; pagination.current = 1; loadData(); };
const handlePageChange = (pageInfo: any) => { pagination.current = pageInfo.current; pagination.pageSize = pageInfo.pageSize; loadData(); };

const handleAdd = () => {
  dialogTitle.value = '新增告警规则';
  Object.assign(formData, {
    id: undefined,
    ruleName: '',
    serviceName: '',
    alertType: 'HEALTH',
    condition: '',
    severity: 'WARNING',
    notifyType: 'WEBHOOK',
    notifyConfig: '',
    status: 1,
  });
  dialogVisible.value = true;
};

const handleEdit = (row: AlertRule) => {
  dialogTitle.value = '编辑告警规则';
  Object.assign(formData, { ...row });
  dialogVisible.value = true;
};

const handleSubmit = async () => {
  const valid = await formRef.value?.validate();
  if (!valid) return;
  submitLoading.value = true;
  try {
    if (formData.id) {
      await updateAlertRule(formData);
      MessagePlugin.success('更新成功');
    } else {
      await createAlertRule(formData);
      MessagePlugin.success('创建成功');
    }
    dialogVisible.value = false;
    loadData();
  } catch (error) {
    MessagePlugin.error('操作失败');
  } finally {
    submitLoading.value = false;
  }
};

const handleDelete = async (row: AlertRule) => {
  try {
    await deleteAlertRule(row.id!);
    MessagePlugin.success('删除成功');
    loadData();
  } catch (error) {
    MessagePlugin.error('删除失败');
  }
};

const handleToggleStatus = async (row: AlertRule) => {
  try {
    if (row.status === 1) {
      await disableAlertRule(row.id!);
      MessagePlugin.success('已禁用');
    } else {
      await enableAlertRule(row.id!);
      MessagePlugin.success('已启用');
    }
    loadData();
  } catch (error) {
    MessagePlugin.error('操作失败');
  }
};

const handleViewCondition = (row: AlertRule) => {
  currentCondition.value = row.condition || '{}';
  conditionVisible.value = true;
};

const getAlertTypeText = (type: string) => {
  const map: Record<string, string> = {
    HEALTH: '健康检查',
    INSTANCE_COUNT: '实例数量',
    HEALTH_RATE: '健康率',
  };
  return map[type] || type;
};

const getSeverityTheme = (severity: string) => {
  switch (severity) {
    case 'CRITICAL': return 'danger';
    case 'ERROR': return 'danger';
    case 'WARNING': return 'warning';
    default: return 'primary';
  }
};

onMounted(() => { loadData(); });
</script>

<style scoped>
.alert-rule-page { padding: 16px; }
.search-form { margin-bottom: 16px; }
.condition-content { max-height: 300px; overflow: auto; background: #f5f5f5; padding: 16px; border-radius: 4px; }
</style>
