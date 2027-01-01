package myproject.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户
 */
@TableName("user")
@Data
public class UsersEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId
    private Long id;

    /**
     * 用户账号
     */
    private String username;

    /**
     * 姓名
     */
    private String name;

    /**
     * 性别
     */
    private String gender;

    /**
     * 身份证号码
     */
    private String idcard;

    /**
     * 出生日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date birthday;

    /**
     * 入职日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date entrydate;

    /**
     * 手机
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 密码
     */
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY)
    private String password;

    /**
     * 用户类型
     */
    private String role;

    private String backendrole;

    @TableField("account_enabled")
    private Boolean accountEnabled;

    private Date addtime;

    private String avatarurl;

    private Double money;

    @TableField("departmentid")
    private Long departmentId;

    @TableField("post_id")
    private Long postId;

    /**
     * 部门名称
     */
    private String departmentname;

    /**
     * 岗位名称
     */
    private String position;

    /**
     * 职级
     */
    private String joblevel;

    /**
     * 学历
     */
    private String education;

    /**
     * 专业
     */
    private String major;

    /**
     * 薪酬等级
     */
    private String salarylevel;

    /**
     * 工作经历
     */
    private String workexperience;

    /**
     * 员工状态
     */
    private String employeestatus;
}
