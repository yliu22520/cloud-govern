package com.cloud.govern.monitor.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cloud.govern.common.result.PageResult;
import com.cloud.govern.common.utils.PageUtils;
import com.cloud.govern.monitor.entity.SysAlertRecord;
import com.cloud.govern.monitor.mapper.SysAlertRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 告警记录 Service
 *
 * @author cloud-govern
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlertRecordService {

    private final SysAlertRecordMapper alertRecordMapper;

    /**
     * 分页查询告警记录列表
     */
    public PageResult<SysAlertRecord> list(Integer pageNum, Integer pageSize, String serviceName, String severity) {
        Page<SysAlertRecord> page = PageUtils.buildPage(pageNum, pageSize);
        LambdaQueryWrapper<SysAlertRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(serviceName != null && !serviceName.isEmpty(), SysAlertRecord::getServiceName, serviceName);
        wrapper.eq(severity != null && !severity.isEmpty(), SysAlertRecord::getSeverity, severity);
        wrapper.orderByDesc(SysAlertRecord::getCreateTime);

        Page<SysAlertRecord> result = alertRecordMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    /**
     * 获取最近的告警记录
     */
    public List<SysAlertRecord> getRecentRecords(int limit) {
        LambdaQueryWrapper<SysAlertRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SysAlertRecord::getCreateTime);
        wrapper.last("LIMIT " + limit);
        return alertRecordMapper.selectList(wrapper);
    }

    /**
     * 获取告警记录详情
     */
    public SysAlertRecord getById(Long id) {
        return alertRecordMapper.selectById(id);
    }

    /**
     * 统计各服务的告警数量
     */
    public List<Map<String, Object>> countByService() {
        return alertRecordMapper.selectMaps(
            new LambdaQueryWrapper<SysAlertRecord>()
                .select(SysAlertRecord::getServiceName, "COUNT(*) as count")
                .groupBy(SysAlertRecord::getServiceName)
                .orderByDesc("count")
        );
    }

}
