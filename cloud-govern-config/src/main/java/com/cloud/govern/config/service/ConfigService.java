package com.cloud.govern.config.service;

import cn.hutool.json.JSONObject;
import com.cloud.govern.config.client.NacosConfigClient;
import com.cloud.govern.config.dto.ConfigDTO;
import com.cloud.govern.config.dto.ConfigQueryDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 配置管理服务
 *
 * @author cloud-govern
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConfigService {

    private final NacosConfigClient nacosConfigClient;

    /**
     * 获取配置列表
     *
     * @param query 查询条件
     * @return 配置列表
     */
    public JSONObject getConfigList(ConfigQueryDTO query) {
        return nacosConfigClient.getConfigList(
                query.getDataId(),
                query.getGroup(),
                query.getTenant(),
                query.getPageNo(),
                query.getPageSize()
        );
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
        return nacosConfigClient.getConfigDetail(dataId, group, tenant);
    }

    /**
     * 发布配置
     *
     * @param configDTO 配置信息
     * @return 是否成功
     */
    public boolean publishConfig(ConfigDTO configDTO) {
        return nacosConfigClient.publishConfig(
                configDTO.getDataId(),
                configDTO.getGroup(),
                configDTO.getTenant(),
                configDTO.getContent(),
                configDTO.getType()
        );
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
        return nacosConfigClient.deleteConfig(dataId, group, tenant);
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
        return nacosConfigClient.getConfigHistory(dataId, group, tenant, pageNo, pageSize);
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
        return nacosConfigClient.rollbackConfig(dataId, group, tenant, nid);
    }

}
