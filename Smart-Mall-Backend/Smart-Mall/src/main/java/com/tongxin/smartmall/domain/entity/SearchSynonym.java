package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "search_synonym")
@NoArgsConstructor
@AllArgsConstructor
public class SearchSynonym {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String term;
	private String synonym;
	private Byte status = 1;
	private LocalDateTime createTime;
}
