package myproject.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;
import java.util.Date;

/**
 * 绩效计划
 */
@Data
@TableName("performance_plan")
public class PerformancePlanEntity {
    @TableId
    private Long id;
    private String planname;
    private String planyear;
    private String planquarter;
    private Date startdate;
    private Date enddate;
    private String workobjective;
    private String indicatorids;
    private String indicatornames;
    private String targetvalue;
    private String weightallocation;
    private Long userid;
    private String username;
    private Long adduserid;
    private String addusername;
    private String status;
    private String employeeconfirm;
    private String managerconfirm;
    @TableField(fill = FieldFill.INSERT)
    private Date addtime;
}
