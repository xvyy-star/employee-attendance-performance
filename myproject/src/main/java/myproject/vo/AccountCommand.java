package myproject.vo;

import lombok.Data;

@Data
public class AccountCommand {
    private Long id;
    private String username;
    private String name;
    private String backendrole;
    private Boolean accountEnabled;
    private String password;
}
