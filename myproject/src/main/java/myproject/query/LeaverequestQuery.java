package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
    import java.util.Date;

/**
* 请假申请查询
*
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "请假申请查询")
@JsonIgnoreProperties(ignoreUnknown = true)
public class LeaverequestQuery extends Query {
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "请假类型")
    private String leavetype;

    @Schema(description = "请假开始日期")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] leavestartdate;

    @Schema(description = "请假结束日期")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] leaveenddate;

    @Schema(description = "请假原因")
    private String reasonforleave;

    @Schema(description = "备注")
    private String remarks;

    @Schema(description = "审核")
    private String shenhe;

    @Schema(description = "审批回复")
    private String shenhehuifu;

    @Schema(description = "审核人id")
    private Long adduserid;

    @Schema(description = "审核人")
    private String addusername;

    @Schema(description = "用户id")
    private Long userid;

    @Schema(description = "用户名称")
    private String username;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] addtime;

}