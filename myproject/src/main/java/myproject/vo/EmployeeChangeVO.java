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
@Schema(description = "员工异动")
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmployeeChangeVO implements Serializable {
    private static final long serialVersionUID = 1L;
    @Schema(description = "主键") @ExcelIgnore
    private Long id;
    @Schema(description = "异动类型") @ExcelProperty("异动类型")
    private String changetype;
    @Schema(description = "异动原因") @ExcelProperty("异动原因")
    private String changereason;
    @Schema(description = "异动日期") @JsonFormat(pattern = DateUtils.DATE_PATTERN) @ExcelProperty("异动日期")
    private Date changedate;
    @Schema(description = "原部门") @ExcelProperty("原部门")
    private String olddepartment;
    @Schema(description = "原岗位") @ExcelProperty("原岗位")
    private String oldposition;
    @Schema(description = "原职级") @ExcelProperty("原职级")
    private String oldlevel;
    @Schema(description = "新部门") @ExcelProperty("新部门")
    private String newdepartment;
    @Schema(description = "新岗位") @ExcelProperty("新岗位")
    private String newposition;
    @Schema(description = "新职级") @ExcelProperty("新职级")
    private String newlevel;
    @Schema(description = "异动证明材料") @ExcelProperty("异动证明材料")
    private String proofmaterial;
    @Schema(description = "员工ID") @ExcelProperty("员工ID")
    private Long userid;
    @Schema(description = "员工姓名") @ExcelProperty("员工姓名")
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
