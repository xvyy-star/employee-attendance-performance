package myproject.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;
import java.util.Date;

/**
 * 异常考勤处理
 */
@Data
@TableName("attendance_exception")
public class AttendanceExceptionEntity {
    @TableId
    private Long id;
    private Date exceptiondate;
    private String exceptiontype;
    private String exceptiondetail;
    private Integer duration;
    private String appealreason;
    private String proofmaterial;
    private Long userid;
    private String username;
    private Long adduserid;
    private String addusername;
    private String shenhe;
    private String shenhehuifu;
    @TableField(fill = FieldFill.INSERT)
    private Date addtime;
}
