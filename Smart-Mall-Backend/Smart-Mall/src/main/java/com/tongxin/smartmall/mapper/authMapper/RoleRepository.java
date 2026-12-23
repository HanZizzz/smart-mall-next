package com.tongxin.smartmall.mapper.authMapper;

import com.tongxin.smartmall.domain.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * @Title: RoleRepository
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.authMapper
 * @Date: 2026/2/2 11:24
 * @Description: 角色mapper
 */
public interface RoleRepository extends JpaRepository<Role, Long> {
	// 通过角色码查询角色
	Optional<Role> findByRoleCode(String roleCode);


	@Query("SELECT r FROM Role r " +
			"JOIN UserRole ur ON r.id = ur.role.id " +
			"WHERE ur.user.id = :userId")
	List<Role> findRolesByUserId(@Param("userId") Long userId);
}
