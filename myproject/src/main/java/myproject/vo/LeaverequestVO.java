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
* 请假申请
*
*/
@Data
@Schema(description = "请假申请")
@JsonIgnoreProperties(ignoreUnknown = true)
public class LeaverequestVO implements Serializable {
private static final long serialVersionUID = 1L;

        @Schema(description = "主键")
        @ExcelIgnore
    private Long id;

        @Schema(description = "请假类型")
        @ExcelProperty("请假类型")
    private String leavetype;

        @Schema(description = "请假开始日期")
        @JsonFormat(pattern = DateUtils.DATE_PATTERN)
        @ExcelProperty("请假开始日期")
    private Date leavestartdate;

        @Schema(description = "请假结束日期")
        @JsonFormat(pattern = DateUtils.DATE_PATTERN)
        @ExcelProperty("请假结束日期")
    private Date leaveenddate;

        @Schema(description = "请假原因")
        @ExcelProperty("请假原因")
    private String reasonforleave;

        @Schema(description = "备注")
        @ExcelProperty("备注")
    private String remarks;

        @Schema(description = "审核")
        @ExcelProperty("审核")
    private String shenhe;

        @Schema(description = "审批回复")
        @ExcelProperty("审批回复")
    private String shenhehuifu;

        @Schema(description = "审核人id")
        @ExcelProperty("审核人id")
    private Long adduserid;

        @Schema(description = "审核人")
        @ExcelProperty("审核人")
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