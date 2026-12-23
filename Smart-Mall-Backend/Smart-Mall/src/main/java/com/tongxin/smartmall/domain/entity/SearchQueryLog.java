package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "search_query_log")
@NoArgsConstructor
@AllArgsConstructor
public class SearchQueryLog {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id")
	private Long userId;

	private String keyword;

	@Column(name = "expanded_keyword")
	private String expandedKeyword;

	@Column(name = "result_count")
	private Integer resultCount = 0;

	@Column(name = "client_ip")
	private String clientIp;

	private LocalDateTime createTime;
}
