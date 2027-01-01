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
@Schema(description = "绩效指标")
@JsonIgnoreProperties(ignoreUnknown = true)
public class PerformanceIndicatorVO implements Serializable {
    private static final long serialVersionUID = 1L;
    @Schema(description = "主键") @ExcelIgnore
    private Long id;
    @Schema(description = "指标名称") @ExcelProperty("指标名称")
    private String name;
    @Schema(description = "指标类型") @ExcelProperty("指标类型")
    private String indicatortype;
    @Schema(description = "指标级别") @ExcelProperty("指标级别")
    private String indicatorlevel;
    @Schema(description = "指标定义") @ExcelProperty("指标定义")
    private String definition;
    @Schema(description = "计算方式") @ExcelProperty("计算方式")
    private String calculationmethod;
    @Schema(description = "权重(%)") @ExcelProperty("权重(%)")
    private Float weight;
    @Schema(description = "数据来源") @ExcelProperty("数据来源")
    private String datasource;
    @Schema(description = "优秀标准") @ExcelProperty("优秀标准")
    private String excellentstandard;
    @Schema(description = "良好标准") @ExcelProperty("良好标准")
    private String goodstandard;
    @Schema(description = "合格标准") @ExcelProperty("合格标准")
    private String passstandard;
    @Schema(description = "不合格标准") @ExcelProperty("不合格标准")
    private String failstandard;
    @Schema(description = "所属部门ID") @ExcelProperty("所属部门ID")
    private Long departmentid;
    @Schema(description = "所属部门") @ExcelProperty("所属部门")
    private String departmentname;
    @Schema(description = "状态") @ExcelProperty("状态")
    private String status;
    @Schema(description = "创建时间") @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN) @ExcelProperty("创建时间")
    private Date addtime;
}
