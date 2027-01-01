package myproject.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;
import java.util.Date;

/**
 * 加班申请
 */
@Data
@TableName("overtime")
public class OvertimeEntity {
    @TableId
    private Long id;
    private Date overtimedate;
    private String starttime;
    private String endtime;
    private Float duration;
    private String overtimetype;
    private String reason;
    private String proof;
    private Long userid;
    private String username;
    private Long adduserid;
    private String addusername;
    private String shenhe;
    private String shenhehuifu;
    @TableField(fill = FieldFill.INSERT)
    private Date addtime;
}
