package myproject.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.baomidou.mybatisplus.annotation.*;
    import java.util.Date;

/**
* 任务查看
*
*/

@Data
@TableName("taskview")
public class TaskviewEntity {
        /**
        * 主键
        */
        @TableId
        private Long id;

        /**
        * 任务名称
        */
        private String name;

        /**
        * 任务类型
        */
        private String tasktype;

        /**
        * 任务描述
        */
        private String taskdescription;

        /**
        * 任务优先级
        */
        private String taskpriority;

        /**
        * 负责人
        */
        private String personincharge;

        /**
        * 任务开始日期
        */
        private Date taskstartdate;

        /**
        * 任务截止日期
        */
        private Date taskduedate;

        /**
        * 任务备注
        */
        private String tasknotes;

        /**
        * 状态
        */
        private String state;

        /**
        * 创建人id
        */
        private Long adduserid;

        /**
        * 创建人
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