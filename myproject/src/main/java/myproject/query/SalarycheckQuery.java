package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
    import java.util.Date;

/**
* 薪资查看查询
*
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "薪资查看查询")
@JsonIgnoreProperties(ignoreUnknown = true)
public class SalarycheckQuery extends Query {
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "基本薪资")
    private String basicsalary;

    @Schema(description = "奖金")
    private String bonus;

    @Schema(description = "扣款项")
    private String deduction;

    @Schema(description = "实发薪资")
    private Float actualsalary;

    @Schema(description = "薪资发放日期")
    private String salarypaymentdate;

    @Schema(description = "备注")
    private String remarks;

    @Schema(description = "用户id")
    private Long userid;

    @Schema(description = "用户姓名")
    private String username;

    @Schema(description = "发送人id")
    private Long adduserid;

    @Schema(description = "发送人")
    private String addusername;

    @Schema(description = "补贴")
    private Float subsidies;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] addtime;

}