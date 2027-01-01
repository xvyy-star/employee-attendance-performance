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

@Data
@Schema(description = "操作日志")
@JsonIgnoreProperties(ignoreUnknown = true)
public class SysLogVO implements Serializable {
    private static final long serialVersionUID = 1L;
    @Schema(description = "主键") @ExcelIgnore
    private Long id;
    @Schema(description = "操作用户") @ExcelProperty("操作用户")
    private String operationuser;
    @Schema(description = "操作用户ID") @ExcelProperty("操作用户ID")
    private Long operationuserid;
    @Schema(description = "操作时间") @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN) @ExcelProperty("操作时间")
    private Date operationtime;
    @Schema(description = "操作模块") @ExcelProperty("操作模块")
    private String operationmodule;
    @Schema(description = "操作内容") @ExcelProperty("操作内容")
    private String operationcontent;
    @Schema(description = "操作结果") @ExcelProperty("操作结果")
    private String operationresult;
    @Schema(description = "IP地址") @ExcelProperty("IP地址")
    private String ipaddress;
    @Schema(description = "日志类型") @ExcelProperty("日志类型")
    private String logtype;
    @Schema(description = "创建时间") @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN) @ExcelProperty("创建时间")
    private Date addtime;
}
