package com.tongxin.smartmall.mapper.authMapper;

import com.tongxin.smartmall.domain.entity.User;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * @Title: AuthRepository
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.authMapper
 * @Date: 2026/1/28 21:47
 * @Description: 用户登录注册认证mapper
 */
public interface AuthRepository extends JpaRepository<User, Long> {

	// 根据用户名查找用用户信息
	Optional<User> findByUsername(String username);

	// 查找是否存在该用户名
	boolean existsByUsername(String username);

	// 查找是否存在该邮箱
	boolean existsByEmail(String email);

	// 查找是否存在该手机号
	boolean existsByPhone(String phone);

	/**
	 * 管理端用户分页查询（支持关键词、状态、角色筛选）
	 */
	@Query(
			value = "SELECT DISTINCT u FROM User u " +
					"LEFT JOIN UserRole ur ON ur.user.id = u.id " +
					"LEFT JOIN ur.role r " +
					"WHERE (:keyword IS NULL OR u.username LIKE %:keyword% OR u.email LIKE %:keyword% OR u.phone LIKE %:keyword%) " +
					"AND (:status IS NULL OR u.status = :status) " +
					"AND (:roleCode IS NULL OR r.roleCode = :roleCode)",
			countQuery = "SELECT COUNT(DISTINCT u.id) FROM User u " +
					"LEFT JOIN UserRole ur ON ur.user.id = u.id " +
					"LEFT JOIN ur.role r " +
					"WHERE (:keyword IS NULL OR u.username LIKE %:keyword% OR u.email LIKE %:keyword% OR u.phone LIKE %:keyword%) " +
					"AND (:status IS NULL OR u.status = :status) " +
					"AND (:roleCode IS NULL OR r.roleCode = :roleCode)"
	)
	Page<User> queryAdminUserPage(@Param("keyword") String keyword,
							 @Param("status") Byte status,
							 @Param("roleCode") String roleCode,
							 Pageable pageable);

	//

}
