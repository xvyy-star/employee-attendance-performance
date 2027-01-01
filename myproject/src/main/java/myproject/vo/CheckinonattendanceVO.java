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

/**
 * 考勤打卡
 */
@Data
@Schema(description = "考勤打卡")
@JsonIgnoreProperties(ignoreUnknown = true)
public class CheckinonattendanceVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @ExcelIgnore
    private Long id;

    @Schema(description = "签到/签退")
    @ExcelProperty("签到/签退")
    private String status;

    @Schema(description = "打卡时间")
    @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
    @ExcelProperty("打卡时间")
    private Date checkintime;

    @Schema(description = "打卡名称")
    @ExcelProperty("打卡名称")
    private String name;

    @Schema(description = "用户id")
    @ExcelProperty("用户id")
    private Long userid;

    @Schema(description = "用户名称")
    @ExcelProperty("用户名称")
    private String username;

    @Schema(description = "打卡类别")
    @ExcelProperty("打卡类别")
    private String attendancecategory;

    @Schema(description = "打卡方式")
    @ExcelProperty("打卡方式")
    private String checkinmethod;

    @Schema(description = "打卡位置")
    @ExcelProperty("打卡位置")
    private String locationname;

    @Schema(description = "纬度")
    @ExcelProperty("纬度")
    private Double latitude;

    @Schema(description = "经度")
    @ExcelProperty("经度")
    private Double longitude;

    @Schema(description = "定位距离(米)")
    @ExcelProperty("定位距离(米)")
    private Double gpsdistance;

    @Schema(description = "GPS校验结果")
    @ExcelProperty("GPS校验结果")
    private String gpsresult;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
    @ExcelProperty("创建时间")
    private Date addtime;
}
