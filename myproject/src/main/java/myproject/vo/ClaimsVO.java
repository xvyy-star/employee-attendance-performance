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
* 报销申请
*
*/
@Data
@Schema(description = "报销申请")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClaimsVO implements Serializable {
private static final long serialVersionUID = 1L;

        @Schema(description = "主键")
        @ExcelIgnore
    private Long id;

        @Schema(description = "申请人姓名")
        @ExcelProperty("申请人姓名")
    private String name;

        @Schema(description = "申请人部门")
        @ExcelProperty("申请人部门")
    private String applicantdepartment;

        @Schema(description = "申请人职位")
        @ExcelProperty("申请人职位")
    private String applicantposition;

        @Schema(description = "申请日期")
        @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
        @ExcelProperty("申请日期")
    private Date dateofapplication;

        @Schema(description = "报销类型")
        @ExcelProperty("报销类型")
    private String reimbursementtype;

        @Schema(description = "费用描述")
        @ExcelProperty("费用描述")
    private String costdescription;

        @Schema(description = "金额")
        @ExcelProperty("金额")
    private Float amount;

        @Schema(description = "报销人id")
        @ExcelProperty("报销人id")
    private Long userid;

        @Schema(description = "报销人")
        @ExcelProperty("报销人")
    private String username;

        @Schema(description = "审核人id")
        @ExcelProperty("审核人id")
    private Long adduserid;

        @Schema(description = "审核人")
        @ExcelProperty("审核人")
    private String addusername;

        @Schema(description = "审核id")
        @ExcelProperty("审核id")
    private Long shenheid;

        @Schema(description = "审核")
        @ExcelProperty("审核")
    private String shenhe;

        @Schema(description = "审核回复")
        @ExcelProperty("审核回复")
    private String shenhehuifu;

        @Schema(description = "创建时间")
        @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
        @ExcelProperty("创建时间")
    private Date addtime;


}