package com.cloud.govern.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloud.govern.auth.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户角色关联 Mapper
 *
 * @author cloud-govern
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {

}
