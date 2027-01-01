package myproject.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import myproject.common.utils.DateUtils;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
    import java.util.Date;

/**
* 任务查看
*
*/
@Data
@Schema(description = "任务查看")
@JsonIgnoreProperties(ignoreUnknown = true)
public class TaskviewVO implements Serializable {
private static final long serialVersionUID = 1L;

        @Schema(description = "主键")
        @ExcelIgnore
    private Long id;

        @Schema(description = "任务名称")
        @ExcelProperty("任务名称")
    private String name;

        @Schema(description = "任务类型")
        @ExcelProperty("任务类型")
    private String tasktype;

        @Schema(description = "任务描述")
        @ExcelProperty("任务描述")
    private String taskdescription;

        @Schema(description = "任务优先级")
        @ExcelProperty("任务优先级")
    private String taskpriority;

        @Schema(description = "负责人")
        @ExcelProperty("负责人")
    private String personincharge;

        @Schema(description = "任务开始日期")
        @JsonFormat(pattern = DateUtils.DATE_PATTERN)
        @ExcelProperty("任务开始日期")
    private Date taskstartdate;

        @Schema(description = "任务截止日期")
        @JsonFormat(pattern = DateUtils.DATE_PATTERN)
        @ExcelProperty("任务截止日期")
    private Date taskduedate;

        @Schema(description = "任务备注")
        @ExcelProperty("任务备注")
    private String tasknotes;

        @Schema(description = "状态")
        @ExcelProperty("状态")
    private String state;

        @Schema(description = "创建人id")
        @ExcelProperty("创建人id")
    private Long adduserid;

        @Schema(description = "创建人")
        @ExcelProperty("创建人")
    private String addusername;

        @Schema(description = "用户id")
        @ExcelProperty("用户id")
    private Long userid;

        @Schema(description = "用户名称")
        @ExcelProperty("用户名称")
    private String username;

        @Schema(description = "创建时间")
        @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
        @ExcelProperty("创建时间")
    private Date addtime;


}