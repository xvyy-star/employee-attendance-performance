package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import org.springframework.format.annotation.DateTimeFormat;

    import java.util.Date;

/**
* 智能答疑查询
*
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "智能答疑查询")
public class ZhinengdayiQuery extends Query {
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "用户id")
    private Long userid;

    @Schema(description = "用户名称")
    private String username;

    @Schema(description = "问题")
    private String question;

    @Schema(description = "回答")
    private String answer;

    @Schema(description = "头像")
    private String avatarurl;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] addtime;

}