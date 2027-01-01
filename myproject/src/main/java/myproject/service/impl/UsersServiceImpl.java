package myproject.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import myproject.common.excel.ExcelFinishCallBack;
import myproject.common.permission.BackendRoleConstants;
import myproject.common.impl.BaseServiceImpl;
import myproject.common.page.PageResult;
import myproject.common.utils.DateUtils;
import myproject.common.utils.ExcelUtils;
import myproject.common.utils.PwdUtil;
import myproject.constants.Constants;
import myproject.dao.DepartmentDao;
import myproject.dao.UsersDao;
import myproject.entity.DepartmentEntity;
import myproject.entity.UsersEntity;
import myproject.query.UsersQuery;
import myproject.service.UsersService;
import myproject.vo.UsersExcelVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * 系统用户
 */
@Service("usersService")
@AllArgsConstructor
public class UsersServiceImpl extends BaseServiceImpl<UsersDao, UsersEntity> implements UsersService {
    private final DepartmentDao departmentDao;

    @Override
    public PageResult<UsersEntity> queryPage(UsersQuery user) {
        IPage<UsersEntity> page = baseMapper.selectPage(getPage(user), getWrapper(user));
        return new PageResult<>(page.getRecords(), page.getTotal());
    }

    private Wrapper<UsersEntity> getWrapper(UsersQuery query) {
        LambdaQueryWrapper<UsersEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getId() != null, UsersEntity::getId, query.getId());
        wrapper.in(query.getIds() != null && !query.getIds().isEmpty(), UsersEntity::getId, query.getIds());
        wrapper.eq(query.getUsername() != null && !query.getUsername().isEmpty(), UsersEntity::getUsername, query.getUsername());
        wrapper.like(query.getName() != null && !query.getName().isEmpty(), UsersEntity::getName, query.getName());
        wrapper.eq(query.getRole() != null && !query.getRole().isEmpty(), UsersEntity::getRole, query.getRole());
        wrapper.eq(query.getBackendrole() != null && !query.getBackendrole().isEmpty(), UsersEntity::getBackendrole, query.getBackendrole());
        wrapper.eq(query.getDepartmentId() != null, UsersEntity::getDepartmentId, query.getDepartmentId());
        wrapper.eq(
                query.getEmployeestatus() != null && !query.getEmployeestatus().isEmpty(),
                UsersEntity::getEmployeestatus,
                query.getEmployeestatus()
        );
        wrapper.orderByDesc(UsersEntity::getAddtime);
        return wrapper;
    }

    @Override
    public List<UsersEntity> selectListView(Wrapper<UsersEntity> wrapper) {
        return baseMapper.selectListView(wrapper);
    }

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<UsersEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<UsersEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<UsersEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }

    @Override
    public UsersEntity getByUsername(String username) {
        return baseMapper.selectOne(new QueryWrapper<UsersEntity>().eq("username", username));
    }

    @Override
    @SneakyThrows
    public void export(UsersQuery query) {
        List<UsersExcelVO> list = baseMapper.selectList(getWrapper(query)).stream()
                .map(this::toExcelVO)
                .collect(Collectors.toList());
        ExcelUtils.excelExport(UsersExcelVO.class, "员工档案" + DateUtils.format(new Date()), null, list);
    }

    @Override
    @SneakyThrows
    @Transactional(rollbackFor = Exception.class)
    public void importuser(File file) {
        ExcelUtils.readAnalysis(file, UsersExcelVO.class, new ExcelFinishCallBack<UsersExcelVO>() {
            @Override
            public void doAfterAllAnalysed(List<UsersExcelVO> result) {
                saveUsers(result);
            }

            @Override
            public void doSaveBatch(List<UsersExcelVO> result) {
                saveUsers(result);
            }
        });
    }

    private void saveUsers(List<UsersExcelVO> result) {
        for (UsersExcelVO item : result) {
            String username = normalizeText(item.getUsername());
            if (StrUtil.isBlank(username)) {
                continue;
            }
            UsersEntity entity = getByUsername(username);
            boolean isCreate = entity == null;
            if (!isCreate && BackendRoleConstants.ADMIN.equals(entity.getBackendrole())) {
                throw new myproject.common.exception.ServerException("员工导入不支持修改系统管理员账号");
            }
            if (isCreate) {
                entity = new UsersEntity();
                entity.setUsername(username);
                entity.setPassword(PwdUtil.encrypt(java.util.UUID.randomUUID().toString()));
                entity.setAccountEnabled(false);
                entity.setRole("10");
                entity.setAddtime(new Date());
            }
            applyExcelUser(entity, item, isCreate);
            if (isCreate) {
                baseMapper.insert(entity);
            } else {
                baseMapper.updateById(entity);
            }
        }
    }

    private void applyExcelUser(UsersEntity entity, UsersExcelVO item, boolean isCreate) {
        if (isCreate && StrUtil.isBlank(entity.getName())) {
            entity.setName(normalizeText(item.getName(), entity.getUsername()));
        } else {
            setTextIfPresent(item.getName(), entity::setName);
        }

        setTextIfPresent(item.getGender(), entity::setGender);
        setTextIfPresent(item.getPhone(), entity::setPhone);
        setTextIfPresent(item.getEmail(), entity::setEmail);
        setTextIfPresent(item.getIdcard(), entity::setIdcard);
        setTextIfPresent(item.getPosition(), entity::setPosition);
        setTextIfPresent(item.getJoblevel(), entity::setJoblevel);
        setTextIfPresent(item.getEducation(), entity::setEducation);
        setTextIfPresent(item.getMajor(), entity::setMajor);
        setTextIfPresent(item.getSalarylevel(), entity::setSalarylevel);
        setTextIfPresent(item.getWorkexperience(), entity::setWorkexperience);
        setTextIfPresent(item.getEmployeestatus(), entity::setEmployeestatus);

        if (item.getBirthday() != null) {
            entity.setBirthday(item.getBirthday());
        }
        if (item.getEntrydate() != null) {
            entity.setEntrydate(item.getEntrydate());
        }

        Long departmentId = resolveDepartmentId(item.getDepartmentId(), item.getDepartmentname());
        String departmentName = resolveDepartmentName(item.getDepartmentname(), departmentId);
        if (departmentId != null) {
            entity.setDepartmentId(departmentId);
        }
        if (StrUtil.isNotBlank(departmentName)) {
            entity.setDepartmentname(departmentName);
        }

        if (StrUtil.isBlank(entity.getEmployeestatus())) {
            entity.setEmployeestatus("在职");
        }
        if (StrUtil.isBlank(entity.getRole())) {
            entity.setRole("10");
        }
        if (StrUtil.isBlank(entity.getBackendrole())) {
            entity.setBackendrole(BackendRoleConstants.EMPLOYEE);
        }
    }

    private UsersExcelVO toExcelVO(UsersEntity entity) {
        UsersExcelVO vo = new UsersExcelVO();
        vo.setUsername(entity.getUsername());
        vo.setName(entity.getName());
        vo.setGender(entity.getGender());
        vo.setPhone(entity.getPhone());
        vo.setEmail(entity.getEmail());
        vo.setIdcard(entity.getIdcard());
        vo.setBirthday(entity.getBirthday());
        vo.setEntrydate(entity.getEntrydate());
        vo.setDepartmentId(entity.getDepartmentId());
        vo.setDepartmentname(entity.getDepartmentname());
        vo.setPosition(entity.getPosition());
        vo.setJoblevel(entity.getJoblevel());
        vo.setEducation(entity.getEducation());
        vo.setMajor(entity.getMajor());
        vo.setSalarylevel(entity.getSalarylevel());
        vo.setWorkexperience(entity.getWorkexperience());
        vo.setEmployeestatus(entity.getEmployeestatus());
        vo.setBackendrole(entity.getBackendrole());
        return vo;
    }

    private Long resolveDepartmentId(Long departmentId, String departmentName) {
        if (departmentId != null) {
            return departmentId;
        }
        String normalizedName = normalizeText(departmentName);
        if (StrUtil.isBlank(normalizedName)) {
            return null;
        }
        DepartmentEntity department = departmentDao.selectOne(new QueryWrapper<DepartmentEntity>().eq("name", normalizedName).last("limit 1"));
        return department != null ? department.getId() : null;
    }

    private String resolveDepartmentName(String departmentName, Long departmentId) {
        String normalizedName = normalizeText(departmentName);
        if (StrUtil.isNotBlank(normalizedName)) {
            return normalizedName;
        }
        if (departmentId == null) {
            return null;
        }
        DepartmentEntity department = departmentDao.selectById(departmentId);
        return department != null ? department.getName() : null;
    }

    private void setTextIfPresent(String source, Consumer<String> consumer) {
        String value = normalizeText(source);
        if (value != null) {
            consumer.accept(value);
        }
    }

    private String normalizeText(String value) {
        return normalizeText(value, null);
    }

    private String normalizeText(String value, String defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? defaultValue : normalized;
    }
}
