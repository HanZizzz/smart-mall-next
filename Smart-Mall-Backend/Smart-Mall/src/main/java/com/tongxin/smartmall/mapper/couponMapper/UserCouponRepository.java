package com.tongxin.smartmall.mapper.couponMapper;

import com.tongxin.smartmall.domain.entity.UserCoupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserCouponRepository extends JpaRepository<UserCoupon, Long> {

	long countByUserIdAndCouponId(Long userId, Long couponId);

	List<UserCoupon> findByUserIdAndStatusOrderByReceiveTimeDesc(Long userId, Byte status);

	Optional<UserCoupon> findByIdAndUserId(Long id, Long userId);

	Optional<UserCoupon> findFirstByUserIdAndCouponIdAndStatusOrderByReceiveTimeDesc(
			Long userId, Long couponId, Byte status);
}
