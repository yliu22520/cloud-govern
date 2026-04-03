package com.cloud.govern.registry.service;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.cloud.govern.registry.client.NacosApiClient;
import com.cloud.govern.registry.dto.InstanceUpdateDTO;
import com.cloud.govern.registry.vo.InstanceListVO;
import com.cloud.govern.registry.vo.InstanceVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 实例管理 Service
 *
 * @author cloud-govern
 */
@Slf4j
@Service
public class InstanceService {
    private final NacosApiClient nacosApiClient;
    // explicit constructor for IDE compatibility
    public InstanceService(NacosApiClient nacosApiClient) {
        this.nacosApiClient = nacosApiClient;
    }

    /**
     * 获取实例列表
     */
    public InstanceListVO getInstanceList(String serviceName, String groupName, String clusters, boolean healthyOnly) {
        JSONObject result = nacosApiClient.getInstanceList(serviceName, groupName, clusters, healthyOnly);
        if (result == null || result.isEmpty()) {
            return null;
        }

        InstanceListVO vo = new InstanceListVO();
        vo.setName(result.getStr("name"));
        vo.setGroupName(result.getStr("groupName"));
        vo.setClusters(result.getStr("clusters"));
        vo.setCacheMillis(result.getLong("cacheMillis"));
        vo.setChecksum(result.getStr("checksum"));
        vo.setLastRefTime(result.getLong("lastRefTime"));

        JSONArray hosts = result.getJSONArray("hosts");
        List<InstanceVO> instanceList = new ArrayList<>();
        if (hosts != null) {
            for (int i = 0; i < hosts.size(); i++) {
                JSONObject host = hosts.getJSONObject(i);
                if (host != null) {
                    InstanceVO instanceVO = new InstanceVO();
                    instanceVO.setInstanceId(host.getStr("instanceId"));
                    instanceVO.setIp(host.getStr("ip"));
                    instanceVO.setPort(host.getInt("port"));
                    instanceVO.setWeight(host.getDouble("weight"));
                    instanceVO.setHealthy(host.getBool("healthy"));
                    instanceVO.setEnabled(host.getBool("enabled"));
                    instanceVO.setMarked(host.getBool("marked"));
                    instanceVO.setClusterName(host.getStr("clusterName"));
                    instanceVO.setServiceName(host.getStr("serviceName"));
                    instanceVO.setLastBeat(host.getLong("lastBeat"));
                    instanceVO.setRegisterTime(host.getLong("registerTime"));

                    // 解析元数据
                    Object metadataObj = host.get("metadata");
                    if (metadataObj instanceof JSONObject) {
                        instanceVO.setMetadata(((JSONObject) metadataObj).toBean(Map.class));
                    } else if (metadataObj instanceof Map) {
                        instanceVO.setMetadata((Map<String, String>) metadataObj);
                    } else {
                        instanceVO.setMetadata(new HashMap<>());
                    }

                    instanceList.add(instanceVO);
                }
            }
        }
        vo.setHosts(instanceList);

        return vo;
    }

    /**
     * 获取实例详情
     */
    public InstanceVO getInstanceDetail(String serviceName, String groupName, String ip, int port, String cluster) {
        JSONObject result = nacosApiClient.getInstanceDetail(serviceName, groupName, ip, port, cluster);
        if (result == null || result.isEmpty()) {
            return null;
        }

        InstanceVO vo = new InstanceVO();
        vo.setInstanceId(result.getStr("instanceId"));
        vo.setIp(result.getStr("ip"));
        vo.setPort(result.getInt("port"));
        vo.setWeight(result.getDouble("weight"));
        vo.setHealthy(result.getBool("healthy"));
        vo.setEnabled(result.getBool("enabled"));
        vo.setMarked(result.getBool("marked"));
        vo.setClusterName(result.getStr("clusterName"));
        vo.setServiceName(result.getStr("serviceName"));
        vo.setLastBeat(result.getLong("lastBeat"));
        vo.setRegisterTime(result.getLong("registerTime"));

        // 解析元数据
        Object metadataObj = result.get("metadata");
        if (metadataObj instanceof JSONObject) {
            vo.setMetadata(((JSONObject) metadataObj).toBean(Map.class));
        } else if (metadataObj instanceof Map) {
            vo.setMetadata((Map<String, String>) metadataObj);
        } else {
            vo.setMetadata(new HashMap<>());
        }

        return vo;
    }

    /**
     * 更新实例
     */
    public boolean updateInstance(InstanceUpdateDTO dto) {
        return nacosApiClient.updateInstance(
                dto.getServiceName(),
                dto.getGroupName(),
                dto.getIp(),
                dto.getPort(),
                dto.getClusterName(),
                dto.getWeight(),
                dto.getEnabled(),
                null,
                dto.getMetadata()
        );
    }

    /**
     * 上线实例
     */
    public boolean onlineInstance(String serviceName, String groupName, String ip, int port, String cluster) {
        return nacosApiClient.updateInstance(
                serviceName,
                groupName,
                ip,
                port,
                cluster,
                null,
                true,
                null,
                null
        );
    }

    /**
     * 下线实例
     */
    public boolean offlineInstance(String serviceName, String groupName, String ip, int port, String cluster) {
        return nacosApiClient.updateInstance(
                serviceName,
                groupName,
                ip,
                port,
                cluster,
                null,
                false,
                null,
                null
        );
    }

    /**
     * 修改实例权重
     */
    public boolean updateInstanceWeight(String serviceName, String groupName, String ip, int port, String cluster, Double weight) {
        return nacosApiClient.updateInstance(
                serviceName,
                groupName,
                ip,
                port,
                cluster,
                weight,
                null,
                null,
                null
        );
    }

}
