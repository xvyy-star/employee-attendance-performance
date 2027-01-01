package myproject.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.baomidou.mybatisplus.annotation.*;
    import java.util.Date;

/**
* 薪资查看
*
*/

@Data
@TableName("salarycheck")
public class SalarycheckEntity {
        /**
        * 主键
        */
        @TableId
        private Long id;

        /**
        * 基本薪资
        */
        private String basicsalary;

        /**
        * 奖金
        */
        private String bonus;

        /**
        * 扣款项
        */
        private String deduction;

        /**
        * 实发薪资
        */
        private Float actualsalary;

        /**
        * 薪资发放日期
        */
        private String salarypaymentdate;

        /**
        * 备注
        */
        private String remarks;

        /**
        * 用户id
        */
        private Long userid;

        /**
        * 用户姓名
        */
        private String username;

        /**
        * 发送人id
        */
        private Long adduserid;

        /**
        * 发送人
        */
        private String addusername;

        /**
        * 补贴
        */
        private Float subsidies;

        /**
        * 创建时间
        */
        @TableField(fill = FieldFill.INSERT)
        private Date addtime;

}