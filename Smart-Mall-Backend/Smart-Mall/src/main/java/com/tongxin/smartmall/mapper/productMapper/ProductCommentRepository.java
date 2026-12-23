package com.tongxin.smartmall.mapper.productMapper;

import com.tongxin.smartmall.domain.entity.ProductComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @Title: ProductCommentRepository
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.productMapper
 * @Date: 2026/4/24 16:30
 * @Description: 商品评论Repository
 */
public interface ProductCommentRepository extends JpaRepository<ProductComment, Long> {
    
    /**
     * 根据用户id和商品id查询评论
     * @param userId 用户id
     * @param productId 商品id
     * @return 商品评论
     */
    ProductComment findByUserIdAndProductId(Long userId, Long productId);
    
    /**
     * 根据商品id查询评论列表
     * @param productId 商品id
     * @param pageable 分页参数
     * @return 评论列表
     */
    Page<ProductComment> findByProductId(Long productId, Pageable pageable);
}
