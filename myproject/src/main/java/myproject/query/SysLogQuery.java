package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Date;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "操作日志查询")
@JsonIgnoreProperties(ignoreUnknown = true)
public class SysLogQuery extends Query {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "操作用户")
    private String operationuser;
    @Schema(description = "操作模块")
    private String operationmodule;
    @Schema(description = "日志类型")
    private String logtype;
    @Schema(description = "操作时间")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] operationtime;
    @Schema(description = "主键集合")
    private List<Long> ids;
}
