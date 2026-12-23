package com.tongxin.smartmall.mapper.authMapper;

import com.tongxin.smartmall.domain.entity.UserRole;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * @Title: UserRoleRepository
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.authMapper
 * @Date: 2026/2/2 11:25
 * @Description: 用户角色mapper
 */
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
	// 按用户ID查询角色
	List<UserRole> findByUserId(Long userId);

	@Modifying
	@Query("DELETE FROM UserRole ur WHERE ur.user.id = :userId")
	void deleteByUserId(@Param("userId") Long userId);
}
