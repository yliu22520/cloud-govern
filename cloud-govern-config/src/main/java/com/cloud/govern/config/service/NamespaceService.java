package com.cloud.govern.config.service;

import cn.hutool.json.JSONArray;
import com.cloud.govern.config.client.NacosConfigClient;
import com.cloud.govern.config.dto.NamespaceDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 命名空间管理服务
 *
 * @author cloud-govern
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NamespaceService {

    private final NacosConfigClient nacosConfigClient;

    /**
     * 获取命名空间列表
     *
     * @return 命名空间列表
     */
    public JSONArray getNamespaceList() {
        return nacosConfigClient.getNamespaceList();
    }

    /**
     * 创建命名空间
     *
     * @param namespaceDTO 命名空间信息
     * @return 是否成功
     */
    public boolean createNamespace(NamespaceDTO namespaceDTO) {
        return nacosConfigClient.createNamespace(
                namespaceDTO.getNamespaceId(),
                namespaceDTO.getNamespaceName(),
                namespaceDTO.getNamespaceDesc()
        );
    }

    /**
     * 删除命名空间
     *
     * @param namespaceId 命名空间ID
     * @return 是否成功
     */
    public boolean deleteNamespace(String namespaceId) {
        return nacosConfigClient.deleteNamespace(namespaceId);
    }

}
