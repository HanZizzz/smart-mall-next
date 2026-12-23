package com.tongxin.smartmall.domain.converter.user;

import com.tongxin.smartmall.domain.bo.user.UserCommentBO;
import com.tongxin.smartmall.domain.dto.user.UserCommentDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * @Title: DTOUserCommentBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.user
 * @Date: 2026/4/24 16:40
 * @Description: 用户评论DTO转BO转换器
 */
@Component
@RequiredArgsConstructor
public class DTOUserCommentBoConverter {

    /**
     * DTO转BO
     * @param dto 用户评论DTO
     * @param userId 用户ID
     * @param ip IP地址
     * @return 用户评论BO
     */
    public UserCommentBO dtoToBo(UserCommentDTO dto, Long userId, String ip) {
        UserCommentBO bo = new UserCommentBO();
        bo.setProductId(dto.getProductId());
        bo.setContent(dto.getContent());
        bo.setUserId(userId);
        bo.setIp(ip);
        bo.setCreateTime(LocalDateTime.now());
        return bo;
    }
}
