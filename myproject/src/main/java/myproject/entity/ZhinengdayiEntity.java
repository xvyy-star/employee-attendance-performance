package myproject.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.baomidou.mybatisplus.annotation.*;
    import java.util.Date;

/**
* 智能答疑
*
*/

@Data
@TableName("zhinengdayi")
public class ZhinengdayiEntity {
        /**
        * 主键
        */
        @TableId
        private Long id;

        /**
        * 用户id
        */
        private Long userid;

        /**
        * 用户名称
        */
        private String username;

        /**
        * 问题
        */
        private String question;

        /**
        * 回答
        */
        private String answer;

        /**
        * 头像
        */
        private String avatarurl;

        /**
        * 创建时间
        */
        @TableField(fill = FieldFill.INSERT)
        private Date addtime;

}