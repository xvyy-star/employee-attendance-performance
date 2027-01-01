package myproject.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;
import java.util.Date;

/**
 * 员工异动
 */
@Data
@TableName("employee_change")
public class EmployeeChangeEntity {
    @TableId
    private Long id;
    private String changetype;
    private String changereason;
    private Date changedate;
    private String olddepartment;
    private String oldposition;
    private String oldlevel;
    private String newdepartment;
    private String newposition;
    private String newlevel;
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
