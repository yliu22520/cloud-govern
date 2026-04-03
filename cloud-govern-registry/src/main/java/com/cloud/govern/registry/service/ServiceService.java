package com.cloud.govern.registry.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.cloud.govern.registry.client.NacosApiClient;
import com.cloud.govern.registry.dto.ServiceQueryDTO;
import com.cloud.govern.registry.vo.ServiceListVO;
import com.cloud.govern.registry.vo.ServiceVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 服务管理 Service
 *
 * @author cloud-govern
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ServiceService {

    private final NacosApiClient nacosApiClient;

    /**
     * 查询服务列表
     */
    public ServiceListVO getServiceList(ServiceQueryDTO query) {
        JSONObject result = nacosApiClient.getServiceList(
                query.getPageNo(),
                query.getPageSize(),
                query.getServiceNamePattern(),
                query.getGroupNamePattern()
        );

        ServiceListVO vo = new ServiceListVO();
        vo.setCount(result.getInt("count", 0));

        JSONArray services = result.getJSONArray("doms");
        List<ServiceVO> serviceList = new ArrayList<>();
        if (services != null) {
            for (int i = 0; i < services.size(); i++) {
                String fullServiceName = services.getStr(i);
                if (StrUtil.isNotBlank(fullServiceName)) {
                    ServiceVO serviceVO = new ServiceVO();
                    // Nacos 返回的服务名格式: groupName@@serviceName
                    String[] parts = fullServiceName.split("@@");
                    if (parts.length == 2) {
                        serviceVO.setGroupName(parts[0]);
                        serviceVO.setName(parts[1]);
                    } else {
                        serviceVO.setGroupName("DEFAULT_GROUP");
                        serviceVO.setName(fullServiceName);
                    }
                    serviceList.add(serviceVO);
                }
            }
        }
        vo.setServices(serviceList);

        // 补充每个服务的实例统计信息
        for (ServiceVO serviceVO : serviceList) {
            try {
                JSONObject detail = nacosApiClient.getServiceDetail(serviceVO.getName(), serviceVO.getGroupName());
                if (detail != null && !detail.isEmpty()) {
                    serviceVO.setProtectThreshold(detail.getDouble("protectThreshold"));
                    serviceVO.setMetadata(detail.getStr("metadata"));

                    // 获取实例信息统计
                    JSONObject instanceList = nacosApiClient.getInstanceList(
                            serviceVO.getName(),
                            serviceVO.getGroupName(),
                            null,
                            false
                    );
                    if (instanceList != null && instanceList.containsKey("hosts")) {
                        JSONArray hosts = instanceList.getJSONArray("hosts");
                        if (hosts != null) {
                            serviceVO.setTotalInstanceCount(hosts.size());
                            int healthyCount = 0;
                            for (int j = 0; j < hosts.size(); j++) {
                                JSONObject host = hosts.getJSONObject(j);
                                if (host != null && host.getBool("healthy", false)) {
                                    healthyCount++;
                                }
                            }
                            serviceVO.setHealthyInstanceCount(healthyCount);
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("获取服务 {} 详情失败: {}", serviceVO.getName(), e.getMessage());
            }
        }

        return vo;
    }

    /**
     * 获取服务详情
     */
    public ServiceVO getServiceDetail(String serviceName, String groupName) {
        JSONObject detail = nacosApiClient.getServiceDetail(serviceName, groupName);
        if (detail == null || detail.isEmpty()) {
            return null;
        }

        ServiceVO vo = new ServiceVO();
        vo.setName(serviceName);
        vo.setGroupName(groupName);
        vo.setProtectThreshold(detail.getDouble("protectThreshold"));
        vo.setMetadata(detail.getStr("metadata"));

        // 获取实例统计
        JSONObject instanceList = nacosApiClient.getInstanceList(serviceName, groupName, null, false);
        if (instanceList != null && instanceList.containsKey("hosts")) {
            JSONArray hosts = instanceList.getJSONArray("hosts");
            if (hosts != null) {
                vo.setTotalInstanceCount(hosts.size());
                int healthyCount = 0;
                for (int i = 0; i < hosts.size(); i++) {
                    JSONObject host = hosts.getJSONObject(i);
                    if (host != null && host.getBool("healthy", false)) {
                        healthyCount++;
                    }
                }
                vo.setHealthyInstanceCount(healthyCount);
            }
        }

        return vo;
    }

}
