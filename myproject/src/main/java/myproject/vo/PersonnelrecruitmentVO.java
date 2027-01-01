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
* 人员招聘
*
*/
@Data
@Schema(description = "人员招聘")
@JsonIgnoreProperties(ignoreUnknown = true)
public class PersonnelrecruitmentVO implements Serializable {
private static final long serialVersionUID = 1L;

        @Schema(description = "主键")
        @ExcelIgnore
    private Long id;

        @Schema(description = "面试姓名")
        @ExcelProperty("面试姓名")
    private String interviewname;

        @Schema(description = "面试手机号")
        @ExcelProperty("面试手机号")
    private String interviewmobilephonenumber;

        @Schema(description = "申请部门")
        @ExcelProperty("申请部门")
    private String applicationdepartment;

        @Schema(description = "申请薪资")
        @ExcelProperty("申请薪资")
    private Integer appliedsalary;

        @Schema(description = "申请人id")
        @ExcelProperty("申请人id")
    private Long userid;

        @Schema(description = "申请姓名")
        @ExcelProperty("申请姓名")
    private String username;

        @Schema(description = "审核")
        @ExcelProperty("审核")
    private String shenhe;

        @Schema(description = "简历")
        @ExcelProperty("简历")
    private String resume;

        @Schema(description = "审核人id")
        @ExcelProperty("审核人id")
    private Long adduserid;

        @Schema(description = "审核人")
        @ExcelProperty("审核人")
    private String addusername;

        @Schema(description = "审核回复")
        @ExcelProperty("审核回复")
    private String shenhehuifu;

        @Schema(description = "创建时间")
        @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
        @ExcelProperty("创建时间")
    private Date addtime;


}