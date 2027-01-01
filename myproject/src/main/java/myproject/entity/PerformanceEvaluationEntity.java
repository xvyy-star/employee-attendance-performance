package myproject.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;
import java.util.Date;

/**
 * 绩效评估
 */
@Data
@TableName("performance_evaluation")
public class PerformanceEvaluationEntity {
    @TableId
    private Long id;
    private Long planid;
    private String planname;
    private String evaluationperiod;
    private Long userid;
    private String username;
    private Float supervisorscore;
    private String supervisorcomment;
    private Float peerscore;
    private String peercomment;
    private Float selfscore;
    private String selfcomment;
    private Float clientscore;
    private String clientcomment;
    private Float totalscore;
    private String performancelevel;
    private Long evaluatorid;
    private String evaluatorname;
    private String status;
    private String appealreason;
    private String appealresult;
    @TableField(fill = FieldFill.INSERT)
    private Date addtime;
}
