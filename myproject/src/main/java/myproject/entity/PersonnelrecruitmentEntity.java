package myproject.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.baomidou.mybatisplus.annotation.*;
    import java.util.Date;

/**
* 人员招聘
*
*/

@Data
@TableName("personnelrecruitment")
public class PersonnelrecruitmentEntity {
        /**
        * 主键
        */
        @TableId
        private Long id;

        /**
        * 面试姓名
        */
        private String interviewname;

        /**
        * 面试手机号
        */
        private String interviewmobilephonenumber;

        /**
        * 申请部门
        */
        private String applicationdepartment;

        /**
        * 申请薪资
        */
        private Integer appliedsalary;

        /**
        * 申请人id
        */
        private Long userid;

        /**
        * 申请姓名
        */
        private String username;

        /**
        * 审核
        */
        private String shenhe;

        /**
        * 简历
        */
        private String resume;

        /**
        * 审核人id
        */
        private Long adduserid;

        /**
        * 审核人
        */
        private String addusername;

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