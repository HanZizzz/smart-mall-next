package com.tongxin.smartmall.mapper.authMapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tongxin.smartmall.domain.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Title: RoleMapper
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.authMapper
 * @Date: 2026/2/3 14:26
 * @Description: 角色mapper
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {
	// 通过角色码查询
	@Select("SELECT * FROM role WHERE role_code = #{roleCode} AND status = 1")
	Role selectByRoleCode(String roleCode);

	// 通过用户ID查询角色列表
	@Select("""
        SELECT r.* FROM role r
        INNER JOIN user_role ur ON r.id = ur.role_id
        WHERE ur.user_id = #{userId}
        """)
	List<Role> selectRolesByUserId(Long userId);
}
