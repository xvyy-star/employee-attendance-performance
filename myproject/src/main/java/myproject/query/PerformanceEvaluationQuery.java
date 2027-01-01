package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "绩效评估查询")
@JsonIgnoreProperties(ignoreUnknown = true)
public class PerformanceEvaluationQuery extends Query {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "绩效计划ID")
    private Long planid;
    @Schema(description = "评估周期")
    private String evaluationperiod;
    @Schema(description = "被评估员工ID")
    private Long userid;
    @Schema(description = "被评估员工姓名")
    private String username;
    @Schema(description = "绩效等级")
    private String performancelevel;
    @Schema(description = "状态")
    private String status;
}
