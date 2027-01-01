package myproject.query;

import lombok.Data;
import myproject.common.query.Query;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class UsersQuery extends Query implements Serializable {
    private Long id;

    /**
     * 用户账号
     */
    private String username;

    /**
     * 用户姓名
     */
    private String name;

    /**
     * 密码
     */
    private String password;

    /**
     * 用户类型
     */
    private String role;

    private String backendrole;

    private Long departmentId;

    /**
     * 员工状态
     */
    private String employeestatus;

    /**
     * 批量导出勾选ID
     */
    private List<Long> ids;

    private Date addtime;
}
