package com.tongxin.smartmall.service.notification;

import com.tongxin.smartmall.domain.entity.UserNotification;
import com.tongxin.smartmall.mapper.notificationMapper.UserNotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

	private final UserNotificationRepository userNotificationRepository;

	@Transactional(rollbackFor = Exception.class)
	public void notifyOrderEvent(Long userId, String orderNo, String title, String content) {
		UserNotification n = new UserNotification();
		n.setUserId(userId);
		n.setTitle(title);
		n.setContent(content);
		n.setType((byte) 1);
		n.setRefNo(orderNo);
		n.setReadFlag((byte) 0);
		n.setCreateTime(LocalDateTime.now());
		userNotificationRepository.save(n);
		log.info("[NTF-02 mock email] userId={} orderNo={} title={}", userId, orderNo, title);
	}

	@Transactional(rollbackFor = Exception.class)
	public void notifyUser(Long userId, String title, String content, byte type, String refNo) {
		UserNotification n = new UserNotification();
		n.setUserId(userId);
		n.setTitle(title);
		n.setContent(content);
		n.setType(type);
		n.setRefNo(refNo);
		n.setReadFlag((byte) 0);
		n.setCreateTime(LocalDateTime.now());
		userNotificationRepository.save(n);
	}
}
