package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "员工异动查询")
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmployeeChangeQuery extends Query {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "异动类型")
    private String changetype;
    @Schema(description = "异动日期")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] changedate;
    @Schema(description = "员工ID")
    private Long userid;
    @Schema(description = "员工姓名")
    private String username;
    @Schema(description = "审核状态")
    private String shenhe;
}
