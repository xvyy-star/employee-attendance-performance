package myproject.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.baomidou.mybatisplus.annotation.*;
    import java.util.Date;

/**
* 报销申请
*
*/

@Data
@TableName("claims")
public class ClaimsEntity {
        /**
        * 主键
        */
        @TableId
        private Long id;

        /**
        * 申请人姓名
        */
        private String name;

        /**
        * 申请人部门
        */
        private String applicantdepartment;

        /**
        * 申请人职位
        */
        private String applicantposition;

        /**
        * 申请日期
        */
        private Date dateofapplication;

        /**
        * 报销类型
        */
        private String reimbursementtype;

        /**
        * 费用描述
        */
        private String costdescription;

        /**
        * 金额
        */
        private Float amount;

        /**
        * 报销人id
        */
        private Long userid;

        /**
        * 报销人
        */
        private String username;

        /**
        * 审核人id
        */
        private Long adduserid;

        /**
        * 审核人
        */
        private String addusername;

        /**
        * 审核id
        */
        private Long shenheid;

        /**
        * 审核
        */
        private String shenhe;

        /**
        * 审核回复
        */
        private String shenhehuifu;

        /**
        * 创建时间
        */
        @TableField(fill = FieldFill.INSERT)
        private Date addtime;

}