package com.tongxin.smartmall.domain.vo.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

/**
 * @Description: 管理端趋势图表响应VO
 */
@Data
@Schema(description = "管理端趋势图表响应VO")
public class DashboardTrendVo {

    @Schema(description = "日期列表（X轴，如 ['04-12', '04-13']）")
    private List<String> dates;

    @Schema(description = "对应日期的数值列表（Y轴）")
    private List<Long> values;

}
