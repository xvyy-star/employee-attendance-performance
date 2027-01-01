package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
    import java.util.Date;

/**
* 人员招聘查询
*
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "人员招聘查询")
@JsonIgnoreProperties(ignoreUnknown = true)
public class PersonnelrecruitmentQuery extends Query {
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "面试姓名")
    private String interviewname;

    @Schema(description = "面试手机号")
    private String interviewmobilephonenumber;

    @Schema(description = "申请部门")
    private String applicationdepartment;

    @Schema(description = "申请薪资")
    private Integer appliedsalary;

    @Schema(description = "申请人id")
    private Long userid;

    @Schema(description = "申请姓名")
    private String username;

    @Schema(description = "审核")
    private String shenhe;

    @Schema(description = "简历")
    private String resume;

    @Schema(description = "审核人id")
    private Long adduserid;

    @Schema(description = "审核人")
    private String addusername;

    @Schema(description = "审核回复")
    private String shenhehuifu;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] addtime;

}