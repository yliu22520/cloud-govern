import { request } from '@/utils/request';

/**
 * 配置信息
 */
export interface Config {
  id?: string;
  dataId: string;
  group: string;
  content?: string;
  type?: string;
  tenant?: string;
  md5?: string;
}

/**
 * 配置历史
 */
export interface ConfigHistory {
  id: string;
  dataId: string;
  group: string;
  tenant?: string;
  content?: string;
  type?: string;
  md5?: string;
  opType?: string;
  createdTime?: string;
  lastModifiedTime?: string;
}

/**
 * 获取配置列表
 */
export function getConfigList(params: { pageNo: number; pageSize: number; dataId?: string; group?: string; tenant?: string }) {
  return request.get('/config/config/list', { params });
}

/**
 * 获取配置详情
 */
export function getConfigDetail(dataId: string, group: string, tenant?: string) {
  return request.get('/config/config/detail', { params: { dataId, group, tenant } });
}

/**
 * 发布配置
 */
export function publishConfig(data: Config) {
  return request.post('/config/config', data);
}

/**
 * 删除配置
 */
export function deleteConfig(dataId: string, group: string, tenant?: string) {
  return request.delete('/config/config', { params: { dataId, group, tenant } });
}

/**
 * 获取配置历史
 */
export function getConfigHistory(dataId: string, group: string, tenant?: string, pageNo = 1, pageSize = 10) {
  return request.get('/config/config/history', { params: { dataId, group, tenant, pageNo, pageSize } });
}

/**
 * 回滚配置
 */
export function rollbackConfig(dataId: string, group: string, tenant: string, nid: string) {
  return request.post('/config/config/rollback', null, { params: { dataId, group, tenant, nid } });
}

/**
 * 获取命名空间列表
 */
export function getNamespaceList() {
  return request.get('/config/namespace/list');
}

/**
 * 创建命名空间
 */
export function createNamespace(data: { namespaceId: string; namespaceName: string; namespaceDesc?: string }) {
  return request.post('/config/namespace', data);
}

/**
 * 删除命名空间
 */
export function deleteNamespace(namespaceId: string) {
  return request.delete(`/config/namespace/${namespaceId}`);
}
