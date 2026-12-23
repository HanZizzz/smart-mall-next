package com.tongxin.smartmall.service.impl;

import com.tongxin.smartmall.mapper.orderMapper.OrderInfoRepository;
import com.tongxin.smartmall.mapper.orderMapper.OrderItemRepository;
import com.tongxin.smartmall.mapper.userMapper.UserAddressRepository;
import com.tongxin.smartmall.service.statemachine.OrderStateMachine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 订单服务测试类
 */
public class OrderServiceImplTest {

    @InjectMocks
    private OrderServiceImpl orderService;

    @Mock
    private OrderInfoRepository orderInfoRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private UserAddressRepository userAddressRepository;

    @Mock
    private OrderStateMachine orderStateMachine;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试订单号生成方法
     */
    @Test
    void testGenerateOrderNo() {
        // 反射调用私有方法
        try {
            java.lang.reflect.Method method = OrderServiceImpl.class.getDeclaredMethod("generateOrderNo");
            method.setAccessible(true);
            String orderNo = (String) method.invoke(orderService);
            
            // 验证订单号格式
            assertNotNull(orderNo);
            assertTrue(orderNo.startsWith("ORD"));
            assertTrue(orderNo.length() > 10);
            System.out.println("生成的订单号: " + orderNo);
            System.out.println("订单号长度: " + orderNo.length());
        } catch (Exception e) {
            e.printStackTrace();
            fail("订单号生成失败: " + e.getMessage());
        }
    }


}
