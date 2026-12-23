package com.tongxin.smartmall.mapper.userMapper;

import com.tongxin.smartmall.domain.entity.UserAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Title: UserAddressRepository
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.userMapper
 * @Date: 2026/3/7 14:52
 * @Description: 用户地址仓库
 */
@Repository
public interface UserAddressRepository extends JpaRepository<UserAddress, Long> {

    /**
     * 根据用户ID查询地址列表
     * @param userId 用户ID
     * @return 地址列表
     */
    List<UserAddress> findByUserId(Long userId);

    /**
     * 根据用户ID查询默认地址
     * @param userId 用户ID
     * @param asDefault 是否默认
     * @return 默认地址
     */
    UserAddress findByUserIdAndAsDefault(Long userId, Byte asDefault);

    /**
     * 统计用户地址数量
     * @param userId 用户ID
     * @return 地址数量
     */
    long countByUserId(Long userId);
}
