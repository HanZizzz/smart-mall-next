package com.tongxin.smartmall.mapper.activityMapper;

import com.tongxin.smartmall.domain.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {

	Optional<Activity> findByActivityCode(String activityCode);

	List<Activity> findByStatusOrderByStartTimeDesc(Byte status);

	@Query("""
			SELECT a FROM Activity a
			WHERE a.status = :status
			  AND a.activityType = :type
			  AND a.startTime <= :now AND a.endTime >= :now
			ORDER BY a.startTime ASC
			""")
	List<Activity> findActiveByType(@Param("type") Byte type,
	                                @Param("status") Byte status,
	                                @Param("now") LocalDateTime now);

	@Query("""
			SELECT a FROM Activity a
			WHERE a.status = :status
			  AND a.activityType = :type
			  AND a.productId = :productId
			  AND (:skuCode IS NULL OR a.skuCode IS NULL OR a.skuCode = :skuCode)
			  AND a.startTime <= :now AND a.endTime >= :now
			ORDER BY a.id DESC
			""")
	List<Activity> findActiveProductActivity(@Param("type") Byte type,
	                                         @Param("productId") Long productId,
	                                         @Param("skuCode") String skuCode,
	                                         @Param("status") Byte status,
	                                         @Param("now") LocalDateTime now);

	@Modifying(clearAutomatically = true)
	@Query("""
			UPDATE Activity a SET a.soldCount = a.soldCount + :qty
			WHERE a.id = :id AND (a.stockLimit = 0 OR a.soldCount + :qty <= a.stockLimit)
			""")
	int reserveStock(@Param("id") Long id, @Param("qty") int qty);

	@Modifying(clearAutomatically = true)
	@Query("""
			UPDATE Activity a SET a.soldCount = a.soldCount - :qty
			WHERE a.id = :id AND a.soldCount >= :qty
			""")
	int releaseStock(@Param("id") Long id, @Param("qty") int qty);
}
