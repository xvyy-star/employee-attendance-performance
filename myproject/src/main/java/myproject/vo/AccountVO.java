package myproject.vo;

import lombok.Data;

@Data
public class AccountVO {
    private Long id;
    private String username;
    private String name;
    private String backendrole;
    private Boolean accountEnabled;
    private String departmentname;
    private String employeestatus;
}
