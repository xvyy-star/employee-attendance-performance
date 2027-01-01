package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
    import java.util.Date;

/**
* 出差申请查询
*
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "出差申请查询")
@JsonIgnoreProperties(ignoreUnknown = true)
public class FundapplicationQuery extends Query {
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "结束时间")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] endtime;

    @Schema(description = "开始时间")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] starttime;

    @Schema(description = "申请名称")
    private String applicationname;

    @Schema(description = "申请原因")
    private String reasonforapplication;

    @Schema(description = "申请人id")
    private Long userid;

    @Schema(description = "申请人")
    private String username;

    @Schema(description = "审核")
    private String shenhe;

    @Schema(description = "图片")
    private String photo;

    @Schema(description = "审核人id")
    private Long adduserid;

    @Schema(description = "审核人")
    private String addusername;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] addtime;

}