package myproject.query;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 考勤打卡查询
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "考勤打卡查询")
@JsonIgnoreProperties(ignoreUnknown = true)
public class CheckinonattendanceQuery extends Query {
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "签到/签退")
    private String status;

    @Schema(description = "打卡时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date[] checkintime;

    @Schema(description = "打卡名称")
    private String name;

    @Schema(description = "用户id")
    private Long userid;

    @Schema(description = "用户名称")
    private String username;

    @Schema(description = "打卡类别")
    private String attendancecategory;

    @Schema(description = "打卡方式")
    private String checkinmethod;

    @Schema(description = "GPS校验结果")
    private String gpsresult;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date[] addtime;
}
