package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
    import java.util.Date;

/**
* 任务查看查询
*
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "任务查看查询")
@JsonIgnoreProperties(ignoreUnknown = true)
public class TaskviewQuery extends Query {
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "任务名称")
    private String name;

    @Schema(description = "任务类型")
    private String tasktype;

    @Schema(description = "任务描述")
    private String taskdescription;

    @Schema(description = "任务优先级")
    private String taskpriority;

    @Schema(description = "负责人")
    private String personincharge;

    @Schema(description = "任务开始日期")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] taskstartdate;

    @Schema(description = "任务截止日期")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] taskduedate;

    @Schema(description = "任务备注")
    private String tasknotes;

    @Schema(description = "状态")
    private String state;

    @Schema(description = "创建人id")
    private Long adduserid;

    @Schema(description = "创建人")
    private String addusername;

    @Schema(description = "用户id")
    private Long userid;

    @Schema(description = "所属部门ID")
    private Long departmentId;

    @Schema(description = "用户名称")
    private String username;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] addtime;

}
