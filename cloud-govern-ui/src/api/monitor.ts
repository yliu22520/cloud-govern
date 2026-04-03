import { request } from '@/utils/request';

/**
 * 服务健康状态
 */
export interface ServiceHealth {
  serviceName: string;
  status: string;
  totalInstances: number;
  healthyInstances: number;
  healthRate: number;
}

/**
 * 告警规则
 */
export interface AlertRule {
  id?: number;
  ruleName: string;
  serviceName: string;
  alertType: string;
  condition: string;
  severity: string;
  notifyType: string;
  notifyConfig: string;
  status?: number;
  createTime?: string;
  updateTime?: string;
}

/**
 * 告警记录
 */
export interface AlertRecord {
  id: number;
  ruleId: number;
  ruleName: string;
  serviceName: string;
  alertType: string;
  severity: string;
  message: string;
  status: string;
  errorMsg?: string;
  createTime: string;
  notifyTime?: string;
}

/**
 * 获取所有服务健康状态
 */
export function getServiceHealthList() {
  return request.get('/monitor/health');
}

/**
 * 获取指定服务健康状态
 */
export function getServiceHealth(serviceName: string) {
  return request.get(`/monitor/health/${serviceName}`);
}

/**
 * 获取服务指标
 */
export function getServiceMetrics(serviceName: string, port = 8080) {
  return request.get(`/monitor/metrics/${serviceName}`, { params: { port } });
}

/**
 * 获取服务健康检查详情
 */
export function getHealthDetail(serviceName: string, port = 8080) {
  return request.get(`/monitor/health-detail/${serviceName}`, { params: { port } });
}

/**
 * 获取告警规则列表
 */
export function getAlertRuleList(params: { pageNum: number; pageSize: number; ruleName?: string }) {
  return request.get('/monitor/alert-rule/list', { params });
}

/**
 * 获取所有启用的告警规则
 */
export function getEnabledAlertRules() {
  return request.get('/monitor/alert-rule/enabled');
}

/**
 * 创建告警规则
 */
export function createAlertRule(data: AlertRule) {
  return request.post('/monitor/alert-rule', data);
}

/**
 * 更新告警规则
 */
export function updateAlertRule(data: AlertRule) {
  return request.put('/monitor/alert-rule', data);
}

/**
 * 删除告警规则
 */
export function deleteAlertRule(id: number) {
  return request.delete(`/monitor/alert-rule/${id}`);
}

/**
 * 启用告警规则
 */
export function enableAlertRule(id: number) {
  return request.put(`/monitor/alert-rule/${id}/enable`);
}

/**
 * 禁用告警规则
 */
export function disableAlertRule(id: number) {
  return request.put(`/monitor/alert-rule/${id}/disable`);
}

/**
 * 获取告警记录列表
 */
export function getAlertRecordList(params: { pageNum: number; pageSize: number; serviceName?: string; severity?: string }) {
  return request.get('/monitor/alert-record/list', { params });
}

/**
 * 获取最近的告警记录
 */
export function getRecentAlertRecords(limit = 10) {
  return request.get('/monitor/alert-record/recent', { params: { limit } });
}
