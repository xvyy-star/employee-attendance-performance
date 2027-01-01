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
* 薪资查看
*
*/
@Data
@Schema(description = "薪资查看")
@JsonIgnoreProperties(ignoreUnknown = true)
public class SalarycheckVO implements Serializable {
private static final long serialVersionUID = 1L;

        @Schema(description = "主键")
        @ExcelIgnore
    private Long id;

        @Schema(description = "基本薪资")
        @ExcelProperty("基本薪资")
    private String basicsalary;

        @Schema(description = "奖金")
        @ExcelProperty("奖金")
    private String bonus;

        @Schema(description = "扣款项")
        @ExcelProperty("扣款项")
    private String deduction;

        @Schema(description = "实发薪资")
        @ExcelProperty("实发薪资")
    private Float actualsalary;

        @Schema(description = "薪资发放日期")
        @ExcelProperty("薪资发放日期")
    private String salarypaymentdate;

        @Schema(description = "备注")
        @ExcelProperty("备注")
    private String remarks;

        @Schema(description = "用户id")
        @ExcelProperty("用户id")
    private Long userid;

        @Schema(description = "用户姓名")
        @ExcelProperty("用户姓名")
    private String username;

        @Schema(description = "发送人id")
        @ExcelProperty("发送人id")
    private Long adduserid;

        @Schema(description = "发送人")
        @ExcelProperty("发送人")
    private String addusername;

        @Schema(description = "补贴")
        @ExcelProperty("补贴")
    private Float subsidies;

        @Schema(description = "创建时间")
        @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
        @ExcelProperty("创建时间")
    private Date addtime;


}