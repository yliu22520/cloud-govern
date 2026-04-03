package com.cloud.govern.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloud.govern.system.entity.SysAuditLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 审计日志 Mapper
 *
 * @author cloud-govern
 */
@Mapper
public interface SysAuditLogMapper extends BaseMapper<SysAuditLog> {

}
