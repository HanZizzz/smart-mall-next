package com.tongxin.smartmall.service.statemachine;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * @Title: StateTransitionContext
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.statemachine
 * @Date: 2026/3/5 21:08
 * @Description: 状态转换上下文
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StateTransitionContext {

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人类型（user/merchant/admin）
     */
    private String operatorType;

    /**
     * 操作人IP
     */
    private String operatorIp;

    /**
     * 操作原因/备注
     */
    private String remark;

    /**
     * 物流单号（发货时使用）
     */
    private String trackingNo;

    /**
     * 退款金额（退款时使用）
     */
    private java.math.BigDecimal refundAmount;

    /**
     * 退款原因（退款时使用）
     */
    private String refundReason;

    /**
     * 扩展属性
     */
    @Builder.Default
    private Map<String, Object> attributes = new HashMap<>();

    /**
     * 添加扩展属性
     */
    public void putAttribute(String key, Object value) {
        if (this.attributes == null) {
            this.attributes = new HashMap<>();
        }
        this.attributes.put(key, value);
    }

    /**
     * 获取扩展属性
     */
    @SuppressWarnings("unchecked")
    public <T> T getAttribute(String key) {
        if (this.attributes == null) {
            return null;
        }
        return (T) this.attributes.get(key);
    }

    /**
     * 获取扩展属性（带默认值）
     */
    @SuppressWarnings("unchecked")
    public <T> T getAttribute(String key, T defaultValue) {
        if (this.attributes == null) {
            return defaultValue;
        }
        Object value = this.attributes.get(key);
        return value != null ? (T) value : defaultValue;
    }
}
