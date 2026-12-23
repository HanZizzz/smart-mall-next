package com.tongxin.smartmall.mapper.authMapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tongxin.smartmall.domain.entity.Permission;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Title: PermissionMapper
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.authMapper
 * @Date: 2026/2/3 21:31
 * @Description: 权限mapper
 */
@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {

	/**
	 * 根据用户ID查询其所有权限码（通过 user -> roles -> permissions）
	 */
	List<String> selectPermissionCodesByUserId(Long userId);
}
