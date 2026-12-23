package com.tongxin.smartmall.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Title: TagTreeVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo
 * @Date: 2026/3/11 10:30
 * @Description: 标签树型结构VO
 */
@Data
public class TagTreeVo {
    private Long id;
    private String tagType;
    private String tagCode;
    private String tagName;
    private Byte tagLevel;
    private Long parentTagId;
    private Byte status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<TagTreeVo> children;
}