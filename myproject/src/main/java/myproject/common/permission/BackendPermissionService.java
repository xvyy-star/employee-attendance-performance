package myproject.common.permission;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import myproject.common.exception.ErrorCode;
import myproject.common.exception.ServerException;
import myproject.common.query.Query;
import myproject.common.utils.GloabUtils;
import myproject.common.utils.TokenEntity;
import myproject.dao.UsersDao;
import myproject.entity.UsersEntity;
import myproject.query.UsersQuery;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class BackendPermissionService {
    private static final List<Long> EMPTY_SCOPE = Collections.singletonList(-1L);

    private final UsersDao usersDao;

    public Long getCurrentUserId() {
        TokenEntity tokenEntity = GloabUtils.getUserInfo();
        return tokenEntity != null ? tokenEntity.getUserid() : null;
    }

    private UsersEntity getCurrentUserRecord() {
        Long currentUserId = getCurrentUserId();
        return currentUserId != null ? usersDao.selectById(currentUserId) : null;
    }

    public String getCurrentBackendRole() {
        UsersEntity currentUser = getCurrentUserRecord();
        if (currentUser != null) {
            return StringUtils.trimToNull(currentUser.getBackendrole());
        }
        TokenEntity tokenEntity = GloabUtils.getUserInfo();
        return tokenEntity != null ? StringUtils.trimToNull(tokenEntity.getBackendrole()) : null;
    }

    public boolean isBackendUser() {
        return StringUtils.equalsAny(getCurrentBackendRole(), BackendRoleConstants.ADMIN, BackendRoleConstants.HR, BackendRoleConstants.DEPT_MANAGER);
    }

    public boolean isAdmin() {
        return BackendRoleConstants.ADMIN.equals(getCurrentBackendRole());
    }

    public void ensureAdmin() {
        if (!isAdmin()) throw new ServerException(ErrorCode.FORBIDDEN);
    }

    public boolean isHr() {
        return StringUtils.equals(getCurrentBackendRole(), BackendRoleConstants.HR);
    }

    public boolean isDeptManager() {
        return StringUtils.equals(getCurrentBackendRole(), BackendRoleConstants.DEPT_MANAGER);
    }

    public Long getCurrentDepartmentId() {
        UsersEntity currentUser = getCurrentUserRecord();
        if (currentUser != null) {
            return currentUser.getDepartmentId();
        }
        TokenEntity tokenEntity = GloabUtils.getUserInfo();
        return tokenEntity != null ? tokenEntity.getDepartmentId() : null;
    }

    public void ensureBackendUser() {
        if (!isBackendUser()) {
            throw new ServerException(ErrorCode.FORBIDDEN);
        }
    }

    public void ensureHr() {
        if (!isHr()) {
            throw new ServerException(ErrorCode.FORBIDDEN);
        }
    }

    public void ensureHrOrAdminRead() {
        if (!isHr() && !isAdmin()) throw new ServerException(ErrorCode.FORBIDDEN);
    }

    public void ensureDeptManager() {
        if (!isDeptManager()) {
            throw new ServerException(ErrorCode.FORBIDDEN);
        }
    }

    public void ensureBusinessReadonlyForHr() {
        if (isHr()) {
            throw new ServerException("人事仅可查看与统计，不能执行业务审批或修改");
        }
    }

    public void applyDeptUserScope(Query query) {
        if (query == null) {
            return;
        }
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            throw new ServerException(ErrorCode.FORBIDDEN);
        }
        if (isHr() || isAdmin()) {
            return;
        }
        if (isDeptManager()) {
            query.setUserIds(getDeptScopedUserIds());
            return;
        }
        query.setUserIds(Collections.singletonList(currentUserId));
    }

    public void applyDeptScopeToUsers(UsersQuery query) {
        if (!isDeptManager() || query == null) {
            return;
        }
        Long departmentId = getCurrentDepartmentId();
        query.setDepartmentId(departmentId);
        if (departmentId == null) query.setIds(EMPTY_SCOPE);
    }

    public void ensureCanReadApplicant(Long applicantUserId) {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null || applicantUserId == null) {
            throw new ServerException(ErrorCode.FORBIDDEN);
        }
        if (isHr() || isAdmin()) {
            return;
        }
        if (isDeptManager()) {
            ensureSameDepartment(applicantUserId);
            return;
        }
        if (!Objects.equals(currentUserId, applicantUserId)) {
            throw new ServerException(ErrorCode.FORBIDDEN);
        }
    }

    public void ensureCanApproveApplicant(Long applicantUserId) {
        ensureDeptManager();
        if (Objects.equals(getCurrentUserId(), applicantUserId)) {
            throw new ServerException("本人事项应由其他部门经理审核");
        }
        ensureSameDepartment(applicantUserId);
    }

    public <T> com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<T> applyUserScope(
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<T> wrapper,
            com.baomidou.mybatisplus.core.toolkit.support.SFunction<T, Long> ownerColumn) {
        Query query = new Query();
        applyDeptUserScope(query);
        if (query.getUserIds() != null) wrapper.in(ownerColumn, query.getUserIds());
        return wrapper;
    }

    public void ensureCanOperateOwnApplicant(Long applicantUserId) {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null || applicantUserId == null || !Objects.equals(currentUserId, applicantUserId)) {
            throw new ServerException(ErrorCode.FORBIDDEN);
        }
    }

    public void ensureCanReadUserRecord(UsersEntity user) {
        if (user == null) {
            throw new ServerException("员工信息不存在");
        }
        if (isHr() || isAdmin()) {
            return;
        }
        if (isDeptManager()) {
            ensureSameDepartmentByDepartmentId(user.getDepartmentId());
            return;
        }
        if (!Objects.equals(GloabUtils.getUserId(), user.getId())) {
            throw new ServerException(ErrorCode.FORBIDDEN);
        }
    }

    public List<Long> getDeptScopedUserIds() {
        Long currentDepartmentId = getCurrentDepartmentId();
        if (currentDepartmentId == null) {
            return EMPTY_SCOPE;
        }
        List<Long> userIds = usersDao.selectList(
                        Wrappers.<UsersEntity>lambdaQuery()
                                .eq(UsersEntity::getDepartmentId, currentDepartmentId)
                ).stream()
                .map(UsersEntity::getId)
                .collect(Collectors.toList());
        return userIds.isEmpty() ? EMPTY_SCOPE : userIds;
    }

    private void ensureSameDepartment(Long userId) {
        UsersEntity user = usersDao.selectById(userId);
        if (user == null) {
            throw new ServerException("关联员工不存在");
        }
        ensureSameDepartmentByDepartmentId(user.getDepartmentId());
    }

    private void ensureSameDepartmentByDepartmentId(Long departmentId) {
        if (departmentId == null || !Objects.equals(departmentId, getCurrentDepartmentId())) {
            throw new ServerException("只能查看和处理本部门员工数据");
        }
    }
}
