package com.tongxin.smartmall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tongxin.smartmall.domain.entity.TagDictionary;
import com.tongxin.smartmall.domain.bo.tag.TagDictionaryQueryBo;
import com.tongxin.smartmall.domain.bo.tag.TagTreeQueryBo;
import com.tongxin.smartmall.domain.vo.TagTreeVo;

import java.util.List;

/**
 * @Title: ITagDictionaryService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/3/11 09:30
 * @Description: 标签字典服务接口
 */
public interface ITagDictionaryService extends IService<TagDictionary> {

    /**
     * 分页查询标签字典列表
     * @param queryBo 查询条件
     * @return 分页结果
     */
    IPage<TagDictionary> pageTagDictionaryList(TagDictionaryQueryBo queryBo);

    /**
     * 查询标签树型结构
     * @param queryBo 查询参数
     * @return 标签树型结构
     */
    List<TagTreeVo> getTagTree(TagTreeQueryBo queryBo);

    /**
     * 根据标签类型查询所有标签
     * @param tagType 标签类型（"user"或"item"）
     * @return 标签列表
     */
    List<TagDictionary> getTagsByType(String tagType);

    /**
     * 根据标签ID查询标签信息
     * @param tagId 标签ID
     * @return 标签信息
     */
    TagDictionary getTagById(Long tagId);

    /**
     * 新增标签
     * @param tagDictionary 标签信息
     * @return 新增结果
     */
    boolean addTag(TagDictionary tagDictionary);

    /**
     * 修改标签
     * @param tagDictionary 标签信息
     * @return 修改结果
     */
    boolean updateTag(TagDictionary tagDictionary);

    /**
     * 删除标签
     * @param tagId 标签ID
     * @return 删除结果
     */
    boolean deleteTag(Long tagId);
}