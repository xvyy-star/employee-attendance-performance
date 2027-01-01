package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "部门管理查询")
@JsonIgnoreProperties(ignoreUnknown = true)
public class DepartmentQuery extends Query {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "部门名称")
    private String name;
    @Schema(description = "上级部门ID")
    private Long parentid;
    @Schema(description = "部门负责人")
    private String leader;
    @Schema(description = "状态")
    private String status;
}
