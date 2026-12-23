package com.tongxin.smartmall.domain.vo.rma;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RefundTimelineVo {
	private LocalDateTime time;
	private Byte status;
	private String remark;
}
