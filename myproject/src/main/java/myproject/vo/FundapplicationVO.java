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

/**
* 出差申请
*
*/
@Data
@Schema(description = "出差申请")
@JsonIgnoreProperties(ignoreUnknown = true)
public class FundapplicationVO implements Serializable {
private static final long serialVersionUID = 1L;

        @Schema(description = "主键")
        @ExcelIgnore
    private Long id;

        @Schema(description = "结束时间")
        @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
        @ExcelProperty("结束时间")
    private Date endtime;

        @Schema(description = "开始时间")
        @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
        @ExcelProperty("开始时间")
    private Date starttime;

        @Schema(description = "申请名称")
        @ExcelProperty("申请名称")
    private String applicationname;

        @Schema(description = "申请原因")
        @ExcelProperty("申请原因")
    private String reasonforapplication;

        @Schema(description = "申请人id")
        @ExcelProperty("申请人id")
    private Long userid;

        @Schema(description = "申请人")
        @ExcelProperty("申请人")
    private String username;

        @Schema(description = "审核")
        @ExcelProperty("审核")
    private String shenhe;

        @Schema(description = "图片")
        @ExcelProperty("图片")
    private String photo;

        @Schema(description = "审核人id")
        @ExcelProperty("审核人id")
    private Long adduserid;

        @Schema(description = "审核人")
        @ExcelProperty("审核人")
    private String addusername;

        @Schema(description = "创建时间")
        @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
        @ExcelProperty("创建时间")
    private Date addtime;


}