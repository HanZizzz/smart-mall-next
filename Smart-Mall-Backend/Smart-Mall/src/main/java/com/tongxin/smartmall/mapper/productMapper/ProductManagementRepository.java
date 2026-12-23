package com.tongxin.smartmall.mapper.productMapper;

import com.tongxin.smartmall.domain.entity.ProductManagement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @Title: ProductManagementRepository
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.projectMapper
 * @Date: 2026/2/9 16:05
 * @Description: 商品管理Repository
 */
@Repository
public interface ProductManagementRepository extends JpaRepository<ProductManagement, Long> {

	/**
	 * 校验「用户-商品」的权限记录是否存在（对应唯一约束 uk_user_product）
	 */
	boolean existsByUserIdAndProductId(Long userId, Long productId);

	/**
	 * 根据用户ID & 商品ID查询权限记录（用于校验权限类型/状态）
	 */
	Optional<ProductManagement> findByUserIdAndProductId(Long userId, Long productId);

	/**
	 * 按用户ID & 权限状态查询可管理的商品权限列表（对应索引 idx_management_user_status）
	 */
	List<ProductManagement> findByUserIdAndStatus(Long userId, Byte status);

	/**
	 * 按商品ID & 权限状态查询有权限的用户列表（对应索引 idx_management_product_status）
	 */
	List<ProductManagement> findByProductIdAndStatus(Long productId, Byte status);

	/**
	 * 按权限类型 & 状态筛选（对应索引 idx_management_type_status）
	 */
	List<ProductManagement> findByManagementTypeAndStatus(Byte managementType, Byte status);

	/**
	 * 查询用户对指定商品的具体权限类型
	 */
	@Query("SELECT pm.managementType FROM ProductManagement pm " +
			"WHERE pm.userId = :userId AND pm.productId = :productId AND pm.status = :status")
	Optional<Byte> findManagementTypeByUserIdAndProductIdAndStatus(
			@Param("userId") Long userId,
			@Param("productId") Long productId,
			@Param("status") Byte status
	);
}
