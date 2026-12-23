package com.tongxin.smartmall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tongxin.smartmall.domain.entity.ProductTag;
import com.tongxin.smartmall.domain.bo.product.PdTagViewAdminBo;
import com.tongxin.smartmall.domain.bo.product.AssociateTagsBO;
import com.tongxin.smartmall.mapper.productMapper.ProductTagMapper;
import com.tongxin.smartmall.service.IProductTagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Title: ProductTagServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/3/10 22:30
 * @Description: 商品标签关联服务实现
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class ProductTagServiceImpl extends ServiceImpl<ProductTagMapper, ProductTag> implements IProductTagService {

    @Override
    public void associateTags(AssociateTagsBO bo) {
        // 参数校验
        if (bo == null || bo.getProductId() == null || bo.getTagIds() == null || bo.getTagIds().isEmpty()) {
            throw new IllegalArgumentException("商品ID和标签ID列表不能为空");
        }

        Long productId = bo.getProductId();
        List<Long> tagIds = bo.getTagIds();

        // 移除已存在的关联（避免重复）
        LambdaQueryWrapper<ProductTag> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ProductTag::getProductId, productId);
        queryWrapper.in(ProductTag::getTagId, tagIds);
        baseMapper.delete(queryWrapper);

        // 新增关联
        LocalDateTime now = LocalDateTime.now();
        for (Long tagId : tagIds) {
            ProductTag productTag = new ProductTag();
            productTag.setProductId(productId);
            productTag.setTagId(tagId);
            productTag.setCreateTime(now);
            productTag.setUpdateTime(now);
            baseMapper.insert(productTag);
        }

        log.info("商品[{}]成功关联标签：{}，共{}个标签，操作用户：{}", productId, tagIds, tagIds.size(), bo.getUserId());
    }

    @Override
    public void disassociateTags(AssociateTagsBO bo) {
        // 参数校验
        if (bo == null || bo.getProductId() == null || bo.getTagIds() == null || bo.getTagIds().isEmpty()) {
            throw new IllegalArgumentException("商品ID和标签ID列表不能为空");
        }

        Long productId = bo.getProductId();
        List<Long> tagIds = bo.getTagIds();

        // 移除关联
        LambdaQueryWrapper<ProductTag> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ProductTag::getProductId, productId);
        queryWrapper.in(ProductTag::getTagId, tagIds);
        int deleteCount = baseMapper.delete(queryWrapper);

        log.info("商品[{}]成功移除标签关联：{}，共移除{}个标签，操作用户：{}", productId, tagIds, deleteCount, bo.getUserId());
    }

    @Override
    public void clearTags(Long productId) {
        // 参数校验
        if (productId == null) {
            throw new IllegalArgumentException("商品ID不能为空");
        }

        // 清空关联
        LambdaQueryWrapper<ProductTag> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ProductTag::getProductId, productId);
        int deleteCount = baseMapper.delete(queryWrapper);

        log.info("商品[{}]成功清空所有标签关联，共移除{}个标签", productId, deleteCount);
    }

    @Override
    public IPage<ProductTag> pageProductTagList(PdTagViewAdminBo bo) {
        // 构建分页对象
        Page<ProductTag> page = new Page<>(bo.getPageNum(), bo.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<ProductTag> queryWrapper = new LambdaQueryWrapper<>();

        // 商品ID精确查询
        if (bo.getProductId() != null) {
            queryWrapper.eq(ProductTag::getProductId, bo.getProductId());
        }

        // 标签ID精确查询
        if (bo.getTagId() != null) {
            queryWrapper.eq(ProductTag::getTagId, bo.getTagId());
        }

        // 调用Mapper查询
        IPage<ProductTag> productTagPage = baseMapper.selectPage(page, queryWrapper);

        log.info("商品标签关联分页查询成功：页码={}, 页大小={}, 总条数={}, 筛选条件={}",
                bo.getPageNum(), bo.getPageSize(), productTagPage.getTotal(), bo);

        return productTagPage;
    }

    @Override
    public List<ProductTag> getAllAvailableTags(String type, Long id) {
        // 参数校验
        if (type == null || id == null) {
            throw new IllegalArgumentException("筛选类型和关联ID不能为空");
        }

        // 构建查询条件
        LambdaQueryWrapper<ProductTag> queryWrapper = new LambdaQueryWrapper<>();

        // 根据类型筛选
        if ("item".equals(type)) {
            queryWrapper.eq(ProductTag::getProductId, id);
        } else if ("user".equals(type)) {
            // 这里假设用户ID存储在ProductTag的某个字段中，实际需要根据业务调整
            // queryWrapper.eq(ProductTag::getUserId, id);
            throw new UnsupportedOperationException("用户可用标签筛选功能尚未实现");
        } else {
            throw new IllegalArgumentException("不支持的筛选类型：" + type);
        }

        // 调用Mapper查询
        List<ProductTag> productTags = baseMapper.selectList(queryWrapper);

        log.info("获取可用标签成功：类型={}, 关联ID={}, 标签数量={}", type, id, productTags.size());

        return productTags;
    }
}