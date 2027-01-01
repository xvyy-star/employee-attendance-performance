package myproject.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.baomidou.mybatisplus.annotation.*;
    import java.util.Date;

/**
* 出差申请
*
*/

@Data
@TableName("fundapplication")
public class FundapplicationEntity {
        /**
        * 主键
        */
        @TableId
        private Long id;

        /**
        * 结束时间
        */
        private Date endtime;

        /**
        * 开始时间
        */
        private Date starttime;

        /**
        * 申请名称
        */
        private String applicationname;

        /**
        * 申请原因
        */
        private String reasonforapplication;

        /**
        * 申请人id
        */
        private Long userid;

        /**
        * 申请人
        */
        private String username;

        /**
        * 审核
        */
        private String shenhe;

        /**
        * 图片
        */
        private String photo;

        /**
        * 审核人id
        */
        private Long adduserid;

        /**
        * 审核人
        */
        private String addusername;

        /**
        * 创建时间
        */
        @TableField(fill = FieldFill.INSERT)
        private Date addtime;

}