package myproject.controller;

import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.sysLog.SysLog;
import myproject.common.utils.Result;
import myproject.query.UsersQuery;
import myproject.service.AccountService;
import myproject.vo.AccountCommand;
import myproject.vo.AccountVO;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("accounts")
@AllArgsConstructor
public class AccountsController {
    private final AccountService accounts;

    @PostMapping("page")
    public Result<PageResult<AccountVO>> page(@RequestBody UsersQuery query) {
        return Result.ok(accounts.page(query));
    }

    @PostMapping("create")
    @SysLog(title = "创建账号")
    public Result<String> create(@RequestBody AccountCommand command) {
        accounts.create(command);
        return Result.ok();
    }

    @PostMapping("update")
    @SysLog(title = "修改账号角色与状态")
    public Result<String> update(@RequestBody AccountCommand command) {
        accounts.update(command);
        revokeSessions(command.getId());
        return Result.ok();
    }

    @PostMapping("resetPassword")
    @SysLog(title = "重置账号密码")
    public Result<String> resetPassword(@RequestBody AccountCommand command) {
        accounts.resetPassword(command);
        revokeSessions(command.getId());
        return Result.ok();
    }

    private void revokeSessions(Long id) {
        cn.dev33.satoken.stp.StpUtil.logout("user" + id);
        cn.dev33.satoken.stp.StpUtil.logout("admin" + id);
    }
}
