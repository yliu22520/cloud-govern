package com.cloud.govern.monitor.service;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.cloud.govern.monitor.vo.ServiceHealthVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * 服务健康检查 Service
 *
 * @author cloud-govern
 */
@Slf4j
@Service
public class ServiceHealthService {

    @Value("${spring.cloud.nacos.discovery.server-addr:localhost:8848}")
    private String nacosServerAddr;

    /**
     * 获取所有服务健康状态
     */
    public List<ServiceHealthVO> getAllServiceHealth() {
        List<ServiceHealthVO> healthList = new ArrayList<>();
        try {
            // 从Nacos获取服务列表
            String url = "http://" + nacosServerAddr + "/nacos/v1/ns/service/list?pageNo=1&pageSize=100";
            String response = HttpRequest.get(url)
                    .timeout(5000)
                    .execute()
                    .body();
            
            JSONObject result = JSONUtil.parseObj(response);
            JSONArray services = result.getJSONArray("doms");
            
            if (services != null) {
                for (int i = 0; i < services.size(); i++) {
                    String serviceName = services.getStr(i);
                    ServiceHealthVO health = getServiceHealthFromNacos(serviceName);
                    if (health != null) {
                        healthList.add(health);
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取服务健康状态失败", e);
        }
        return healthList;
    }

    /**
     * 获取指定服务健康状态
     */
    public ServiceHealthVO getServiceHealth(String serviceName) {
        return getServiceHealthFromNacos(serviceName);
    }

    /**
     * 从Nacos获取服务健康状态
     */
    private ServiceHealthVO getServiceHealthFromNacos(String serviceName) {
        try {
            String url = "http://" + nacosServerAddr + "/nacos/v1/ns/instance/list?serviceName=" + serviceName;
            String response = HttpRequest.get(url)
                    .timeout(5000)
                    .execute()
                    .body();
            
            JSONObject result = JSONUtil.parseObj(response);
            JSONArray hosts = result.getJSONArray("hosts");
            
            ServiceHealthVO vo = new ServiceHealthVO();
            vo.setServiceName(serviceName);
            
            if (hosts != null && hosts.size() > 0) {
                vo.setTotalInstances(hosts.size());
                int healthyCount = 0;
                for (int i = 0; i < hosts.size(); i++) {
                    JSONObject host = hosts.getJSONObject(i);
                    if (host != null && host.getBool("healthy", false)) {
                        healthyCount++;
                    }
                }
                vo.setHealthyInstances(healthyCount);
                vo.setStatus(healthyCount > 0 ? "UP" : "DOWN");
            } else {
                vo.setTotalInstances(0);
                vo.setHealthyInstances(0);
                vo.setStatus("DOWN");
            }
            
            return vo;
        } catch (Exception e) {
            log.error("获取服务 {} 健康状态失败: {}", serviceName, e.getMessage());
            return null;
        }
    }

}
