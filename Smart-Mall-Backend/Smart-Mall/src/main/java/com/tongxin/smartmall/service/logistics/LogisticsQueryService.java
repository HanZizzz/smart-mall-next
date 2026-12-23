package com.tongxin.smartmall.service.logistics;

import com.tongxin.smartmall.domain.entity.Logistics;
import com.tongxin.smartmall.domain.entity.LogisticsTrace;
import com.tongxin.smartmall.domain.vo.logistics.LogisticsTrackingVo;
import com.tongxin.smartmall.domain.vo.logistics.LogisticsTraceVo;
import com.tongxin.smartmall.mapper.logisticsMapper.LogisticsRepository;
import com.tongxin.smartmall.mapper.logisticsMapper.LogisticsTraceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LogisticsQueryService {

	private final LogisticsRepository logisticsRepository;
	private final LogisticsTraceRepository logisticsTraceRepository;

	@Transactional(rollbackFor = Exception.class)
	public Logistics ensureForShipment(String orderNo, String trackingNo) {
		return logisticsRepository.findByOrderNo(orderNo).orElseGet(() -> {
			Logistics lg = new Logistics();
			lg.setOrderNo(orderNo);
			lg.setTrackingNo(trackingNo);
			lg.setCarrierCode("MOCK");
			lg.setCarrierName("Smart Mall Express");
			lg.setStatus((byte) 0);
			lg.setEtaDate(LocalDate.now().plusDays(3));
			lg.setCreateTime(LocalDateTime.now());
			lg.setUpdateTime(LocalDateTime.now());
			lg = logisticsRepository.save(lg);
			seedMockTraces(lg, trackingNo);
			return lg;
		});
	}

	public LogisticsTrackingVo getTracking(String orderNo) {
		Logistics lg = logisticsRepository.findByOrderNo(orderNo).orElse(null);
		if (lg == null) {
			return null;
		}
		LogisticsTrackingVo vo = new LogisticsTrackingVo();
		vo.setOrderNo(lg.getOrderNo());
		vo.setCarrierCode(lg.getCarrierCode());
		vo.setCarrierName(lg.getCarrierName());
		vo.setTrackingNo(lg.getTrackingNo());
		vo.setStatus(lg.getStatus());
		vo.setEtaDate(lg.getEtaDate());
		List<LogisticsTraceVo> traces = new ArrayList<>();
		for (LogisticsTrace t : logisticsTraceRepository.findByLogisticsIdOrderByTraceTimeDesc(lg.getId())) {
			LogisticsTraceVo tv = new LogisticsTraceVo();
			tv.setTraceTime(t.getTraceTime());
			tv.setLocation(t.getLocation());
			tv.setDescription(t.getDescription());
			traces.add(tv);
		}
		vo.setTraces(traces);
		return vo;
	}

	private void seedMockTraces(Logistics lg, String trackingNo) {
		LocalDateTime now = LocalDateTime.now();
		saveTrace(lg.getId(), now.minusHours(2), "Origin Hub", "Shipment picked up, tracking " + trackingNo);
		saveTrace(lg.getId(), now.minusHours(1), "Transit Center", "In transit to destination city");
		saveTrace(lg.getId(), now, "Local Facility", "Out for delivery (ETA mock +3 days)");
	}

	private void saveTrace(Long logisticsId, LocalDateTime time, String location, String desc) {
		LogisticsTrace t = new LogisticsTrace();
		t.setLogisticsId(logisticsId);
		t.setTraceTime(time);
		t.setLocation(location);
		t.setDescription(desc);
		t.setCreateTime(LocalDateTime.now());
		logisticsTraceRepository.save(t);
	}
}
