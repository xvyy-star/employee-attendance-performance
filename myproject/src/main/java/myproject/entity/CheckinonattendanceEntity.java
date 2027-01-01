package myproject.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 考勤打卡
 */
@Data
@TableName("checkinonattendance")
public class CheckinonattendanceEntity {
    @TableId
    private Long id;

    /**
     * 签到/签退
     */
    private String status;

    /**
     * 打卡时间
     */
    private Date checkintime;

    /**
     * 打卡名称
     */
    private String name;

    /**
     * 用户id
     */
    private Long userid;

    /**
     * 用户名称
     */
    private String username;

    /**
     * 打卡类别(内勤/外勤)
     */
    private String attendancecategory;

    /**
     * 打卡方式
     */
    private String checkinmethod;

    /**
     * 打卡位置描述
     */
    private String locationname;

    /**
     * 纬度
     */
    private Double latitude;

    /**
     * 经度
     */
    private Double longitude;

    /**
     * 与规则地点距离(米)
     */
    private Double gpsdistance;

    /**
     * GPS校验结果
     */
    private String gpsresult;

    @TableField(fill = FieldFill.INSERT)
    private Date addtime;
}
