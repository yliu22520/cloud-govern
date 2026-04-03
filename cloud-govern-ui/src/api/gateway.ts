import { request } from '@/utils/request';

/**
 * 网关路由信息
 */
export interface GatewayRoute {
  id?: string;
  routeName: string;
  uri: string;
  predicates?: Array<{ name: string; args: Record<string, string> }>;
  filters?: Array<{ name: string; args: Record<string, string> }>;
  metadata?: Record<string, any>;
  sortOrder?: number;
  status?: number;
  createTime?: string;
  updateTime?: string;
}

/**
 * 获取路由列表
 */
export function getRouteList(params: { pageNum: number; pageSize: number; routeName?: string }) {
  return request.get('/system/gateway-route/list', { params });
}

/**
 * 获取所有启用的路由
 */
export function getEnabledRoutes() {
  return request.get('/system/gateway-route/enabled');
}

/**
 * 获取路由详情
 */
export function getRouteById(id: string) {
  return request.get(`/system/gateway-route/${id}`);
}

/**
 * 创建路由
 */
export function createRoute(data: GatewayRoute) {
  return request.post('/system/gateway-route', data);
}

/**
 * 更新路由
 */
export function updateRoute(data: GatewayRoute) {
  return request.put('/system/gateway-route', data);
}

/**
 * 删除路由
 */
export function deleteRoute(id: string) {
  return request.delete(`/system/gateway-route/${id}`);
}

/**
 * 启用路由
 */
export function enableRoute(id: string) {
  return request.put(`/system/gateway-route/${id}/enable`);
}

/**
 * 禁用路由
 */
export function disableRoute(id: string) {
  return request.put(`/system/gateway-route/${id}/disable`);
}
