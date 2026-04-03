package com.cloud.govern.registry.client;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

/**
 * Nacos Open API 客户端
 * 
 * @author cloud-govern
 */
@Slf4j
@Component
public class NacosApiClient {

    @Value("${nacos.server-addr:localhost:8848}")
    private String serverAddr;

    @Value("${nacos.namespace:}")
    private String namespace;

    @Value("${nacos.username:nacos}")
    private String username;

    @Value("${nacos.password:nacos}")
    private String password;

    private String accessToken;
    private long tokenExpireTime;

    private String getBaseUrl() {
        return "http://" + serverAddr + "/nacos/v1";
    }

    /**
     * 登录获取 AccessToken
     */
    @PostConstruct
    public void login() {
        try {
            String url = "http://" + serverAddr + "/nacos/v1/auth/login";
            Map<String, Object> params = new HashMap<>();
            params.put("username", username);
            params.put("password", password);
            
            HttpResponse response = HttpRequest.post(url)
                    .form(params)
                    .execute();
            
            if (response.isOk()) {
                JSONObject result = JSONUtil.parseObj(response.body());
                this.accessToken = result.getStr("accessToken");
                this.tokenExpireTime = System.currentTimeMillis() + 3600 * 1000L; // 1小时过期
                log.info("Nacos 登录成功");
            } else {
                log.error("Nacos 登录失败: {}", response.body());
            }
        } catch (Exception e) {
            log.error("Nacos 登录异常", e);
        }
    }

    /**
     * 确保 Token 有效
     */
    private void ensureToken() {
        if (accessToken == null || System.currentTimeMillis() > tokenExpireTime - 60000) {
            login();
        }
    }

    /**
     * 获取服务列表
     *
     * @param pageNo   页码
     * @param pageSize 每页大小
     * @param serviceNamePattern 服务名模式（可选）
     * @param groupNamePattern 分组名模式（可选）
     * @return 服务列表
     */
    public JSONObject getServiceList(int pageNo, int pageSize, String serviceNamePattern, String groupNamePattern) {
        ensureToken();
        String url = getBaseUrl() + "/ns/service/list";
        
        Map<String, Object> params = new HashMap<>();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        if (StrUtil.isNotBlank(namespace)) {
            params.put("namespaceId", namespace);
        }
        if (StrUtil.isNotBlank(serviceNamePattern)) {
            params.put("serviceNameParam", serviceNamePattern);
        }
        if (StrUtil.isNotBlank(groupNamePattern)) {
            params.put("groupNameParam", groupNamePattern);
        }
        if (StrUtil.isNotBlank(accessToken)) {
            params.put("accessToken", accessToken);
        }
        
        HttpResponse response = HttpRequest.get(url)
                .form(params)
                .execute();
        
        if (response.isOk()) {
            return JSONUtil.parseObj(response.body());
        }
        log.error("获取服务列表失败: {}", response.body());
        return new JSONObject();
    }

    /**
     * 获取服务详情
     *
     * @param serviceName 服务名
     * @param groupName   分组名
     * @return 服务详情
     */
    public JSONObject getServiceDetail(String serviceName, String groupName) {
        ensureToken();
        String url = getBaseUrl() + "/ns/service";
        
        Map<String, Object> params = new HashMap<>();
        params.put("serviceName", serviceName);
        params.put("groupName", groupName);
        if (StrUtil.isNotBlank(namespace)) {
            params.put("namespaceId", namespace);
        }
        if (StrUtil.isNotBlank(accessToken)) {
            params.put("accessToken", accessToken);
        }
        
        HttpResponse response = HttpRequest.get(url)
                .form(params)
                .execute();
        
        if (response.isOk()) {
            return JSONUtil.parseObj(response.body());
        }
        log.error("获取服务详情失败: {}", response.body());
        return new JSONObject();
    }

    /**
     * 获取实例列表
     *
     * @param serviceName 服务名
     * @param groupName   分组名
     * @param clusters    集群（可选）
     * @param healthyOnly 是否只返回健康实例
     * @return 实例列表
     */
    public JSONObject getInstanceList(String serviceName, String groupName, String clusters, boolean healthyOnly) {
        ensureToken();
        String url = getBaseUrl() + "/ns/instance/list";
        
        Map<String, Object> params = new HashMap<>();
        params.put("serviceName", serviceName);
        params.put("groupName", groupName);
        if (StrUtil.isNotBlank(namespace)) {
            params.put("namespaceId", namespace);
        }
        if (StrUtil.isNotBlank(clusters)) {
            params.put("clusters", clusters);
        }
        params.put("healthyOnly", healthyOnly);
        if (StrUtil.isNotBlank(accessToken)) {
            params.put("accessToken", accessToken);
        }
        
        HttpResponse response = HttpRequest.get(url)
                .form(params)
                .execute();
        
        if (response.isOk()) {
            return JSONUtil.parseObj(response.body());
        }
        log.error("获取实例列表失败: {}", response.body());
        return new JSONObject();
    }

    /**
     * 获取实例详情
     *
     * @param serviceName 服务名
     * @param groupName   分组名
     * @param ip         实例IP
     * @param port       实例端口
     * @param cluster    集群名
     * @return 实例详情
     */
    public JSONObject getInstanceDetail(String serviceName, String groupName, String ip, int port, String cluster) {
        ensureToken();
        String url = getBaseUrl() + "/ns/instance";
        
        Map<String, Object> params = new HashMap<>();
        params.put("serviceName", serviceName);
        params.put("groupName", groupName);
        params.put("ip", ip);
        params.put("port", port);
        if (StrUtil.isNotBlank(namespace)) {
            params.put("namespaceId", namespace);
        }
        if (StrUtil.isNotBlank(cluster)) {
            params.put("cluster", cluster);
        }
        if (StrUtil.isNotBlank(accessToken)) {
            params.put("accessToken", accessToken);
        }
        
        HttpResponse response = HttpRequest.get(url)
                .form(params)
                .execute();
        
        if (response.isOk()) {
            return JSONUtil.parseObj(response.body());
        }
        log.error("获取实例详情失败: {}", response.body());
        return new JSONObject();
    }

    /**
     * 更新实例
     *
     * @param serviceName 服务名
     * @param groupName   分组名
     * @param ip         实例IP
     * @param port       实例端口
     * @param cluster    集群名
     * @param weight     权重
     * @param enabled    是否启用
     * @param healthy    是否健康
     * @param metadata   元数据
     * @return 是否成功
     */
    public boolean updateInstance(String serviceName, String groupName, String ip, int port, 
                                  String cluster, Double weight, Boolean enabled, Boolean healthy, 
                                  String metadata) {
        ensureToken();
        String url = getBaseUrl() + "/ns/instance";
        
        Map<String, Object> params = new HashMap<>();
        params.put("serviceName", serviceName);
        params.put("groupName", groupName);
        params.put("ip", ip);
        params.put("port", port);
        if (StrUtil.isNotBlank(namespace)) {
            params.put("namespaceId", namespace);
        }
        if (StrUtil.isNotBlank(cluster)) {
            params.put("clusterName", cluster);
        }
        if (weight != null) {
            params.put("weight", weight);
        }
        if (enabled != null) {
            params.put("enabled", enabled);
        }
        if (healthy != null) {
            params.put("healthy", healthy);
        }
        if (StrUtil.isNotBlank(metadata)) {
            params.put("metadata", metadata);
        }
        if (StrUtil.isNotBlank(accessToken)) {
            params.put("accessToken", accessToken);
        }
        
        HttpResponse response = HttpRequest.put(url)
                .form(params)
                .execute();
        
        if (response.isOk()) {
            return "ok".equalsIgnoreCase(response.body());
        }
        log.error("更新实例失败: {}", response.body());
        return false;
    }

    /**
     * 下线实例
     *
     * @param serviceName 服务名
     * @param groupName   分组名
     * @param ip         实例IP
     * @param port       实例端口
     * @param cluster    集群名
     * @return 是否成功
     */
    public boolean offlineInstance(String serviceName, String groupName, String ip, int port, String cluster) {
        ensureToken();
        String url = getBaseUrl() + "/ns/instance/beat";
        
        Map<String, Object> params = new HashMap<>();
        params.put("serviceName", serviceName);
        params.put("groupName", groupName);
        params.put("ip", ip);
        params.put("port", port);
        params.put("beat", "");
        params.put("enabled", false);
        if (StrUtil.isNotBlank(namespace)) {
            params.put("namespaceId", namespace);
        }
        if (StrUtil.isNotBlank(cluster)) {
            params.put("clusterName", cluster);
        }
        if (StrUtil.isNotBlank(accessToken)) {
            params.put("accessToken", accessToken);
        }
        
        HttpResponse response = HttpRequest.put(url)
                .form(params)
                .execute();
        
        if (response.isOk()) {
            return true;
        }
        log.error("下线实例失败: {}", response.body());
        return false;
    }

    /**
     * 获取命名空间列表
     *
     * @return 命名空间列表
     */
    public JSONArray getNamespaceList() {
        ensureToken();
        String url = "http://" + serverAddr + "/nacos/v1/console/namespaces";
        
        Map<String, Object> params = new HashMap<>();
        if (StrUtil.isNotBlank(accessToken)) {
            params.put("accessToken", accessToken);
        }
        
        HttpResponse response = HttpRequest.get(url)
                .form(params)
                .execute();
        
        if (response.isOk()) {
            return JSONUtil.parseArray(response.body());
        }
        log.error("获取命名空间列表失败: {}", response.body());
        return new JSONArray();
    }

}
