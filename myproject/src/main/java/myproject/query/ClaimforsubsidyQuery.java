package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
    import java.util.Date;

/**
* 补助申领查询
*
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "补助申领查询")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClaimforsubsidyQuery extends Query {
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "申领人姓名")
    private String name;

    @Schema(description = "申领人部门")
    private String claimantdepartment;

    @Schema(description = "申领人职位")
    private String claimantposition;

    @Schema(description = "申领日期")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] applicationdate;

    @Schema(description = "补助类型")
    private String typeofsubsidy;

    @Schema(description = "申领金额")
    private Float claimamount;

    @Schema(description = "备注信息")
    private String remarkinformation;

    @Schema(description = "申领人id")
    private Long userid;

    @Schema(description = "申领人")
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