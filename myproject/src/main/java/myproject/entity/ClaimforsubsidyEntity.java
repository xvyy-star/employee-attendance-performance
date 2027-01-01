package myproject.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.baomidou.mybatisplus.annotation.*;
    import java.util.Date;

/**
* 补助申领
*
*/

@Data
@TableName("claimforsubsidy")
public class ClaimforsubsidyEntity {
        /**
        * 主键
        */
        @TableId
        private Long id;

        /**
        * 申领人姓名
        */
        private String name;

        /**
        * 申领人部门
        */
        private String claimantdepartment;

        /**
        * 申领人职位
        */
        private String claimantposition;

        /**
        * 申领日期
        */
        private Date applicationdate;

        /**
        * 补助类型
        */
        private String typeofsubsidy;

        /**
        * 申领金额
        */
        private Float claimamount;

        /**
        * 备注信息
        */
        private String remarkinformation;

        /**
        * 申领人id
        */
        private Long userid;

        /**
        * 申领人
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