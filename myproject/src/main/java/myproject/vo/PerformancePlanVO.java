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
@Schema(description = "绩效计划")
@JsonIgnoreProperties(ignoreUnknown = true)
public class PerformancePlanVO implements Serializable {
    private static final long serialVersionUID = 1L;
    @Schema(description = "主键") @ExcelIgnore
    private Long id;
    @Schema(description = "计划名称") @ExcelProperty("计划名称")
    private String planname;
    @Schema(description = "考核年度") @ExcelProperty("考核年度")
    private String planyear;
    @Schema(description = "考核季度") @ExcelProperty("考核季度")
    private String planquarter;
    @Schema(description = "开始日期") @JsonFormat(pattern = DateUtils.DATE_PATTERN) @ExcelProperty("开始日期")
    private Date startdate;
    @Schema(description = "结束日期") @JsonFormat(pattern = DateUtils.DATE_PATTERN) @ExcelProperty("结束日期")
    private Date enddate;
    @Schema(description = "工作目标") @ExcelProperty("工作目标")
    private String workobjective;
    @Schema(description = "绩效指标IDs") @ExcelProperty("绩效指标IDs")
    private String indicatorids;
    @Schema(description = "绩效指标名称") @ExcelProperty("绩效指标名称")
    private String indicatornames;
    @Schema(description = "指标目标值") @ExcelProperty("指标目标值")
    private String targetvalue;
    @Schema(description = "权重分配") @ExcelProperty("权重分配")
    private String weightallocation;
    @Schema(description = "员工ID") @ExcelProperty("员工ID")
    private Long userid;
    @Schema(description = "员工姓名") @ExcelProperty("员工姓名")
    private String username;
    @Schema(description = "制定人ID") @ExcelProperty("制定人ID")
    private Long adduserid;
    @Schema(description = "制定人姓名") @ExcelProperty("制定人姓名")
    private String addusername;
    @Schema(description = "状态") @ExcelProperty("状态")
    private String status;
    @Schema(description = "员工确认") @ExcelProperty("员工确认")
    private String employeeconfirm;
    @Schema(description = "管理者确认") @ExcelProperty("管理者确认")
    private String managerconfirm;
    @Schema(description = "创建时间") @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN) @ExcelProperty("创建时间")
    private Date addtime;
}
