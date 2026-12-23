package com.tongxin.smartmall.service.impl;

import com.tongxin.smartmall.common.constants.BehaviourConst;
import com.tongxin.smartmall.domain.entity.*;
import com.tongxin.smartmall.domain.model.UserBehavior;
import com.tongxin.smartmall.mapper.dictionaryMapper.TagDictionaryMapper;
import com.tongxin.smartmall.mapper.orderMapper.OrderInfoMapper;
import com.tongxin.smartmall.mapper.recommend.UserItemInteractionMapper;
import com.tongxin.smartmall.mapper.recommend.UserProfileMapper;
import com.tongxin.smartmall.mapper.recommend.UserItemInteractionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

/**
 * 用户行为服务测试类
 */
class UserBehaviorServiceImplTest {

    @InjectMocks
    private UserBehaviorServiceImpl userBehaviorService;

    @Mock
    private UserItemInteractionMapper interactionMapper;

    @Mock
    private UserItemInteractionRepository userItemInteractionRepository;

    @Mock
    private UserProfileMapper userProfileMapper;

    @Mock
    private TagDictionaryMapper tagDictionaryMapper;

    @Mock
    private OrderInfoMapper orderInfoMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试记录用户行为
     */
    @Test
    void testRecordBehavior() {
        // 准备测试数据
        Long userId = 1L;
        Long productId = 101L;
        String behaviorType = "browse";
        int score = 0;

        // 模拟数据访问
        when(interactionMapper.selectExist(userId, productId, (byte) 1)).thenReturn(null);

        // 调用方法
        userBehaviorService.recordBehavior(userId, productId, behaviorType, score);

        // 验证结果
        verify(interactionMapper, times(1)).insertNative(anyLong(), anyLong(), anyByte(), anyByte(), any());
    }

    /**
     * 测试获取用户已交互的商品ID列表
     */
    @Test
    void testListInteractedProductIds() {
        // 准备测试数据
        Long userId = 1L;
        Set<Long> expectedProductIds = Set.of(101L, 102L);

        // 模拟数据访问
        when(userItemInteractionRepository.findInteractedProductIdsByUserId(userId)).thenReturn(expectedProductIds);

        // 调用方法
        Set<Long> result = userBehaviorService.listInteractedProductIds(userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(101L));
        assertTrue(result.contains(102L));
    }

    /**
     * 测试获取有效用户行为列表
     */
    @Test
    void testListValidBehaviors() {
        // 准备测试数据
        List<UserItemInteraction> interactions = new ArrayList<>();
        UserItemInteraction interaction1 = mock(UserItemInteraction.class);
        User user1 = mock(User.class);
        when(user1.getId()).thenReturn(1L);
        when(interaction1.getUser()).thenReturn(user1);
        Product product1 = mock(Product.class);
        when(product1.getId()).thenReturn(101L);
        when(interaction1.getProduct()).thenReturn(product1);
        when(interaction1.getInteractionType()).thenReturn((byte) 1);
        when(interaction1.getInteractionScore()).thenReturn((byte) 1);
        when(interaction1.getInteractionTime()).thenReturn(LocalDateTime.now().minusDays(1));
        interactions.add(interaction1);

        UserItemInteraction interaction2 = mock(UserItemInteraction.class);
        User user2 = mock(User.class);
        when(user2.getId()).thenReturn(1L);
        when(interaction2.getUser()).thenReturn(user2);
        Product product2 = mock(Product.class);
        when(product2.getId()).thenReturn(102L);
        when(interaction2.getProduct()).thenReturn(product2);
        when(interaction2.getInteractionType()).thenReturn((byte) 3);
        when(interaction2.getInteractionScore()).thenReturn((byte) 5);
        when(interaction2.getInteractionTime()).thenReturn(LocalDateTime.now().minusDays(2));
        interactions.add(interaction2);

        // 模拟数据访问
        when(userItemInteractionRepository.findAllValidInteractions()).thenReturn(interactions);

        // 调用方法
        List<UserBehavior> result = userBehaviorService.listValidBehaviors();

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    /**
     * 测试更新用户画像
     */

}
