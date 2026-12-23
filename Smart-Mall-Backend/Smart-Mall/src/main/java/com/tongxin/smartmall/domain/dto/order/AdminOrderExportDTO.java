package com.tongxin.smartmall.domain.dto.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Title: AdminOrderExportDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.order
 * @Date: 2026/4/20
 * @Description: 管理员导出订单筛选DTO
 */
@Data
@Schema(name = "AdminOrderExportDTO", description = "管理员导出订单筛选DTO")
public class AdminOrderExportDTO {

    @Schema(description = "商品ID列表（可选）")
    private List<Long> productId;

    @Schema(description = "订单号（支持模糊搜索）")
    private String orderNo;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "订单状态")
    private Byte orderStatus;

    @Schema(description = "支付状态：0未支付，1已支付，2失败")
    private Byte payStatus;

    @Schema(description = "支付时间起（yyyy-MM-dd HH:mm:ss）")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paidTimeStart;

    @Schema(description = "支付时间止（yyyy-MM-dd HH:mm:ss）")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paidTimeEnd;

    @Schema(description = "创建时间起（yyyy-MM-dd HH:mm:ss）")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTimeStart;

    @Schema(description = "创建时间止（yyyy-MM-dd HH:mm:ss）")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTimeEnd;
}
