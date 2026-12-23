package com.tongxin.smartmall.domain.entity;

import com.tongxin.smartmall.common.constants.ActivityConstant;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "activity_group")
@NoArgsConstructor
@AllArgsConstructor
public class ActivityGroup {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "activity_id", nullable = false)
	private Long activityId;

	@Column(name = "group_no", nullable = false, length = 32)
	private String groupNo;

	@Column(name = "leader_user_id", nullable = false)
	private Long leaderUserId;

	@Column(name = "target_size", nullable = false)
	private Integer targetSize;

	@Column(name = "current_size", nullable = false)
	private Integer currentSize = 0;

	@Column(nullable = false)
	private Byte status = ActivityConstant.GROUP_STATUS_ONGOING;

	@Column(name = "expire_time", nullable = false)
	private LocalDateTime expireTime;

	@Column(name = "create_time")
	private LocalDateTime createTime;

	@Column(name = "update_time")
	private LocalDateTime updateTime;

	@PrePersist
	public void prePersist() {
		LocalDateTime now = LocalDateTime.now();
		this.createTime = now;
		this.updateTime = now;
	}

	@PreUpdate
	public void preUpdate() {
		this.updateTime = LocalDateTime.now();
	}
}
