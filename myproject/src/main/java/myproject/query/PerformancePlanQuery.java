package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "绩效计划查询")
@JsonIgnoreProperties(ignoreUnknown = true)
public class PerformancePlanQuery extends Query {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "计划名称")
    private String planname;
    @Schema(description = "考核年度")
    private String planyear;
    @Schema(description = "考核季度")
    private String planquarter;
    @Schema(description = "员工ID")
    private Long userid;
    @Schema(description = "员工姓名")
    private String username;
    @Schema(description = "状态")
    private String status;
}
