package myproject.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 考勤规则
 */
@Data
@TableName("attendance_rule")
public class AttendanceRuleEntity {
    @TableId
    private Long id;

    private String name;

    private Long departmentid;

    private String departmentname;

    private String workstarttime;

    private String workendtime;

    private Integer earlysignin;

    private Integer latesignout;

    private Integer latemild;

    private Integer lateserious;

    private String absentrule;

    private Float overtimeworkday;

    private Float overtimeweekend;

    private Float overtimeholiday;

    private String worklocation;

    private Double worklatitude;

    private Double worklongitude;

    private Integer gpsrange;

    private String allowfieldattendance;

    private String ruletype;

    private String status;

    private String remark;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private Date addtime;
}
