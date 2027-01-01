package myproject.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;
import java.util.Date;

/**
 * 绩效指标
 */
@Data
@TableName("performance_indicator")
public class PerformanceIndicatorEntity {
    @TableId
    private Long id;
    private String name;
    private String indicatortype;
    private String indicatorlevel;
    private String definition;
    private String calculationmethod;
    private Float weight;
    private String datasource;
    private String excellentstandard;
    private String goodstandard;
    private String passstandard;
    private String failstandard;
    private Long departmentid;
    private String departmentname;
    private String status;
    @TableField(fill = FieldFill.INSERT)
    private Date addtime;
}
