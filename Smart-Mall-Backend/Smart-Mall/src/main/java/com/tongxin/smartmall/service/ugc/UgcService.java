package com.tongxin.smartmall.service.ugc;

import com.tongxin.smartmall.common.constants.OrderStatusConstant;
import com.tongxin.smartmall.domain.entity.ProductQa;
import com.tongxin.smartmall.domain.entity.ProductComment;
import com.tongxin.smartmall.mapper.orderMapper.OrderItemRepository;
import com.tongxin.smartmall.mapper.productMapper.ProductCommentRepository;
import com.tongxin.smartmall.mapper.ugcMapper.ProductQaRepository;
import com.tongxin.smartmall.service.UserBehaviorService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UgcService {

	private final ProductQaRepository productQaRepository;
	private final ProductCommentRepository productCommentRepository;
	private final OrderItemRepository orderItemRepository;
	private final UserBehaviorService userBehaviorService;

	public Page<ProductQa> listQa(Long productId, int pageNum, int pageSize) {
		return productQaRepository.findByProductIdAndStatusInOrderByCreateTimeDesc(
				productId, List.of((byte) 0, (byte) 1), PageRequest.of(Math.max(pageNum - 1, 0), pageSize));
	}

	@Transactional(rollbackFor = Exception.class)
	public ProductQa askQuestion(Long userId, Long productId, String question) {
		ProductQa qa = new ProductQa();
		qa.setUserId(userId);
		qa.setProductId(productId);
		qa.setQuestion(question);
		qa.setStatus((byte) 0);
		qa.setCreateTime(LocalDateTime.now());
		return productQaRepository.save(qa);
	}

	@Transactional(rollbackFor = Exception.class)
	public ProductQa answerQuestion(Long qaId, Long answerUserId, String answer) {
		ProductQa qa = productQaRepository.findById(qaId).orElseThrow(() -> new IllegalArgumentException("问答不存在"));
		qa.setAnswer(answer);
		qa.setAnswerUserId(answerUserId);
		qa.setStatus((byte) 1);
		qa.setAnswerTime(LocalDateTime.now());
		return productQaRepository.save(qa);
	}

	public boolean hasCompletedOrder(Long userId, Long productId) {
		return orderItemRepository.findByOrder_UserIdAndProductId(userId, productId).stream()
				.anyMatch(item -> item.getOrder() != null
						&& OrderStatusConstant.OrderStatusEnum.COMPLETED.getCode().byteValue()
						== item.getOrder().getOrderStatus());
	}

	@Transactional(rollbackFor = Exception.class)
	public void recordCommentBehavior(Long userId, Long productId) {
		userBehaviorService.recordBehavior(userId, productId, "comment", 0);
	}

	@Transactional(rollbackFor = Exception.class)
	public ProductComment moderateComment(Long commentId, byte status) {
		ProductComment c = productCommentRepository.findById(commentId)
				.orElseThrow(() -> new IllegalArgumentException("评论不存在"));
		c.setStatus(status);
		c.setUpdateTime(LocalDateTime.now());
		return productCommentRepository.save(c);
	}
}
