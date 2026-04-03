<template>
  <div class="gateway-route-page">
    <t-card title="网关路由管理" :bordered="false">
      <!-- 操作栏 -->
      <template #actions>
        <t-button theme="primary" @click="handleAdd">
          <template #icon><add-icon /></template>
          新增路由
        </t-button>
      </template>

      <!-- 搜索栏 -->
      <t-form :data="searchForm" layout="inline" class="search-form">
        <t-form-item label="路由名称">
          <t-input v-model="searchForm.routeName" placeholder="请输入路由名称" clearable />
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
        <template #status="{ row }">
          <t-tag :theme="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </t-tag>
        </template>
        <template #predicates="{ row }">
          <t-tag v-for="p in row.predicates" :key="p.name" variant="light">
            {{ p.name }}
          </t-tag>
        </template>
        <template #filters="{ row }">
          <t-tag v-for="f in row.filters" :key="f.name" variant="light" theme="primary">
            {{ f.name }}
          </t-tag>
        </template>
        <template #op="{ row }">
          <t-space>
            <t-link theme="primary" @click="handleEdit(row)">编辑</t-link>
            <t-link :theme="row.status === 1 ? 'warning' : 'success'" @click="handleToggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </t-link>
            <t-popconfirm content="确定删除该路由吗？" @confirm="handleDelete(row)">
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
        <t-form-item label="路由名称" name="routeName">
          <t-input v-model="formData.routeName" placeholder="请输入路由名称" />
        </t-form-item>
        <t-form-item label="路由URI" name="uri">
          <t-input v-model="formData.uri" placeholder="如：lb://cloud-govern-system" />
        </t-form-item>
        <t-form-item label="排序" name="sortOrder">
          <t-input-number v-model="formData.sortOrder" :min="0" />
        </t-form-item>
        <t-form-item label="状态" name="status">
          <t-radio-group v-model="formData.status">
            <t-radio :value="1">启用</t-radio>
            <t-radio :value="0">禁用</t-radio>
          </t-radio-group>
        </t-form-item>
        <t-form-item label="谓词配置">
          <div class="config-list">
            <div v-for="(p, index) in formData.predicates" :key="index" class="config-item">
              <t-input v-model="p.name" placeholder="谓词名称，如：Path" class="config-name" />
              <t-input v-model="p.args._genkey_0" placeholder="参数值，如：/api/system/**" class="config-args" />
              <t-button theme="danger" variant="text" @click="removePredicate(index)">删除</t-button>
            </div>
            <t-button theme="dashed" @click="addPredicate">+ 添加谓词</t-button>
          </div>
        </t-form-item>
        <t-form-item label="过滤器配置">
          <div class="config-list">
            <div v-for="(f, index) in formData.filters" :key="index" class="config-item">
              <t-input v-model="f.name" placeholder="过滤器名称，如：StripPrefix" class="config-name" />
              <t-input v-model="f.args._genkey_0" placeholder="参数值，如：1" class="config-args" />
              <t-button theme="danger" variant="text" @click="removeFilter(index)">删除</t-button>
            </div>
            <t-button theme="dashed" @click="addFilter">+ 添加过滤器</t-button>
          </div>
        </t-form-item>
      </t-form>
    </t-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { MessagePlugin } from 'tdesign-vue-next';
import { AddIcon } from 'tdesign-icons-vue-next';
import {
  getRouteList,
  createRoute,
  updateRoute,
  deleteRoute,
  enableRoute,
  disableRoute,
} from '@/api/gateway';
import type { GatewayRoute } from '@/api/gateway';

const loading = ref(false);
const tableData = ref<GatewayRoute[]>([]);
const searchForm = reactive({ routeName: '' });
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
});

const columns = [
  { colKey: 'routeName', title: '路由名称', width: 150 },
  { colKey: 'uri', title: 'URI', width: 200 },
  { colKey: 'predicates', title: '谓词', cell: 'predicates' },
  { colKey: 'filters', title: '过滤器', cell: 'filters' },
  { colKey: 'sortOrder', title: '排序', width: 80 },
  { colKey: 'status', title: '状态', width: 80, cell: 'status' },
  { colKey: 'op', title: '操作', width: 180, cell: 'op', fixed: 'right' },
];

const dialogVisible = ref(false);
const dialogTitle = ref('新增路由');
const submitLoading = ref(false);
const formRef = ref();
const formData = reactive<GatewayRoute & { predicates: any[]; filters: any[] }>({
  routeName: '',
  uri: '',
  predicates: [],
  filters: [],
  sortOrder: 0,
  status: 1,
});

const rules = {
  routeName: [{ required: true, message: '请输入路由名称', type: 'error' }],
  uri: [{ required: true, message: '请输入路由URI', type: 'error' }],
};

const loadData = async () => {
  loading.value = true;
  try {
    const res = await getRouteList({
      pageNum: pagination.current,
      pageSize: pagination.pageSize,
      routeName: searchForm.routeName || undefined,
    });
    tableData.value = res.data.list;
    pagination.total = res.data.total;
  } catch (error) {
    MessagePlugin.error('加载数据失败');
  } finally {
    loading.value = false;
  }
};

const handleSearch = () => {
  pagination.current = 1;
  loadData();
};

const handleReset = () => {
  searchForm.routeName = '';
  pagination.current = 1;
  loadData();
};

const handlePageChange = (pageInfo: any) => {
  pagination.current = pageInfo.current;
  pagination.pageSize = pageInfo.pageSize;
  loadData();
};

const handleAdd = () => {
  dialogTitle.value = '新增路由';
  Object.assign(formData, {
    id: undefined,
    routeName: '',
    uri: '',
    predicates: [],
    filters: [],
    sortOrder: 0,
    status: 1,
  });
  dialogVisible.value = true;
};

const handleEdit = (row: GatewayRoute) => {
  dialogTitle.value = '编辑路由';
  Object.assign(formData, {
    ...row,
    predicates: row.predicates || [],
    filters: row.filters || [],
  });
  dialogVisible.value = true;
};

const handleSubmit = async () => {
  const valid = await formRef.value?.validate();
  if (!valid) return;

  submitLoading.value = true;
  try {
    if (formData.id) {
      await updateRoute(formData);
      MessagePlugin.success('更新成功');
    } else {
      await createRoute(formData);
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

const handleDelete = async (row: GatewayRoute) => {
  try {
    await deleteRoute(row.id!);
    MessagePlugin.success('删除成功');
    loadData();
  } catch (error) {
    MessagePlugin.error('删除失败');
  }
};

const handleToggleStatus = async (row: GatewayRoute) => {
  try {
    if (row.status === 1) {
      await disableRoute(row.id!);
      MessagePlugin.success('已禁用');
    } else {
      await enableRoute(row.id!);
      MessagePlugin.success('已启用');
    }
    loadData();
  } catch (error) {
    MessagePlugin.error('操作失败');
  }
};

const addPredicate = () => {
  formData.predicates.push({ name: '', args: { _genkey_0: '' } });
};

const removePredicate = (index: number) => {
  formData.predicates.splice(index, 1);
};

const addFilter = () => {
  formData.filters.push({ name: '', args: { _genkey_0: '' } });
};

const removeFilter = (index: number) => {
  formData.filters.splice(index, 1);
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.gateway-route-page {
  padding: 16px;
}

.search-form {
  margin-bottom: 16px;
}

.config-list {
  width: 100%;
}

.config-item {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.config-name {
  width: 150px;
}

.config-args {
  flex: 1;
}
</style>
