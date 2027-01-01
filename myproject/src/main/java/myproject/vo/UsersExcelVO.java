package myproject.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import myproject.common.utils.DateUtils;

import java.io.Serializable;
import java.util.Date;

/**
 * 员工档案导入导出
 */
@Data
@Schema(description = "员工档案导入导出")
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsersExcelVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户账号")
    @ExcelProperty("用户账号")
    private String username;

    @Schema(description = "员工姓名")
    @ExcelProperty("员工姓名")
    private String name;

    @Schema(description = "性别")
    @ExcelProperty("性别")
    private String gender;

    @Schema(description = "手机号")
    @ExcelProperty("手机号")
    private String phone;

    @Schema(description = "邮箱")
    @ExcelProperty("邮箱")
    private String email;

    @Schema(description = "身份证号")
    @ExcelProperty("身份证号")
    private String idcard;

    @Schema(description = "出生日期")
    @JsonFormat(pattern = DateUtils.DATE_PATTERN)
    @ExcelProperty("出生日期")
    private Date birthday;

    @Schema(description = "入职日期")
    @JsonFormat(pattern = DateUtils.DATE_PATTERN)
    @ExcelProperty("入职日期")
    private Date entrydate;

    @Schema(description = "部门ID")
    @ExcelProperty("部门ID")
    private Long departmentId;

    @Schema(description = "所属部门")
    @ExcelProperty("所属部门")
    private String departmentname;

    @Schema(description = "岗位")
    @ExcelProperty("岗位")
    private String position;

    @Schema(description = "职级")
    @ExcelProperty("职级")
    private String joblevel;

    @Schema(description = "学历")
    @ExcelProperty("学历")
    private String education;

    @Schema(description = "专业")
    @ExcelProperty("专业")
    private String major;

    @Schema(description = "薪资等级")
    @ExcelProperty("薪资等级")
    private String salarylevel;

    @Schema(description = "工作经历")
    @ExcelProperty("工作经历")
    private String workexperience;

    @Schema(description = "员工状态")
    @ExcelProperty("员工状态")
    private String employeestatus;

    @Schema(description = "后台角色")
    @ExcelProperty("后台角色")
    private String backendrole;
}
