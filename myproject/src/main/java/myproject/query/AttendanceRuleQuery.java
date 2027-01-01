package myproject.query;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;

@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "考勤规则查询")
@JsonIgnoreProperties(ignoreUnknown = true)
public class AttendanceRuleQuery extends Query {
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "规则名称")
    private String name;

    @Schema(description = "适用部门ID")
    private Long departmentid;

    @Schema(description = "适用部门名称")
    private String departmentname;

    @Schema(description = "规则类型")
    private String ruletype;

    @Schema(description = "状态")
    private String status;
}
