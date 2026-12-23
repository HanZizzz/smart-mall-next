package com.tongxin.smartmall.mapper.activityMapper;

import com.tongxin.smartmall.domain.entity.ActivityGroupMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ActivityGroupMemberRepository extends JpaRepository<ActivityGroupMember, Long> {

	Optional<ActivityGroupMember> findByGroupIdAndUserId(Long groupId, Long userId);

	long countByGroupId(Long groupId);
}
