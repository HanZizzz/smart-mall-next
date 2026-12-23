package com.tongxin.smartmall.domain.vo.logistics;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LogisticsTraceVo {
	private LocalDateTime traceTime;
	private String location;
	private String description;
}
