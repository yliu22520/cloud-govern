package com.cloud.govern.system.service;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloud.govern.common.result.PageResult;
import com.cloud.govern.common.utils.PageUtils;
import com.cloud.govern.system.dto.GatewayRouteDTO;
import com.cloud.govern.system.dto.GatewayRouteVO;
import com.cloud.govern.system.entity.SysGatewayRoute;
import com.cloud.govern.system.mapper.SysGatewayRouteMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 网关路由 Service
 *
 * @author cloud-govern
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysGatewayRouteService extends ServiceImpl<SysGatewayRouteMapper, SysGatewayRoute> {

    private final SysGatewayRouteMapper gatewayRouteMapper;

    /**
     * 分页查询路由列表
     */
    public PageResult<GatewayRouteVO> list(Integer pageNum, Integer pageSize, String routeName) {
        Page<SysGatewayRoute> page = PageUtils.buildPage(pageNum, pageSize);
        LambdaQueryWrapper<SysGatewayRoute> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(routeName != null && !routeName.isEmpty(), SysGatewayRoute::getRouteName, routeName);
        wrapper.orderByAsc(SysGatewayRoute::getSortOrder);
        wrapper.orderByDesc(SysGatewayRoute::getCreateTime);

        Page<SysGatewayRoute> result = gatewayRouteMapper.selectPage(page, wrapper);

        List<GatewayRouteVO> list = new ArrayList<>();
        for (SysGatewayRoute route : result.getRecords()) {
            list.add(convertToVO(route));
        }

        return PageResult.of(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    /**
     * 获取所有启用的路由
     */
    public List<GatewayRouteVO> listEnabled() {
        LambdaQueryWrapper<SysGatewayRoute> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysGatewayRoute::getStatus, 1);
        wrapper.orderByAsc(SysGatewayRoute::getSortOrder);

        List<SysGatewayRoute> routes = gatewayRouteMapper.selectList(wrapper);
        List<GatewayRouteVO> list = new ArrayList<>();
        for (SysGatewayRoute route : routes) {
            list.add(convertToVO(route));
        }
        return list;
    }

    /**
     * 获取路由详情
     */
    public GatewayRouteVO getById(String id) {
        SysGatewayRoute route = gatewayRouteMapper.selectById(id);
        if (route == null) {
            return null;
        }
        return convertToVO(route);
    }

    /**
     * 创建路由
     */
    public String create(GatewayRouteDTO dto) {
        SysGatewayRoute route = new SysGatewayRoute();
        route.setId(IdUtil.fastSimpleUUID());
        route.setRouteName(dto.getRouteName());
        route.setUri(dto.getUri());
        route.setPredicates(dto.getPredicates() != null ? JSONUtil.toJsonStr(dto.getPredicates()) : null);
        route.setFilters(dto.getFilters() != null ? JSONUtil.toJsonStr(dto.getFilters()) : null);
        route.setMetadata(dto.getMetadata() != null ? JSONUtil.toJsonStr(dto.getMetadata()) : null);
        route.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        route.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        route.setCreateTime(new Date());
        route.setUpdateTime(new Date());

        gatewayRouteMapper.insert(route);
        return route.getId();
    }

    /**
     * 更新路由
     */
    public boolean update(GatewayRouteDTO dto) {
        SysGatewayRoute route = gatewayRouteMapper.selectById(dto.getId());
        if (route == null) {
            return false;
        }

        route.setRouteName(dto.getRouteName());
        route.setUri(dto.getUri());
        route.setPredicates(dto.getPredicates() != null ? JSONUtil.toJsonStr(dto.getPredicates()) : null);
        route.setFilters(dto.getFilters() != null ? JSONUtil.toJsonStr(dto.getFilters()) : null);
        route.setMetadata(dto.getMetadata() != null ? JSONUtil.toJsonStr(dto.getMetadata()) : null);
        route.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : route.getSortOrder());
        route.setStatus(dto.getStatus() != null ? dto.getStatus() : route.getStatus());
        route.setUpdateTime(new Date());

        return gatewayRouteMapper.updateById(route) > 0;
    }

    /**
     * 删除路由
     */
    public boolean delete(String id) {
        return gatewayRouteMapper.deleteById(id) > 0;
    }

    /**
     * 启用/禁用路由
     */
    public boolean updateStatus(String id, Integer status) {
        SysGatewayRoute route = new SysGatewayRoute();
        route.setId(id);
        route.setStatus(status);
        route.setUpdateTime(new Date());
        return gatewayRouteMapper.updateById(route) > 0;
    }

    /**
     * 转换为VO
     */
    private GatewayRouteVO convertToVO(SysGatewayRoute route) {
        GatewayRouteVO vo = new GatewayRouteVO();
        vo.setId(route.getId());
        vo.setRouteName(route.getRouteName());
        vo.setUri(route.getUri());
        vo.setSortOrder(route.getSortOrder());
        vo.setStatus(route.getStatus());
        vo.setCreateTime(route.getCreateTime());
        vo.setUpdateTime(route.getUpdateTime());

        // 解析谓词配置
        if (route.getPredicates() != null) {
            vo.setPredicates(JSONUtil.toList(route.getPredicates(), GatewayRouteVO.PredicateVO.class));
        }

        // 解析过滤器配置
        if (route.getFilters() != null) {
            vo.setFilters(JSONUtil.toList(route.getFilters(), GatewayRouteVO.FilterVO.class));
        }

        // 解析元数据
        if (route.getMetadata() != null) {
            vo.setMetadata(JSONUtil.toBean(route.getMetadata(), java.util.Map.class));
        }

        return vo;
    }

}
