package com.tongxin.smartmall.service.payment;

import com.alibaba.fastjson.JSONObject;
import com.tongxin.smartmall.common.constants.PaymentConstant;
import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.domain.entity.PaymentRecord;
import com.tongxin.smartmall.mapper.paymentMapper.PaymentRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 模拟支付：不调用第三方，直接记成功流水，便于后续替换为真实支付网关。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MockPaymentService {

	private final PaymentRecordRepository paymentRecordRepository;

	/**
	 * 记录一笔模拟支付成功流水，并返回持久化结果。
	 */
	public PaymentRecord recordMockSuccess(OrderInfo order, byte channel, Long payerUserId) {
		BigDecimal amount = order.getActualAmount() != null ? order.getActualAmount() : order.getTotalAmount();
		if (amount == null) {
			amount = BigDecimal.ZERO;
		}

		Long userId = payerUserId != null ? payerUserId : order.getUserId();
		String tradeNo = PaymentConstant.MOCK_TRADE_NO_PREFIX + order.getOrderNo() + "-"
				+ System.currentTimeMillis();

		JSONObject notify = new JSONObject();
		notify.put("mock", true);
		notify.put("channel", channel);
		notify.put("orderNo", order.getOrderNo());
		notify.put("amount", amount.toPlainString());

		PaymentRecord record = new PaymentRecord();
		record.setOrderNo(order.getOrderNo());
		record.setUserId(userId);
		record.setChannel(channel);
		record.setTradeNo(tradeNo);
		record.setAmount(amount);
		record.setStatus(PaymentConstant.RecordStatus.SUCCESS);
		record.setNotifyTime(LocalDateTime.now());
		record.setRawNotify(notify.toJSONString());

		PaymentRecord saved = paymentRecordRepository.save(record);
		log.info("模拟支付流水已写入 | orderNo={} | tradeNo={} | amount={}", order.getOrderNo(), tradeNo, amount);
		return saved;
	}
}
