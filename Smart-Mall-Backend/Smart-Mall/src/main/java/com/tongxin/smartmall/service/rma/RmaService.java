package com.tongxin.smartmall.service.rma;

import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.domain.entity.RefundRecord;
import com.tongxin.smartmall.domain.vo.rma.RefundTimelineVo;
import com.tongxin.smartmall.mapper.rmaMapper.RefundRecordRepository;
import com.tongxin.smartmall.service.OrderService;
import com.tongxin.smartmall.service.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RmaService {

	private final OrderService orderService;
	private final RefundRecordRepository refundRecordRepository;
	private final NotificationService notificationService;

	@Transactional(rollbackFor = Exception.class)
	public OrderInfo applyRefund(String orderNo, Long userId, BigDecimal refundAmount, String reason) {
		OrderInfo order = orderService.applyRefund(orderNo, userId, refundAmount, reason);
		RefundRecord record = new RefundRecord();
		record.setOrderNo(orderNo);
		record.setUserId(userId);
		record.setRefundAmount(refundAmount);
		record.setReason(reason);
		record.setStatus((byte) 0);
		record.setCreateTime(LocalDateTime.now());
		record.setUpdateTime(LocalDateTime.now());
		refundRecordRepository.save(record);
		notificationService.notifyOrderEvent(userId, orderNo, "退款申请已提交", "您的退款申请正在审核，订单号：" + orderNo);
		return order;
	}

	@Transactional(rollbackFor = Exception.class)
	public OrderInfo processRefund(String orderNo, Long merchantId, boolean approved, String remark) {
		OrderInfo order = orderService.processRefund(orderNo, merchantId, approved);
		refundRecordRepository.findTopByOrderNoOrderByCreateTimeDesc(orderNo).ifPresent(record -> {
			record.setStatus(approved ? (byte) 1 : (byte) 2);
			record.setMerchantRemark(remark);
			record.setOperatorId(merchantId);
			record.setUpdateTime(LocalDateTime.now());
			refundRecordRepository.save(record);
		});
		if (order.getUserId() != null) {
			String title = approved ? "退款已通过" : "退款被拒绝";
			notificationService.notifyOrderEvent(order.getUserId(), orderNo, title,
					approved ? "商家已同意退款" : "商家拒绝了退款：" + (remark != null ? remark : ""));
		}
		return order;
	}

	public List<RefundTimelineVo> getTimeline(String orderNo) {
		List<RefundTimelineVo> list = new ArrayList<>();
		for (RefundRecord r : refundRecordRepository.findByOrderNoOrderByCreateTimeAsc(orderNo)) {
			RefundTimelineVo vo = new RefundTimelineVo();
			vo.setTime(r.getUpdateTime() != null ? r.getUpdateTime() : r.getCreateTime());
			vo.setStatus(r.getStatus());
			vo.setRemark(switch (r.getStatus()) {
				case 0 -> "用户提交退款申请：" + r.getReason();
				case 1 -> "商家同意退款";
				case 2 -> "商家拒绝：" + (r.getMerchantRemark() != null ? r.getMerchantRemark() : "");
				case 3 -> "退款已完成";
				default -> "";
			});
			list.add(vo);
		}
		return list;
	}
}
