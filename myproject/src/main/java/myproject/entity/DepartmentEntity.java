package myproject.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;
import java.util.Date;

/**
 * 部门管理
 */
@Data
@TableName("department")
public class DepartmentEntity {
    @TableId
    private Long id;
    private String name;
    private Long parentid;
    private String leader;
    private String phone;
    private String email;
    private String status;
    private Integer sort;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private Date addtime;
}
