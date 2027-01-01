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
@Schema(description = "异常考勤处理")
@JsonIgnoreProperties(ignoreUnknown = true)
public class AttendanceExceptionVO implements Serializable {
    private static final long serialVersionUID = 1L;
    @Schema(description = "主键") @ExcelIgnore
    private Long id;
    @Schema(description = "异常日期") @JsonFormat(pattern = DateUtils.DATE_PATTERN) @ExcelProperty("异常日期")
    private Date exceptiondate;
    @Schema(description = "异常类型") @ExcelProperty("异常类型")
    private String exceptiontype;
    @Schema(description = "异常详情") @ExcelProperty("异常详情")
    private String exceptiondetail;
    @Schema(description = "异常时长(分钟)") @ExcelProperty("异常时长(分钟)")
    private Integer duration;
    @Schema(description = "申诉原因") @ExcelProperty("申诉原因")
    private String appealreason;
    @Schema(description = "证明材料") @ExcelProperty("证明材料")
    private String proofmaterial;
    @Schema(description = "员工ID") @ExcelProperty("员工ID")
    private Long userid;
    @Schema(description = "员工姓名") @ExcelProperty("员工姓名")
    private String username;
    @Schema(description = "审核人ID") @ExcelProperty("审核人ID")
    private Long adduserid;
    @Schema(description = "审核人姓名") @ExcelProperty("审核人姓名")
    private String addusername;
    @Schema(description = "审核状态") @ExcelProperty("审核状态")
    private String shenhe;
    @Schema(description = "审核回复") @ExcelProperty("审核回复")
    private String shenhehuifu;
    @Schema(description = "创建时间") @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN) @ExcelProperty("创建时间")
    private Date addtime;
}
