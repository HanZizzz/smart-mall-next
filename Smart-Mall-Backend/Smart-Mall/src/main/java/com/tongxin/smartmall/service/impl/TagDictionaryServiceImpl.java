package com.tongxin.smartmall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tongxin.smartmall.domain.entity.TagDictionary;
import com.tongxin.smartmall.domain.bo.tag.TagDictionaryQueryBo;
import com.tongxin.smartmall.domain.bo.tag.TagTreeQueryBo;
import com.tongxin.smartmall.domain.vo.TagTreeVo;
import com.tongxin.smartmall.mapper.dictionaryMapper.TagDictionaryMapper;
import com.tongxin.smartmall.service.ITagDictionaryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Title: TagDictionaryServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/3/11 09:30
 * @Description: 标签字典服务实现类
 */
@Slf4j
@Service
public class TagDictionaryServiceImpl extends ServiceImpl<TagDictionaryMapper, TagDictionary> implements ITagDictionaryService {

    @Override
    public IPage<TagDictionary> pageTagDictionaryList(TagDictionaryQueryBo queryBo) {
        // 构建分页对象
        Page<TagDictionary> page = new Page<>(queryBo.getPageNum(), queryBo.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<TagDictionary> queryWrapper = new LambdaQueryWrapper<>();

        // 标签类型筛选
        if (queryBo.getTagType() != null && !queryBo.getTagType().isEmpty()) {
            queryWrapper.eq(TagDictionary::getTagType, queryBo.getTagType());
        }

        // 标签名称模糊查询
        if (queryBo.getTagName() != null && !queryBo.getTagName().isEmpty()) {
            queryWrapper.like(TagDictionary::getTagName, queryBo.getTagName());
        }

        // 只查询启用状态的标签
        queryWrapper.eq(TagDictionary::getStatus, (byte) 1);

        // 按创建时间倒序
        queryWrapper.orderByDesc(TagDictionary::getCreateTime);

        // 调用Mapper查询
        IPage<TagDictionary> tagPage = baseMapper.selectPage(page, queryWrapper);

        log.info("标签字典分页查询成功：页码={}, 页大小={}, 总条数={}, 标签类型={}, 标签名称={}",
                queryBo.getPageNum(), queryBo.getPageSize(), tagPage.getTotal(), queryBo.getTagType(), queryBo.getTagName());

        return tagPage;
    }

    @Override
    public List<TagDictionary> getTagsByType(String tagType) {
        // 构建查询条件
        LambdaQueryWrapper<TagDictionary> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TagDictionary::getTagType, tagType);
        queryWrapper.eq(TagDictionary::getStatus, (byte) 1);
        queryWrapper.orderByAsc(TagDictionary::getTagLevel, TagDictionary::getTagName);

        // 调用Mapper查询
        List<TagDictionary> tags = baseMapper.selectList(queryWrapper);

        log.info("根据类型查询标签成功：类型={}, 标签数量={}", tagType, tags.size());

        return tags;
    }

    @Override
    public TagDictionary getTagById(Long tagId) {
        return baseMapper.selectById(tagId);
    }

    @Override
    public boolean addTag(TagDictionary tagDictionary) {
        LocalDateTime now = LocalDateTime.now();
        tagDictionary.setCreateTime(now);
        tagDictionary.setUpdateTime(now);
        tagDictionary.setStatus((byte) 1); // 默认启用

        boolean result = save(tagDictionary);

        if (result) {
            log.info("新增标签成功：标签ID={}, 标签名称={}", tagDictionary.getId(), tagDictionary.getTagName());
        } else {
            log.error("新增标签失败：标签信息={}", tagDictionary);
        }

        return result;
    }

    @Override
    public boolean updateTag(TagDictionary tagDictionary) {
        tagDictionary.setUpdateTime(LocalDateTime.now());

        boolean result = updateById(tagDictionary);

        if (result) {
            log.info("修改标签成功：标签ID={}, 标签名称={}", tagDictionary.getId(), tagDictionary.getTagName());
        } else {
            log.error("修改标签失败：标签信息={}", tagDictionary);
        }

        return result;
    }

    @Override
    public boolean deleteTag(Long tagId) {
        boolean result = removeById(tagId);

        if (result) {
            log.info("删除标签成功：标签ID={}", tagId);
        } else {
            log.error("删除标签失败：标签ID={}", tagId);
        }

        return result;
    }

    @Override
    public List<TagTreeVo> getTagTree(TagTreeQueryBo queryBo) {
        String tagType = queryBo.getTagType();
        // 构建查询条件
        LambdaQueryWrapper<TagDictionary> queryWrapper = new LambdaQueryWrapper<>();
        if (tagType != null && !tagType.isEmpty()) {
            queryWrapper.eq(TagDictionary::getTagType, tagType);
        }
        queryWrapper.eq(TagDictionary::getStatus, (byte) 1);
        queryWrapper.orderByAsc(TagDictionary::getTagLevel, TagDictionary::getTagName);

        // 调用Mapper查询
        List<TagDictionary> tags = baseMapper.selectList(queryWrapper);

        // 转换为树型结构
        List<TagTreeVo> treeVoList = new ArrayList<>();

        // 先将所有标签转换为TagTreeVo
        List<TagTreeVo> allTagVoList = tags.stream().map(tag -> {
            TagTreeVo vo = new TagTreeVo();
            BeanUtils.copyProperties(tag, vo);
            vo.setChildren(new ArrayList<>());
            return vo;
        }).collect(Collectors.toList());

        // 构建标签ID到TagTreeVo的映射
        Map<Long, TagTreeVo> tagMap = allTagVoList.stream()
                .collect(Collectors.toMap(TagTreeVo::getId, vo -> vo));

        // 构建树型结构
        for (TagTreeVo vo : allTagVoList) {
            Long parentTagId = vo.getParentTagId();
            if (parentTagId == null || parentTagId == 0) {
                // 根节点
                treeVoList.add(vo);
            } else {
                // 子节点，添加到父节点的children中
                TagTreeVo parentVo = tagMap.get(parentTagId);
                if (parentVo != null) {
                    parentVo.getChildren().add(vo);
                }
            }
        }

        log.info("查询标签树型结构成功：类型={}, 根节点数量={}, IP={}", tagType, treeVoList.size(), queryBo.getIp());

        return treeVoList;
    }
}