package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "绩效指标查询")
@JsonIgnoreProperties(ignoreUnknown = true)
public class PerformanceIndicatorQuery extends Query {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "指标名称")
    private String name;
    @Schema(description = "指标类型")
    private String indicatortype;
    @Schema(description = "指标级别")
    private String indicatorlevel;
    @Schema(description = "所属部门ID")
    private Long departmentid;
    @Schema(description = "状态")
    private String status;
}
