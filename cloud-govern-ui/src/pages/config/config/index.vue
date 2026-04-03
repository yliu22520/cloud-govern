<template>
  <div class="config-page">
    <t-card title="配置管理" :bordered="false">
      <template #actions>
        <t-button theme="primary" @click="handleAdd">
          <template #icon><add-icon /></template>
          新增配置
        </t-button>
      </template>

      <!-- 搜索栏 -->
      <t-form :data="searchForm" layout="inline" class="search-form">
        <t-form-item label="Data ID">
          <t-input v-model="searchForm.dataId" placeholder="请输入Data ID" clearable />
        </t-form-item>
        <t-form-item label="Group">
          <t-input v-model="searchForm.group" placeholder="请输入Group" clearable />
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
        <template #content="{ row }">
          <t-link theme="primary" @click="handleViewContent(row)">查看</t-link>
        </template>
        <template #op="{ row }">
          <t-space>
            <t-link theme="primary" @click="handleEdit(row)">编辑</t-link>
            <t-link theme="primary" @click="handleHistory(row)">历史</t-link>
            <t-popconfirm content="确定删除该配置吗？" @confirm="handleDelete(row)">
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
        <t-form-item label="Data ID" name="dataId">
          <t-input v-model="formData.dataId" placeholder="请输入Data ID" :disabled="!!formData.id" />
        </t-form-item>
        <t-form-item label="Group" name="group">
          <t-input v-model="formData.group" placeholder="请输入Group" :disabled="!!formData.id" />
        </t-form-item>
        <t-form-item label="配置类型" name="type">
          <t-select v-model="formData.type" placeholder="请选择配置类型">
            <t-option value="yaml" label="YAML" />
            <t-option value="properties" label="Properties" />
            <t-option value="json" label="JSON" />
            <t-option value="xml" label="XML" />
            <t-option value="text" label="Text" />
          </t-select>
        </t-form-item>
        <t-form-item label="配置内容" name="content">
          <t-textarea v-model="formData.content" :rows="12" placeholder="请输入配置内容" />
        </t-form-item>
      </t-form>
    </t-dialog>

    <!-- 内容查看弹窗 -->
    <t-dialog v-model:visible="contentVisible" header="配置内容" width="700px" :footer="false">
      <pre class="config-content">{{ currentContent }}</pre>
    </t-dialog>

    <!-- 历史记录弹窗 -->
    <t-dialog v-model:visible="historyVisible" header="配置历史" width="900px" :footer="false">
      <t-table :data="historyData" :columns="historyColumns" :loading="historyLoading" row-key="id">
        <template #op="{ row }">
          <t-link theme="primary" @click="handleRollback(row)">回滚</t-link>
        </template>
      </t-table>
    </t-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { MessagePlugin } from 'tdesign-vue-next';
import { AddIcon } from 'tdesign-icons-vue-next';
import {
  getConfigList,
  publishConfig,
  deleteConfig,
  getConfigHistory,
  rollbackConfig,
} from '@/api/config';
import type { Config, ConfigHistory } from '@/api/config';

const loading = ref(false);
const tableData = ref<Config[]>([]);
const searchForm = reactive({ dataId: '', group: '' });
const pagination = reactive({ current: 1, pageSize: 10, total: 0 });

const columns = [
  { colKey: 'dataId', title: 'Data ID', width: 200 },
  { colKey: 'group', title: 'Group', width: 150 },
  { colKey: 'type', title: '类型', width: 100 },
  { colKey: 'content', title: '内容', cell: 'content', width: 80 },
  { colKey: 'op', title: '操作', cell: 'op', width: 180, fixed: 'right' },
];

const dialogVisible = ref(false);
const dialogTitle = ref('新增配置');
const submitLoading = ref(false);
const formRef = ref();
const formData = reactive<Config>({ dataId: '', group: '', content: '', type: 'yaml' });

const rules = {
  dataId: [{ required: true, message: '请输入Data ID', type: 'error' }],
  group: [{ required: true, message: '请输入Group', type: 'error' }],
  content: [{ required: true, message: '请输入配置内容', type: 'error' }],
};

const contentVisible = ref(false);
const currentContent = ref('');

const historyVisible = ref(false);
const historyLoading = ref(false);
const historyData = ref<ConfigHistory[]>([]);
const historyColumns = [
  { colKey: 'id', title: 'ID', width: 80 },
  { colKey: 'opType', title: '操作类型', width: 100 },
  { colKey: 'createdTime', title: '创建时间', width: 180 },
  { colKey: 'op', title: '操作', cell: 'op', width: 80 },
];

let currentHistoryConfig: Config | null = null;

const loadData = async () => {
  loading.value = true;
  try {
    const res = await getConfigList({
      pageNo: pagination.current,
      pageSize: pagination.pageSize,
      dataId: searchForm.dataId || undefined,
      group: searchForm.group || undefined,
    });
    tableData.value = res.data.pageItems;
    pagination.total = res.data.totalCount;
  } catch (error) {
    MessagePlugin.error('加载数据失败');
  } finally {
    loading.value = false;
  }
};

const handleSearch = () => { pagination.current = 1; loadData(); };
const handleReset = () => { searchForm.dataId = ''; searchForm.group = ''; pagination.current = 1; loadData(); };
const handlePageChange = (pageInfo: any) => { pagination.current = pageInfo.current; pagination.pageSize = pageInfo.pageSize; loadData(); };

const handleAdd = () => {
  dialogTitle.value = '新增配置';
  Object.assign(formData, { id: undefined, dataId: '', group: '', content: '', type: 'yaml' });
  dialogVisible.value = true;
};

const handleEdit = (row: Config) => {
  dialogTitle.value = '编辑配置';
  Object.assign(formData, { ...row });
  dialogVisible.value = true;
};

const handleSubmit = async () => {
  const valid = await formRef.value?.validate();
  if (!valid) return;
  submitLoading.value = true;
  try {
    await publishConfig(formData);
    MessagePlugin.success('保存成功');
    dialogVisible.value = false;
    loadData();
  } catch (error) {
    MessagePlugin.error('操作失败');
  } finally {
    submitLoading.value = false;
  }
};

const handleDelete = async (row: Config) => {
  try {
    await deleteConfig(row.dataId, row.group, row.tenant);
    MessagePlugin.success('删除成功');
    loadData();
  } catch (error) {
    MessagePlugin.error('删除失败');
  }
};

const handleViewContent = (row: Config) => {
  currentContent.value = row.content || '';
  contentVisible.value = true;
};

const handleHistory = async (row: Config) => {
  currentHistoryConfig = row;
  historyVisible.value = true;
  historyLoading.value = true;
  try {
    const res = await getConfigHistory(row.dataId, row.group, row.tenant);
    historyData.value = res.data;
  } catch (error) {
    MessagePlugin.error('加载历史失败');
  } finally {
    historyLoading.value = false;
  }
};

const handleRollback = async (row: ConfigHistory) => {
  try {
    await rollbackConfig(row.dataId, row.group, row.tenant || '', row.id);
    MessagePlugin.success('回滚成功');
    historyVisible.value = false;
    loadData();
  } catch (error) {
    MessagePlugin.error('回滚失败');
  }
};

onMounted(() => { loadData(); });
</script>

<style scoped>
.config-page { padding: 16px; }
.search-form { margin-bottom: 16px; }
.config-content { max-height: 400px; overflow: auto; background: #f5f5f5; padding: 16px; border-radius: 4px; }
</style>
