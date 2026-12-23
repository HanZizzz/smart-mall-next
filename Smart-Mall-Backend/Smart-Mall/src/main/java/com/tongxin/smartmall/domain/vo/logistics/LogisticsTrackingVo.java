package com.tongxin.smartmall.domain.vo.logistics;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class LogisticsTrackingVo {
	private String orderNo;
	private String carrierCode;
	private String carrierName;
	private String trackingNo;
	private Byte status;
	private LocalDate etaDate;
	private List<LogisticsTraceVo> traces = new ArrayList<>();
}
