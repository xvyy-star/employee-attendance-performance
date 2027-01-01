package myproject.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import myproject.common.utils.DateUtils;

import java.io.Serializable;
import java.util.Date;

@Data
@Schema(description = "考勤规则")
@JsonIgnoreProperties(ignoreUnknown = true)
public class AttendanceRuleVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @ExcelIgnore
    private Long id;

    @Schema(description = "规则名称")
    @ExcelProperty("规则名称")
    private String name;

    @Schema(description = "适用部门ID")
    @ExcelProperty("适用部门ID")
    private Long departmentid;

    @Schema(description = "适用部门名称")
    @ExcelProperty("适用部门名称")
    private String departmentname;

    @Schema(description = "上班时间")
    @ExcelProperty("上班时间")
    private String workstarttime;

    @Schema(description = "下班时间")
    @ExcelProperty("下班时间")
    private String workendtime;

    @Schema(description = "可提前签到分钟")
    @ExcelProperty("可提前签到分钟")
    private Integer earlysignin;

    @Schema(description = "可延迟签退分钟")
    @ExcelProperty("可延迟签退分钟")
    private Integer latesignout;

    @Schema(description = "轻微迟到阈值")
    @ExcelProperty("轻微迟到阈值")
    private Integer latemild;

    @Schema(description = "严重迟到阈值")
    @ExcelProperty("严重迟到阈值")
    private Integer lateserious;

    @Schema(description = "旷工规则")
    @ExcelProperty("旷工规则")
    private String absentrule;

    @Schema(description = "工作日加班倍率")
    @ExcelProperty("工作日加班倍率")
    private Float overtimeworkday;

    @Schema(description = "周末加班倍率")
    @ExcelProperty("周末加班倍率")
    private Float overtimeweekend;

    @Schema(description = "节假日加班倍率")
    @ExcelProperty("节假日加班倍率")
    private Float overtimeholiday;

    @Schema(description = "考勤地点")
    @ExcelProperty("考勤地点")
    private String worklocation;

    @Schema(description = "考勤地点纬度")
    @ExcelProperty("考勤地点纬度")
    private Double worklatitude;

    @Schema(description = "考勤地点经度")
    @ExcelProperty("考勤地点经度")
    private Double worklongitude;

    @Schema(description = "GPS有效范围(米)")
    @ExcelProperty("GPS有效范围(米)")
    private Integer gpsrange;

    @Schema(description = "是否允许外勤打卡")
    @ExcelProperty("是否允许外勤打卡")
    private String allowfieldattendance;

    @Schema(description = "规则类型")
    @ExcelProperty("规则类型")
    private String ruletype;

    @Schema(description = "状态")
    @ExcelProperty("状态")
    private String status;

    @Schema(description = "备注")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
    @ExcelProperty("创建时间")
    private Date addtime;
}
