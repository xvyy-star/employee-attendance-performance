package myproject.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;
import java.util.Date;

/**
 * 操作日志
 */
@Data
@TableName("sys_log")
public class SysLogEntity {
    @TableId
    private Long id;
    private String operationuser;
    private Long operationuserid;
    private Date operationtime;
    private String operationmodule;
    private String operationcontent;
    private String operationresult;
    private String ipaddress;
    private String logtype;
    @TableField(fill = FieldFill.INSERT)
    private Date addtime;
}
