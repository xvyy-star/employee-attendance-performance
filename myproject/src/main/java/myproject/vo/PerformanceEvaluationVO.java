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
@Schema(description = "绩效评估")
@JsonIgnoreProperties(ignoreUnknown = true)
public class PerformanceEvaluationVO implements Serializable {
    private static final long serialVersionUID = 1L;
    @Schema(description = "主键") @ExcelIgnore
    private Long id;
    @Schema(description = "绩效计划ID") @ExcelProperty("绩效计划ID")
    private Long planid;
    @Schema(description = "绩效计划名称") @ExcelProperty("绩效计划名称")
    private String planname;
    @Schema(description = "评估周期") @ExcelProperty("评估周期")
    private String evaluationperiod;
    @Schema(description = "被评估员工ID") @ExcelProperty("被评估员工ID")
    private Long userid;
    @Schema(description = "被评估员工姓名") @ExcelProperty("被评估员工姓名")
    private String username;
    @Schema(description = "上级评分") @ExcelProperty("上级评分")
    private Float supervisorscore;
    @Schema(description = "上级评语") @ExcelProperty("上级评语")
    private String supervisorcomment;
    @Schema(description = "同事评分") @ExcelProperty("同事评分")
    private Float peerscore;
    @Schema(description = "同事评语") @ExcelProperty("同事评语")
    private String peercomment;
    @Schema(description = "自评分数") @ExcelProperty("自评分数")
    private Float selfscore;
    @Schema(description = "自评评语") @ExcelProperty("自评评语")
    private String selfcomment;
    @Schema(description = "客户评分") @ExcelProperty("客户评分")
    private Float clientscore;
    @Schema(description = "客户评语") @ExcelProperty("客户评语")
    private String clientcomment;
    @Schema(description = "综合绩效分数") @ExcelProperty("综合绩效分数")
    private Float totalscore;
    @Schema(description = "绩效等级") @ExcelProperty("绩效等级")
    private String performancelevel;
    @Schema(description = "评估人ID") @ExcelProperty("评估人ID")
    private Long evaluatorid;
    @Schema(description = "评估人姓名") @ExcelProperty("评估人姓名")
    private String evaluatorname;
    @Schema(description = "状态") @ExcelProperty("状态")
    private String status;
    @Schema(description = "申诉原因") @ExcelProperty("申诉原因")
    private String appealreason;
    @Schema(description = "申诉结果") @ExcelProperty("申诉结果")
    private String appealresult;
    @Schema(description = "创建时间") @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN) @ExcelProperty("创建时间")
    private Date addtime;
}
