package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
    import java.util.Date;

/**
* 报销申请查询
*
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "报销申请查询")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClaimsQuery extends Query {
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "申请人姓名")
    private String name;

    @Schema(description = "申请人部门")
    private String applicantdepartment;

    @Schema(description = "申请人职位")
    private String applicantposition;

    @Schema(description = "申请日期")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] dateofapplication;

    @Schema(description = "报销类型")
    private String reimbursementtype;

    @Schema(description = "费用描述")
    private String costdescription;

    @Schema(description = "金额")
    private Float amount;

    @Schema(description = "报销人id")
    private Long userid;

    @Schema(description = "报销人")
    private String username;

    @Schema(description = "审核人id")
    private Long adduserid;

    @Schema(description = "审核人")
    private String addusername;

    @Schema(description = "审核id")
    private Long shenheid;

    @Schema(description = "审核")
    private String shenhe;

    @Schema(description = "审核回复")
    private String shenhehuifu;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] addtime;

}