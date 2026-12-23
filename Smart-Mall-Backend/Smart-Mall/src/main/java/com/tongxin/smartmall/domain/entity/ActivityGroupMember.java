package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "activity_group_member")
@NoArgsConstructor
@AllArgsConstructor
public class ActivityGroupMember {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "group_id", nullable = false)
	private Long groupId;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "order_no", length = 32)
	private String orderNo;

	@Column(name = "join_time")
	private LocalDateTime joinTime = LocalDateTime.now();
}
