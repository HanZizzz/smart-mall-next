package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "product_qa")
@NoArgsConstructor
@AllArgsConstructor
public class ProductQa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "product_id")
	private Long productId;

	@Column(name = "user_id")
	private Long userId;

	private String question;
	private String answer;

	@Column(name = "answer_user_id")
	private Long answerUserId;

	private Byte status = 0;

	private LocalDateTime createTime;

	@Column(name = "answer_time")
	private LocalDateTime answerTime;
}
