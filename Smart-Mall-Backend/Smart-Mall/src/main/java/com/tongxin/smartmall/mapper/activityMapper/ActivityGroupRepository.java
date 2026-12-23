package com.tongxin.smartmall.mapper.activityMapper;

import com.tongxin.smartmall.domain.entity.ActivityGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ActivityGroupRepository extends JpaRepository<ActivityGroup, Long> {

	Optional<ActivityGroup> findByActivityIdAndGroupNo(Long activityId, String groupNo);
}
