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

@Data
@Schema(description = "加班申请")
@JsonIgnoreProperties(ignoreUnknown = true)
public class OvertimeVO implements Serializable {
    private static final long serialVersionUID = 1L;
    @Schema(description = "主键") @ExcelIgnore
    private Long id;
    @Schema(description = "加班日期") @JsonFormat(pattern = DateUtils.DATE_PATTERN) @ExcelProperty("加班日期")
    private Date overtimedate;
    @Schema(description = "加班开始时间") @ExcelProperty("加班开始时间")
    private String starttime;
    @Schema(description = "加班结束时间") @ExcelProperty("加班结束时间")
    private String endtime;
    @Schema(description = "加班时长(小时)") @ExcelProperty("加班时长(小时)")
    private Float duration;
    @Schema(description = "加班类型") @ExcelProperty("加班类型")
    private String overtimetype;
    @Schema(description = "加班事由") @ExcelProperty("加班事由")
    private String reason;
    @Schema(description = "证明材料") @ExcelProperty("证明材料")
    private String proof;
    @Schema(description = "申请人ID") @ExcelProperty("申请人ID")
    private Long userid;
    @Schema(description = "申请人姓名") @ExcelProperty("申请人姓名")
    private String username;
    @Schema(description = "审批人ID") @ExcelProperty("审批人ID")
    private Long adduserid;
    @Schema(description = "审批人姓名") @ExcelProperty("审批人姓名")
    private String addusername;
    @Schema(description = "审核状态") @ExcelProperty("审核状态")
    private String shenhe;
    @Schema(description = "审核回复") @ExcelProperty("审核回复")
    private String shenhehuifu;
    @Schema(description = "创建时间") @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN) @ExcelProperty("创建时间")
    private Date addtime;
}
