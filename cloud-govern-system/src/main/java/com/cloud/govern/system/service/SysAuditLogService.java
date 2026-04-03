package com.cloud.govern.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cloud.govern.common.result.PageResult;
import com.cloud.govern.common.utils.PageUtils;
import com.cloud.govern.system.dto.AuditLogQueryDTO;
import com.cloud.govern.system.dto.AuditLogVO;
import com.cloud.govern.system.entity.SysAuditLog;
import com.cloud.govern.system.mapper.SysAuditLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 审计日志服务
 *
 * @author cloud-govern
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysAuditLogService {

    private final SysAuditLogMapper sysAuditLogMapper;

    /**
     * 分页查询审计日志列表
     *
     * @param query 查询条件
     * @return 分页结果
     */
    public PageResult<AuditLogVO> list(AuditLogQueryDTO query) {
        Page<SysAuditLog> page = PageUtils.buildPage(query.getPageNum(), query.getPageSize());

        LambdaQueryWrapper<SysAuditLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(query.getUsername()), SysAuditLog::getUsername, query.getUsername());
        wrapper.like(StringUtils.isNotBlank(query.getOperation()), SysAuditLog::getOperation, query.getOperation());
        wrapper.eq(query.getStatus() != null, SysAuditLog::getStatus, query.getStatus());
        wrapper.ge(query.getStartTime() != null, SysAuditLog::getCreateTime, query.getStartTime());
        wrapper.le(query.getEndTime() != null, SysAuditLog::getCreateTime, query.getEndTime());
        wrapper.orderByDesc(SysAuditLog::getCreateTime);

        Page<SysAuditLog> result = sysAuditLogMapper.selectPage(page, wrapper);

        List<AuditLogVO> list = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    /**
     * 查询审计日志详情
     *
     * @param id 日志ID
     * @return 日志信息
     */
    public AuditLogVO getById(Long id) {
        SysAuditLog log = sysAuditLogMapper.selectById(id);
        if (log == null) {
            return null;
        }
        return convertToVO(log);
    }

    /**
     * 保存审计日志
     *
     * @param auditLog 审计日志
     */
    public void save(SysAuditLog auditLog) {
        sysAuditLogMapper.insert(auditLog);
    }

    /**
     * 保存审计日志（从Map）
     *
     * @param logMap 日志数据
     */
    public void saveFromMap(Map<String, Object> logMap) {
        SysAuditLog auditLog = new SysAuditLog();
        auditLog.setUserId((Long) logMap.get("userId"));
        auditLog.setUsername((String) logMap.get("username"));
        auditLog.setOperation((String) logMap.get("operation"));
        auditLog.setMethod((String) logMap.get("method"));
        auditLog.setParams((String) logMap.get("params"));
        auditLog.setIp((String) logMap.get("ip"));
        auditLog.setResult((String) logMap.get("result"));
        auditLog.setStatus((Integer) logMap.get("status"));
        auditLog.setErrorMsg((String) logMap.get("errorMsg"));
        auditLog.setDuration((Long) logMap.get("duration"));
        auditLog.setCreateTime((Date) logMap.get("createTime"));
        save(auditLog);
    }

    /**
     * 转换为VO
     *
     * @param log 审计日志实体
     * @return 审计日志VO
     */
    private AuditLogVO convertToVO(SysAuditLog log) {
        AuditLogVO vo = new AuditLogVO();
        vo.setId(log.getId());
        vo.setUserId(log.getUserId());
        vo.setUsername(log.getUsername());
        vo.setOperation(log.getOperation());
        vo.setMethod(log.getMethod());
        vo.setParams(log.getParams());
        vo.setIp(log.getIp());
        vo.setResult(log.getResult());
        vo.setStatus(log.getStatus());
        vo.setErrorMsg(log.getErrorMsg());
        vo.setDuration(log.getDuration());
        vo.setCreateTime(log.getCreateTime());
        return vo;
    }

}
