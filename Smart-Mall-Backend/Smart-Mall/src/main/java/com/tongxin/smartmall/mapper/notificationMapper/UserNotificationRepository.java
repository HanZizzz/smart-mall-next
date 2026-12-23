package com.tongxin.smartmall.mapper.notificationMapper;

import com.tongxin.smartmall.domain.entity.UserNotification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserNotificationRepository extends JpaRepository<UserNotification, Long> {
	Page<UserNotification> findByUserIdOrderByCreateTimeDesc(Long userId, Pageable pageable);
	long countByUserIdAndReadFlag(Long userId, Byte readFlag);
}
