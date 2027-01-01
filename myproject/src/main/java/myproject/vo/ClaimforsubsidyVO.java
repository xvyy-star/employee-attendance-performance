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
* 补助申领
*
*/
@Data
@Schema(description = "补助申领")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClaimforsubsidyVO implements Serializable {
private static final long serialVersionUID = 1L;

        @Schema(description = "主键")
        @ExcelIgnore
    private Long id;

        @Schema(description = "申领人姓名")
        @ExcelProperty("申领人姓名")
    private String name;

        @Schema(description = "申领人部门")
        @ExcelProperty("申领人部门")
    private String claimantdepartment;

        @Schema(description = "申领人职位")
        @ExcelProperty("申领人职位")
    private String claimantposition;

        @Schema(description = "申领日期")
        @JsonFormat(pattern = DateUtils.DATE_PATTERN)
        @ExcelProperty("申领日期")
    private Date applicationdate;

        @Schema(description = "补助类型")
        @ExcelProperty("补助类型")
    private String typeofsubsidy;

        @Schema(description = "申领金额")
        @ExcelProperty("申领金额")
    private Float claimamount;

        @Schema(description = "备注信息")
        @ExcelProperty("备注信息")
    private String remarkinformation;

        @Schema(description = "申领人id")
        @ExcelProperty("申领人id")
    private Long userid;

        @Schema(description = "申领人")
        @ExcelProperty("申领人")
    private String username;

        @Schema(description = "审核人id")
        @ExcelProperty("审核人id")
    private Long adduserid;

        @Schema(description = "审核人")
        @ExcelProperty("审核人")
    private String addusername;

        @Schema(description = "审核id")
        @ExcelProperty("审核id")
    private Long shenheid;

        @Schema(description = "审核")
        @ExcelProperty("审核")
    private String shenhe;

        @Schema(description = "审核回复")
        @ExcelProperty("审核回复")
    private String shenhehuifu;

        @Schema(description = "创建时间")
        @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
        @ExcelProperty("创建时间")
    private Date addtime;


}