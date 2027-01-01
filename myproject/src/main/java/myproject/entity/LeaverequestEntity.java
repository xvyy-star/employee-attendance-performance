package myproject.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.baomidou.mybatisplus.annotation.*;
    import java.util.Date;

/**
* 请假申请
*
*/

@Data
@TableName("leaverequest")
public class LeaverequestEntity {
        /**
        * 主键
        */
        @TableId
        private Long id;

        /**
        * 请假类型
        */
        private String leavetype;

        /**
        * 请假开始日期
        */
        private Date leavestartdate;

        /**
        * 请假结束日期
        */
        private Date leaveenddate;

        /**
        * 请假原因
        */
        private String reasonforleave;

        /**
        * 备注
        */
        private String remarks;

        /**
        * 审核
        */
        private String shenhe;

        /**
        * 审批回复
        */
        private String shenhehuifu;

        /**
        * 审核人id
        */
        private Long adduserid;

        /**
        * 审核人
        */
        private String addusername;

        /**
        * 用户id
        */
        private Long userid;

        /**
        * 用户名称
        */
        private String username;

        /**
        * 创建时间
        */
        @TableField(fill = FieldFill.INSERT)
        private Date addtime;

}