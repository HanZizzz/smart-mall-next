package com.tongxin.smartmall.mapper.chatMapper;

import com.tongxin.smartmall.domain.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatRepository extends JpaRepository<Chat, Long> {

	List<Chat> findByUser_IdOrderByUpdateTimeDesc(Long userId);

	java.util.Optional<Chat> findByIdAndUser_Id(Long id, Long userId);
}
