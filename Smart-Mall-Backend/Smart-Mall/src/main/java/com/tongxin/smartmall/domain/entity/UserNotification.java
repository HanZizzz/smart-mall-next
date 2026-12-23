package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user_notification")
@NoArgsConstructor
@AllArgsConstructor
public class UserNotification {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id")
	private Long userId;

	private String title;
	private String content;
	private Byte type = 1;

	@Column(name = "ref_no")
	private String refNo;

	@Column(name = "read_flag")
	private Byte readFlag = 0;

	private LocalDateTime createTime;
}
