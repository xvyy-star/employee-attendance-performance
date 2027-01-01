package myproject.common.permission;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import myproject.common.exception.ErrorCode;
import myproject.common.exception.ServerException;
import myproject.dao.UsersDao;
import myproject.entity.UsersEntity;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@AllArgsConstructor
public class ApplicationWorkflow {
    private final BackendPermissionService permissions;
    private final UsersDao users;

    public UsersEntity currentApplicant() {
        if (permissions.isAdmin()) throw new ServerException(ErrorCode.FORBIDDEN);
        return applicant(permissions.getCurrentUserId());
    }

    public UsersEntity importedApplicant(Long id) {
        permissions.ensureHr();
        return applicant(id);
    }

    private UsersEntity applicant(Long id) {
        UsersEntity user = id == null ? null : users.selectById(id);
        if (user == null || BackendRoleConstants.ADMIN.equals(user.getBackendrole())
                || "离职".equals(user.getEmployeestatus()) || Boolean.FALSE.equals(user.getAccountEnabled())) {
            throw new ServerException("请选择有效的申请员工");
        }
        return user;
    }

    public void ensureEditable(Long owner, String status) {
        if (permissions.isAdmin()) throw new ServerException(ErrorCode.FORBIDDEN);
        permissions.ensureCanOperateOwnApplicant(owner);
        ensurePending(status);
    }

    public String reviewStatus(Long owner, String currentStatus, String requestedStatus) {
        permissions.ensureCanApproveApplicant(owner);
        ensurePending(currentStatus);
        if (StringUtils.equalsAny(requestedStatus, "通过", "同意")) return "通过";
        if (StringUtils.equalsAny(requestedStatus, "拒绝", "驳回")) return "拒绝";
        throw new ServerException("请选择通过或拒绝");
    }

    private void ensurePending(String status) {
        if (!StringUtils.isBlank(status) && !StringUtils.equalsAny(status, "待审核", "未审核")) {
            throw new ServerException("仅待审核申请可编辑、删除或审核");
        }
    }

    public <T> T lockRecord(BaseMapper<T> mapper, Long id) {
        if (id == null) throw new ServerException("缺少申请ID");
        // Call from a transactional service method so the lock covers validation and write.
        T record = mapper.selectOne(Wrappers.<T>query().eq("id", id).last("FOR UPDATE"));
        if (record == null) throw new ServerException("申请记录不存在");
        return record;
    }

    public void validateDates(Date start, Date end) {
        if (start == null || end == null || start.after(end)) throw new ServerException("请填写有效的起止日期");
    }

    public void validateAmount(Number amount) {
        if (amount == null || !Double.isFinite(amount.doubleValue()) || amount.doubleValue() < 0) {
            throw new ServerException("金额应为有效的非负数");
        }
    }
}
