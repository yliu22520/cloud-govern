package com.cloud.govern.monitor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloud.govern.monitor.entity.SysAlertRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 告警记录 Mapper
 *
 * @author cloud-govern
 */
@Mapper
public interface SysAlertRecordMapper extends BaseMapper<SysAlertRecord> {

}
