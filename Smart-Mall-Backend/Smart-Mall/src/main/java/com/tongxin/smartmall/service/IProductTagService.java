package com.tongxin.smartmall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tongxin.smartmall.domain.entity.ProductTag;
import com.tongxin.smartmall.domain.bo.product.PdTagViewAdminBo;
import com.tongxin.smartmall.domain.bo.product.AssociateTagsBO;

import java.util.List;

/**
 * @Title: IProductTagService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/3/10 22:30
 * @Description: 商品标签关联服务接口
 */
public interface IProductTagService extends IService<ProductTag> {

    /**
     * 给商品关联标签
     * @param bo 关联标签业务对象
     */
    void associateTags(AssociateTagsBO bo);

    /**
     * 移除商品的标签关联
     * @param bo 关联标签业务对象
     */
    void disassociateTags(AssociateTagsBO bo);

    /**
     * 清空商品的所有标签关联
     * @param productId 商品ID
     */
    void clearTags(Long productId);

    /**
     * 分页查询商品标签关联列表
     * @param bo 业务类bo
     * @return 分页VO结果
     */
    IPage<ProductTag> pageProductTagList(PdTagViewAdminBo bo);

    /**
     * 获取所有可用标签
     * @param type 筛选类型（"item"表示商品可用标签，"user"表示用户可用标签）
     * @param id 关联ID（商品ID或用户ID）
     * @return 标签列表
     */
    List<ProductTag> getAllAvailableTags(String type, Long id);
}