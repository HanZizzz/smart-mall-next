package com.tongxin.smartmall.domain.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;

/**
 * @Description: 管理端趋势图表请求DTO
 */
@Data
@Schema(description = "管理端趋势图表请求DTO")
public class DashboardTrendDTO {
    
    @Schema(description = "最近天数，默认7", example = "7")
    private Integer days = 7;
    
    @Schema(description = "开始日期 (可选)")
    private LocalDate startDate;
    
    @Schema(description = "结束日期 (可选)")
    private LocalDate endDate;

    @Schema(description = "时间粒度：day/week，默认day", example = "day")
    private String granularity = "day";

    @Schema(description = "统计模式：count(销量件数) / amount(销售额)，默认count", example = "count")
    private String mode = "count";
}
