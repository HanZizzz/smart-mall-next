package com.tongxin.smartmall.mapper.couponMapper;

import com.tongxin.smartmall.domain.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {

	Optional<Coupon> findByCouponCodeIgnoreCase(String couponCode);

	Optional<Coupon> findByCouponCodeIgnoreCaseAndStatus(String couponCode, Byte status);

	@Modifying(clearAutomatically = true)
	@Query("""
			UPDATE Coupon c SET c.receivedCount = c.receivedCount + 1
			WHERE c.id = :id AND (c.totalCount = 0 OR c.receivedCount < c.totalCount)
			""")
	int incrementReceivedCount(@Param("id") Long id);
}
