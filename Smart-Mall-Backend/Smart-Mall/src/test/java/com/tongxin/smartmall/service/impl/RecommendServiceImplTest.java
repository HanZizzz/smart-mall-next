package com.tongxin.smartmall.service.impl;

import com.tongxin.smartmall.domain.entity.ItemSimilarity;
import com.tongxin.smartmall.domain.entity.UserProfile;
import com.tongxin.smartmall.domain.model.UserBehavior;
import com.tongxin.smartmall.mapper.productMapper.ProductMapper;
import com.tongxin.smartmall.mapper.productMapper.ProductTagMapper;
import com.tongxin.smartmall.mapper.recommend.ItemSimilarityMapper;
import com.tongxin.smartmall.mapper.recommend.UserProfileMapper;
import com.tongxin.smartmall.service.UserBehaviorService;
import com.tongxin.smartmall.utils.SimilarityCalcUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 推荐服务测试类
 */
class RecommendServiceImplTest {

    @InjectMocks
    private RecommendServiceImpl recommendService;

    @Mock
    private UserBehaviorService userBehaviorService;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private ProductTagMapper productTagMapper;

    @Mock
    private UserProfileMapper userProfileMapper;

    @Mock
    private ItemSimilarityMapper itemSimilarityMapper;

    @Mock
    private SimilarityCalcUtil similarityCalculator;

    @Mock
    private com.tongxin.smartmall.service.recommend.cache.RecommendCacheService recommendCacheService;

    @Mock
    private com.tongxin.smartmall.config.RecommendCacheProperties recommendCacheProperties;

    @Mock
    private com.tongxin.smartmall.service.recommend.mf.RecommendMfService recommendMfService;

    @Mock
    private com.tongxin.smartmall.service.recommend.embedding.ProductEmbeddingRecallService productEmbeddingRecallService;

    @Mock
    private com.tongxin.smartmall.service.recommend.ab.RecommendAbExperimentService abExperimentService;

    @Mock
    private com.tongxin.smartmall.service.recommend.eval.RecommendExposureService exposureService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        com.tongxin.smartmall.config.RecommendCacheProperties.Blend blend =
                new com.tongxin.smartmall.config.RecommendCacheProperties.Blend();
        when(recommendCacheProperties.getBlend()).thenReturn(blend);
        when(recommendCacheProperties.getMf()).thenReturn(new com.tongxin.smartmall.config.RecommendCacheProperties.Mf());
        when(abExperimentService.assignVariant(any())).thenReturn("A");
        when(abExperimentService.useMfEnhancement(any())).thenReturn(false);
    }

    /**
     * 测试构建用户-商品评分矩阵
     */
    @Test
    void testBuildUserProductScoreMatrix() {
        // 准备测试数据
        List<UserBehavior> behaviors = new ArrayList<>();
        behaviors.add(createUserBehavior(1L, 101L, 5)); // 购买
        behaviors.add(createUserBehavior(1L, 102L, 3)); // 收藏
        behaviors.add(createUserBehavior(2L, 101L, 4)); // 购物车
        behaviors.add(createUserBehavior(2L, 103L, 5)); // 购买

        // 模拟行为服务返回
        when(userBehaviorService.listValidBehaviors()).thenReturn(behaviors);

        // 调用方法
        Map<Long, Map<Long, Double>> matrix = recommendService.buildUserProductScoreMatrix();

        // 验证结果
        assertNotNull(matrix);
        assertEquals(2, matrix.size());
        assertTrue(matrix.containsKey(1L));
        assertTrue(matrix.containsKey(2L));
        assertEquals(2, matrix.get(1L).size());
        assertEquals(2, matrix.get(2L).size());
        assertTrue(matrix.get(1L).containsKey(101L));
        assertTrue(matrix.get(1L).containsKey(102L));
        assertTrue(matrix.get(2L).containsKey(101L));
        assertTrue(matrix.get(2L).containsKey(103L));
    }

    /**
     * 测试获取相似用户
     */
    @Test
    void testGetTopNSimilarUsers() {
        // 准备测试数据
        Map<Long, Map<Long, Double>> matrix = new HashMap<>();
        matrix.put(1L, Map.of(101L, 5.0, 102L, 3.0));
        matrix.put(2L, Map.of(101L, 4.0, 103L, 5.0));
        matrix.put(3L, Map.of(101L, 5.0, 102L, 4.0));

        // 模拟相似度计算
        when(similarityCalculator.cosineSimilarity(anyMap(), anyMap())).thenReturn(0.8, 0.9);

        // 模拟行为服务和矩阵构建
        when(userBehaviorService.listValidBehaviors()).thenReturn(new ArrayList<>());

        // 调用方法
        Map<Long, Double> similarUsers = recommendService.getTopNSimilarUsers(1L, 2);

        // 验证结果
        assertNotNull(similarUsers);
    }

    /**
     * 测试基于用户协同过滤的推荐
     */
    @Test
    void testRecommendByUserCF() {
        // 准备测试数据
        Map<Long, Double> similarUsers = Map.of(2L, 0.9, 3L, 0.8);
        Set<Long> interactedProducts = Set.of(101L);
        Map<Long, Map<Long, Double>> matrix = new HashMap<>();
        matrix.put(2L, Map.of(102L, 4.0, 103L, 5.0));
        matrix.put(3L, Map.of(102L, 5.0, 104L, 4.0));

        // 模拟行为服务和矩阵构建
        when(userBehaviorService.listInteractedProductIds(1L)).thenReturn(interactedProducts);
        when(userBehaviorService.listValidBehaviors()).thenReturn(new ArrayList<>());
        when(similarityCalculator.cosineSimilarity(anyMap(), anyMap())).thenReturn(0.9, 0.8);

        // 调用方法
        List<Long> recommendedProducts = recommendService.recommendByUserCF(1L, 3);

        // 验证结果
        assertNotNull(recommendedProducts);
    }

    /**
     * 测试基于商品协同过滤的推荐
     */
    @Test
    void testRecommendByItemCF() {
        // 准备测试数据
        Set<Long> interactedProducts = Set.of(101L, 102L);
        Map<Long, Double> similarProducts1 = Map.of(103L, 0.9, 104L, 0.8);
        Map<Long, Double> similarProducts2 = Map.of(103L, 0.8, 105L, 0.7);

        // 模拟行为服务和矩阵构建
        when(userBehaviorService.listInteractedProductIds(1L)).thenReturn(interactedProducts);
        when(userBehaviorService.listValidBehaviors()).thenReturn(new ArrayList<>());
        when(similarityCalculator.cosineSimilarity(anyMap(), anyMap())).thenReturn(0.9, 0.8, 0.8, 0.7);

        // 调用方法
        List<Long> recommendedProducts = recommendService.recommendByItemCF(1L, 3);

        // 验证结果
        assertNotNull(recommendedProducts);
    }

    /**
     * 测试基于用户画像的推荐
     */
    @Test
    void testRecommendByUserProfile() {
        // 准备测试数据
        List<UserProfile> topTags = new ArrayList<>();
        UserProfile profile1 = mock(UserProfile.class);
        when(profile1.getTagWeight()).thenReturn(new BigDecimal(0.9));
        when(profile1.getTag()).thenReturn(mock(com.tongxin.smartmall.domain.entity.TagDictionary.class));
        when(profile1.getTag().getId()).thenReturn(1L);
        topTags.add(profile1);

        UserProfile profile2 = mock(UserProfile.class);
        when(profile2.getTagWeight()).thenReturn(new BigDecimal(0.7));
        when(profile2.getTag()).thenReturn(mock(com.tongxin.smartmall.domain.entity.TagDictionary.class));
        when(profile2.getTag().getId()).thenReturn(2L);
        topTags.add(profile2);

        Set<Long> productIds1 = Set.of(101L, 102L, 103L);
        Set<Long> productIds2 = Set.of(104L, 105L);

        // 模拟数据访问
        when(userProfileMapper.selectTopNTagIdsByUser(1L, 5)).thenReturn(List.of(1L, 2L));
        when(userProfileMapper.selectTopNByUser(1L, 5)).thenReturn(topTags);
        when(productTagMapper.selectProductIdsByTagId(1L)).thenReturn(productIds1);
        when(productTagMapper.selectProductIdsByTagId(2L)).thenReturn(productIds2);

        // 调用方法
        List<Long> recommendedProducts = recommendService.recommendByUserProfile(1L, 3);

        // 验证结果
        assertNotNull(recommendedProducts);
        assertFalse(recommendedProducts.isEmpty());
        assertEquals(3, recommendedProducts.size());
    }

    /**
     * 测试相似商品推荐
     */
    @Test
    void testRecommendSimilarProducts() {
        // 准备测试数据
        List<ItemSimilarity> similarities = new ArrayList<>();
        ItemSimilarity similarity1 = mock(ItemSimilarity.class);
        when(similarity1.getSimilarityScore()).thenReturn(new BigDecimal(0.9));
        when(similarity1.getItemB()).thenReturn(mock(com.tongxin.smartmall.domain.entity.Product.class));
        when(similarity1.getItemB().getId()).thenReturn(102L);
        similarities.add(similarity1);

        ItemSimilarity similarity2 = mock(ItemSimilarity.class);
        when(similarity2.getSimilarityScore()).thenReturn(new BigDecimal(0.8));
        when(similarity2.getItemB()).thenReturn(mock(com.tongxin.smartmall.domain.entity.Product.class));
        when(similarity2.getItemB().getId()).thenReturn(103L);
        similarities.add(similarity2);

        // 模拟数据访问
        when(itemSimilarityMapper.selectByItemAId(101L)).thenReturn(similarities);

        // 调用方法
        List<Long> recommendedProducts = recommendService.recommendSimilarProducts(101L, 2);

        // 验证结果
        assertNotNull(recommendedProducts);
        assertEquals(2, recommendedProducts.size());
        assertEquals(102L, recommendedProducts.get(0));
        assertEquals(103L, recommendedProducts.get(1));
    }

    /**
     * 测试热门商品推荐
     */
    @Test
    void testGetHotProducts() {
        // 准备测试数据
        List<Long> hotProductIds = List.of(101L, 102L, 103L);

        // 模拟数据访问
        when(productMapper.selectTopNSalesProducts(3)).thenReturn(hotProductIds);
        when(recommendCacheService.getHot(3)).thenReturn(java.util.Optional.empty());

        // 调用方法
        List<Long> result = recommendService.getHotProducts(3);

        // 验证结果
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(hotProductIds, result);
    }

    /**
     * 测试Jaccard相似度计算
     */
    @Test
    void testCalculateJaccardSimilarity() {
        // 准备测试数据
        Set<Long> setA = Set.of(1L, 2L, 3L);
        Set<Long> setB = Set.of(2L, 3L, 4L);

        // 调用方法（通过反射获取私有方法）
        try {
            java.lang.reflect.Method method = RecommendServiceImpl.class.getDeclaredMethod("calculateJaccardSimilarity", Set.class, Set.class);
            method.setAccessible(true);
            BigDecimal result = (BigDecimal) method.invoke(recommendService, setA, setB);

            // 验证结果
            assertNotNull(result);
            assertEquals(new BigDecimal("0.5000"), result);
        } catch (Exception e) {
            e.printStackTrace();
            fail("反射调用失败");
        }
    }

    /**
     * 创建用户行为对象
     */
    private UserBehavior createUserBehavior(Long userId, Long productId, int score) {
        UserBehavior behavior = new UserBehavior();
        behavior.setUserId(userId);
        behavior.setProductId(productId);
        behavior.setBehaviorScore(score);
        return behavior;
    }
}
