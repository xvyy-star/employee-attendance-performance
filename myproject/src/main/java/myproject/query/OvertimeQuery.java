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
@Schema(description = "加班申请查询")
@JsonIgnoreProperties(ignoreUnknown = true)
public class OvertimeQuery extends Query {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "加班日期")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] overtimedate;
    @Schema(description = "加班类型")
    private String overtimetype;
    @Schema(description = "申请人ID")
    private Long userid;
    @Schema(description = "申请人姓名")
    private String username;
    @Schema(description = "审核状态")
    private String shenhe;
}
