import { http } from '@/utils/request';

// 服务信息
export interface Service {
  name: string;
  groupName: string;
  clusterCount?: number;
  healthyInstanceCount?: number;
  totalInstanceCount?: number;
  triggerProtectThreshold?: boolean;
  protectThreshold?: number;
  metadata?: string;
}

// 服务列表结果
export interface ServiceListResult {
  count: number;
  services: Service[];
}

// 服务查询参数
export interface ServiceQuery {
  pageNo?: number;
  pageSize?: number;
  serviceNamePattern?: string;
  groupNamePattern?: string;
}

// 实例信息
export interface Instance {
  instanceId: string;
  ip: string;
  port: number;
  weight: number;
  healthy: boolean;
  enabled: boolean;
  marked: boolean;
  clusterName: string;
  serviceName: string;
  metadata: Record<string, string>;
  lastBeat: number;
  registerTime: number;
}

// 实例列表结果
export interface InstanceListResult {
  name: string;
  groupName: string;
  clusters: string;
  cacheMillis: number;
  hosts: Instance[];
  checksum: string;
  lastRefTime: number;
}

// 实例查询参数
export interface InstanceQuery {
  serviceName: string;
  groupName?: string;
  clusters?: string;
  healthyOnly?: boolean;
}

// 实例更新参数
export interface InstanceUpdateData {
  serviceName: string;
  groupName?: string;
  ip: string;
  port: number;
  clusterName?: string;
  weight?: number;
  enabled?: boolean;
  metadata?: string;
}

// 获取服务列表
export function getServiceList(params: ServiceQuery): Promise<ServiceListResult> {
  return http.get<ServiceListResult>('/registry/service/list', { params });
}

// 获取服务详情
export function getServiceDetail(serviceName: string, groupName?: string): Promise<Service> {
  return http.get<Service>(`/registry/service/${serviceName}`, {
    params: { groupName: groupName || 'DEFAULT_GROUP' }
  });
}

// 获取实例列表
export function getInstanceList(params: InstanceQuery): Promise<InstanceListResult> {
  return http.get<InstanceListResult>('/registry/instance/list', { params });
}

// 获取实例详情
export function getInstanceDetail(params: {
  serviceName: string;
  groupName?: string;
  ip: string;
  port: number;
  cluster?: string;
}): Promise<Instance> {
  return http.get<Instance>('/registry/instance/detail', { params });
}

// 更新实例
export function updateInstance(data: InstanceUpdateData): Promise<void> {
  return http.put<void>('/registry/instance', data);
}

// 上线实例
export function onlineInstance(params: {
  serviceName: string;
  groupName?: string;
  ip: string;
  port: number;
  cluster?: string;
}): Promise<void> {
  return http.post<void>('/registry/instance/online', null, { params });
}

// 下线实例
export function offlineInstance(params: {
  serviceName: string;
  groupName?: string;
  ip: string;
  port: number;
  cluster?: string;
}): Promise<void> {
  return http.post<void>('/registry/instance/offline', null, { params });
}

// 修改实例权重
export function updateInstanceWeight(params: {
  serviceName: string;
  groupName?: string;
  ip: string;
  port: number;
  cluster?: string;
  weight: number;
}): Promise<void> {
  return http.put<void>('/registry/instance/weight', null, { params });
}
