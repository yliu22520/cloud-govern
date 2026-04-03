package com.cloud.govern.config.client;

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
 * Nacos Config Open API 客户端
 * 
 * @author cloud-govern
 */
@Slf4j
@Component
public class NacosConfigClient {

    @Value("${nacos.api.addr:localhost:8848}")
    private String serverAddr;

    @Value("${nacos.api.username:nacos}")
    private String username;

    @Value("${nacos.api.password:nacos}")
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
     * 获取配置列表
     *
     * @param dataId   配置ID（可选）
     * @param group    分组（可选）
     * @param tenant   命名空间ID（可选）
     * @param pageNo   页码
     * @param pageSize 每页大小
     * @return 配置列表
     */
    public JSONObject getConfigList(String dataId, String group, String tenant, int pageNo, int pageSize) {
        ensureToken();
        String url = getBaseUrl() + "/cs/configs";
        
        Map<String, Object> params = new HashMap<>();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        if (StrUtil.isNotBlank(dataId)) {
            params.put("dataId", dataId);
        }
        if (StrUtil.isNotBlank(group)) {
            params.put("group", group);
        }
        if (StrUtil.isNotBlank(tenant)) {
            params.put("tenant", tenant);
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
        log.error("获取配置列表失败: {}", response.body());
        return new JSONObject();
    }

    /**
     * 获取配置详情
     *
     * @param dataId 配置ID
     * @param group  分组
     * @param tenant 命名空间ID
     * @return 配置详情
     */
    public JSONObject getConfigDetail(String dataId, String group, String tenant) {
        ensureToken();
        String url = getBaseUrl() + "/cs/config";
        
        Map<String, Object> params = new HashMap<>();
        params.put("dataId", dataId);
        params.put("group", group);
        if (StrUtil.isNotBlank(tenant)) {
            params.put("tenant", tenant);
        }
        if (StrUtil.isNotBlank(accessToken)) {
            params.put("accessToken", accessToken);
        }
        
        HttpResponse response = HttpRequest.get(url)
                .form(params)
                .execute();
        
        if (response.isOk()) {
            JSONObject result = new JSONObject();
            result.set("content", response.body());
            return result;
        }
        log.error("获取配置详情失败: {}", response.body());
        return new JSONObject();
    }

    /**
     * 发布配置
     *
     * @param dataId  配置ID
     * @param group   分组
     * @param tenant  命名空间ID
     * @param content 配置内容
     * @param type    配置类型
     * @return 是否成功
     */
    public boolean publishConfig(String dataId, String group, String tenant, String content, String type) {
        ensureToken();
        String url = getBaseUrl() + "/cs/config";
        
        Map<String, Object> params = new HashMap<>();
        params.put("dataId", dataId);
        params.put("group", group);
        if (StrUtil.isNotBlank(tenant)) {
            params.put("tenant", tenant);
        }
        params.put("content", content);
        if (StrUtil.isNotBlank(type)) {
            params.put("type", type);
        }
        if (StrUtil.isNotBlank(accessToken)) {
            params.put("accessToken", accessToken);
        }
        
        HttpResponse response = HttpRequest.post(url)
                .form(params)
                .execute();
        
        if (response.isOk()) {
            return "true".equalsIgnoreCase(response.body());
        }
        log.error("发布配置失败: {}", response.body());
        return false;
    }

    /**
     * 删除配置
     *
     * @param dataId 配置ID
     * @param group  分组
     * @param tenant 命名空间ID
     * @return 是否成功
     */
    public boolean deleteConfig(String dataId, String group, String tenant) {
        ensureToken();
        String url = getBaseUrl() + "/cs/config";
        
        Map<String, Object> params = new HashMap<>();
        params.put("dataId", dataId);
        params.put("group", group);
        if (StrUtil.isNotBlank(tenant)) {
            params.put("tenant", tenant);
        }
        if (StrUtil.isNotBlank(accessToken)) {
            params.put("accessToken", accessToken);
        }
        
        HttpResponse response = HttpRequest.delete(url)
                .form(params)
                .execute();
        
        if (response.isOk()) {
            return "true".equalsIgnoreCase(response.body());
        }
        log.error("删除配置失败: {}", response.body());
        return false;
    }

    /**
     * 获取配置历史
     *
     * @param dataId   配置ID
     * @param group    分组
     * @param tenant   命名空间ID
     * @param pageNo   页码
     * @param pageSize 每页大小
     * @return 配置历史
     */
    public JSONObject getConfigHistory(String dataId, String group, String tenant, int pageNo, int pageSize) {
        ensureToken();
        String url = getBaseUrl() + "/cs/history";
        
        Map<String, Object> params = new HashMap<>();
        params.put("dataId", dataId);
        params.put("group", group);
        if (StrUtil.isNotBlank(tenant)) {
            params.put("tenant", tenant);
        }
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        if (StrUtil.isNotBlank(accessToken)) {
            params.put("accessToken", accessToken);
        }
        
        HttpResponse response = HttpRequest.get(url)
                .form(params)
                .execute();
        
        if (response.isOk()) {
            return JSONUtil.parseObj(response.body());
        }
        log.error("获取配置历史失败: {}", response.body());
        return new JSONObject();
    }

    /**
     * 回滚配置
     *
     * @param dataId 配置ID
     * @param group  分组
     * @param tenant 命名空间ID
     * @param nid    历史配置ID
     * @return 是否成功
     */
    public boolean rollbackConfig(String dataId, String group, String tenant, String nid) {
        ensureToken();
        String url = getBaseUrl() + "/cs/rollback";
        
        Map<String, Object> params = new HashMap<>();
        params.put("dataId", dataId);
        params.put("group", group);
        if (StrUtil.isNotBlank(tenant)) {
            params.put("tenant", tenant);
        }
        params.put("nid", nid);
        if (StrUtil.isNotBlank(accessToken)) {
            params.put("accessToken", accessToken);
        }
        
        HttpResponse response = HttpRequest.post(url)
                .form(params)
                .execute();
        
        if (response.isOk()) {
            return "true".equalsIgnoreCase(response.body());
        }
        log.error("回滚配置失败: {}", response.body());
        return false;
    }

    /**
     * 获取命名空间列表
     *
     * @return 命名空间列表
     */
    public JSONArray getNamespaceList() {
        ensureToken();
        String url = getBaseUrl() + "/console/namespaces";
        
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

    /**
     * 创建命名空间
     *
     * @param namespaceId   命名空间ID
     * @param namespaceName 命名空间名称
     * @param namespaceDesc 命名空间描述
     * @return 是否成功
     */
    public boolean createNamespace(String namespaceId, String namespaceName, String namespaceDesc) {
        ensureToken();
        String url = getBaseUrl() + "/console/namespaces";
        
        Map<String, Object> params = new HashMap<>();
        if (StrUtil.isNotBlank(namespaceId)) {
            params.put("customNamespaceId", namespaceId);
        }
        params.put("namespaceName", namespaceName);
        if (StrUtil.isNotBlank(namespaceDesc)) {
            params.put("namespaceDesc", namespaceDesc);
        }
        if (StrUtil.isNotBlank(accessToken)) {
            params.put("accessToken", accessToken);
        }
        
        HttpResponse response = HttpRequest.post(url)
                .form(params)
                .execute();
        
        if (response.isOk()) {
            return "true".equalsIgnoreCase(response.body());
        }
        log.error("创建命名空间失败: {}", response.body());
        return false;
    }

    /**
     * 删除命名空间
     *
     * @param namespaceId 命名空间ID
     * @return 是否成功
     */
    public boolean deleteNamespace(String namespaceId) {
        ensureToken();
        String url = getBaseUrl() + "/console/namespaces";
        
        Map<String, Object> params = new HashMap<>();
        params.put("namespaceId", namespaceId);
        if (StrUtil.isNotBlank(accessToken)) {
            params.put("accessToken", accessToken);
        }
        
        HttpResponse response = HttpRequest.delete(url)
                .form(params)
                .execute();
        
        if (response.isOk()) {
            return "true".equalsIgnoreCase(response.body());
        }
        log.error("删除命名空间失败: {}", response.body());
        return false;
    }

}
