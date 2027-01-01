package myproject.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.AllArgsConstructor;
import myproject.common.exception.ServerException;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.permission.BackendRoleConstants;
import myproject.common.utils.PwdUtil;
import myproject.dao.UsersDao;
import myproject.entity.UsersEntity;
import myproject.query.UsersQuery;
import myproject.vo.AccountCommand;
import myproject.vo.AccountVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class AccountService {
    private final UsersDao usersDao;
    private final BackendPermissionService permissions;

    public PageResult<AccountVO> page(UsersQuery query) {
        permissions.ensureAdmin();
        int page = query.getPage() == null ? 1 : Math.max(1, query.getPage());
        int limit = query.getLimit() == null ? 20 : Math.max(1, Math.min(100, query.getLimit()));
        Page<UsersEntity> result = usersDao.selectPage(new Page<>(page, limit), Wrappers.<UsersEntity>lambdaQuery()
                .like(StringUtils.isNotBlank(query.getUsername()), UsersEntity::getUsername, query.getUsername())
                .eq(StringUtils.isNotBlank(query.getBackendrole()), UsersEntity::getBackendrole, query.getBackendrole())
                .orderByDesc(UsersEntity::getAddtime));
        return new PageResult<>(result.getRecords().stream().map(this::toView).collect(Collectors.toList()), result.getTotal());
    }

    @Transactional(rollbackFor = Exception.class)
    public void create(AccountCommand command) {
        permissions.ensureAdmin();
        lockAdministrators();
        String username = StringUtils.trimToEmpty(command.getUsername());
        if (!username.matches("[A-Za-z0-9_.-]{3,64}")) throw new ServerException("账号应为3至64位字母、数字、下划线或点号");
        if (StringUtils.isBlank(command.getName())) throw new ServerException("请填写姓名");
        validatePassword(command.getPassword());
        validateRole(command.getBackendrole());
        if (BackendRoleConstants.DEPT_MANAGER.equals(command.getBackendrole())) {
            throw new ServerException("请先创建员工账号，由HR分配部门后再设置为部门经理");
        }
        if (usersDao.selectCount(Wrappers.<UsersEntity>lambdaQuery().eq(UsersEntity::getUsername, username)) > 0) {
            throw new ServerException("账号已存在");
        }
        UsersEntity user = new UsersEntity();
        user.setUsername(username);
        user.setName(command.getName().trim());
        user.setPassword(PwdUtil.encrypt(command.getPassword()));
        user.setBackendrole(command.getBackendrole());
        user.setAccountEnabled(!Boolean.FALSE.equals(command.getAccountEnabled()));
        user.setRole("10");
        user.setEmployeestatus("在职");
        user.setAddtime(new Date());
        usersDao.insert(user);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(AccountCommand command) {
        permissions.ensureAdmin();
        List<UsersEntity> administrators = lockAdministrators();
        UsersEntity user = requireUser(command.getId());
        validateRole(command.getBackendrole());
        if (command.getAccountEnabled() == null) throw new ServerException("请选择账号状态");
        if (BackendRoleConstants.DEPT_MANAGER.equals(command.getBackendrole()) && user.getDepartmentId() == null) {
            throw new ServerException("部门经理应先关联部门");
        }
        boolean retainsAdmin = BackendRoleConstants.ADMIN.equals(command.getBackendrole()) && command.getAccountEnabled();
        if (BackendRoleConstants.ADMIN.equals(user.getBackendrole()) && !retainsAdmin) {
            boolean anotherActiveAdmin = administrators.stream().anyMatch(other -> !Objects.equals(other.getId(), user.getId())
                    && !Boolean.FALSE.equals(other.getAccountEnabled()) && !"离职".equals(other.getEmployeestatus()));
            if (!anotherActiveAdmin) throw new ServerException("至少保留一个有效系统管理员");
        }
        UsersEntity update = new UsersEntity();
        update.setId(user.getId());
        update.setBackendrole(command.getBackendrole());
        update.setAccountEnabled(command.getAccountEnabled());
        usersDao.updateById(update);
    }

    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(AccountCommand command) {
        permissions.ensureAdmin();
        validatePassword(command.getPassword());
        UsersEntity user = requireUser(command.getId());
        UsersEntity update = new UsersEntity();
        update.setId(user.getId());
        update.setPassword(PwdUtil.encrypt(command.getPassword()));
        usersDao.updateById(update);
    }

    private List<UsersEntity> lockAdministrators() {
        // Serialize role changes so two admins cannot disable the last active accounts concurrently.
        return usersDao.selectList(Wrappers.<UsersEntity>lambdaQuery()
                .eq(UsersEntity::getBackendrole, BackendRoleConstants.ADMIN).orderByAsc(UsersEntity::getId).last("FOR UPDATE"));
    }

    private UsersEntity requireUser(Long id) {
        UsersEntity user = id == null ? null : usersDao.selectById(id);
        if (user == null) throw new ServerException("账号不存在");
        return user;
    }

    private void validateRole(String role) {
        if (!Arrays.asList("ADMIN", "HR", "DEPT_MANAGER", "EMPLOYEE").contains(role)) throw new ServerException("角色无效");
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 128) throw new ServerException("密码长度应为8至128位");
    }

    private AccountVO toView(UsersEntity user) {
        AccountVO view = new AccountVO();
        view.setId(user.getId());
        view.setUsername(user.getUsername());
        view.setName(user.getName());
        view.setBackendrole(user.getBackendrole());
        view.setAccountEnabled(!Boolean.FALSE.equals(user.getAccountEnabled()));
        view.setDepartmentname(user.getDepartmentname());
        view.setEmployeestatus(user.getEmployeestatus());
        return view;
    }
}
