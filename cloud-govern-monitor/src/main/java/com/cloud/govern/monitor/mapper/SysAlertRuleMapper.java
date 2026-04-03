package com.cloud.govern.monitor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloud.govern.monitor.entity.SysAlertRule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 告警规则 Mapper
 *
 * @author cloud-govern
 */
@Mapper
public interface SysAlertRuleMapper extends BaseMapper<SysAlertRule> {

}
