package myproject.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.impl.BaseServiceImpl;
import myproject.convert.EmployeeChangeConvert;
import myproject.entity.EmployeeChangeEntity;
import myproject.query.EmployeeChangeQuery;
import myproject.vo.EmployeeChangeVO;
import myproject.dao.EmployeeChangeDao;
import myproject.service.EmployeeChangeService;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@AllArgsConstructor
public class EmployeeChangeServiceImpl extends BaseServiceImpl<EmployeeChangeDao, EmployeeChangeEntity> implements EmployeeChangeService {
    private final myproject.dao.UsersDao usersDao;
    private final myproject.dao.DepartmentDao departmentDao;
    @Override
    public PageResult<EmployeeChangeVO> page(EmployeeChangeQuery query) {
        IPage<EmployeeChangeEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(EmployeeChangeConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<EmployeeChangeVO> queryList(EmployeeChangeQuery query) {
        return EmployeeChangeConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    private LambdaQueryWrapper<EmployeeChangeEntity> getWrapper(EmployeeChangeQuery query) {
        LambdaQueryWrapper<EmployeeChangeEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(null != query.getId(), EmployeeChangeEntity::getId, query.getId());
        wrapper.eq(StringUtils.isNotEmpty(query.getChangetype()), EmployeeChangeEntity::getChangetype, query.getChangetype());
        wrapper.between(ArrayUtils.isNotEmpty(query.getChangedate()), EmployeeChangeEntity::getChangedate, ArrayUtils.isNotEmpty(query.getChangedate()) ? query.getChangedate()[0] : null, ArrayUtils.isNotEmpty(query.getChangedate()) ? query.getChangedate()[1] : null);
        wrapper.eq(null != query.getUserid(), EmployeeChangeEntity::getUserid, query.getUserid());
        wrapper.like(StringUtils.isNotEmpty(query.getUsername()), EmployeeChangeEntity::getUsername, query.getUsername());
        wrapper.eq(StringUtils.isNotEmpty(query.getShenhe()), EmployeeChangeEntity::getShenhe, query.getShenhe());
        return wrapper;
    }

    @Override
    public void save(EmployeeChangeVO vo) {
        EmployeeChangeEntity entity = EmployeeChangeConvert.INSTANCE.convert(vo);
        entity.setId(null);
        entity.setShenhe("待审核");
        entity.setShenhehuifu(null);
        if (entity.getUserid() == null || usersDao.selectById(entity.getUserid()) == null) {
            throw new myproject.common.exception.ServerException("请选择有效员工");
        }
        baseMapper.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(EmployeeChangeVO vo) {
        EmployeeChangeEntity origin = vo.getId() == null ? null : baseMapper.selectById(vo.getId());
        if (origin == null) throw new myproject.common.exception.ServerException("异动记录不存在");
        if (StringUtils.equalsAny(origin.getShenhe(), "已通过", "已驳回")) {
            throw new myproject.common.exception.ServerException("异动已审核");
        }
        if (!StringUtils.equalsAny(vo.getShenhe(), "已通过", "已驳回")) {
            throw new myproject.common.exception.ServerException("请选择审核结果");
        }
        int changed = baseMapper.update(null, Wrappers.<EmployeeChangeEntity>lambdaUpdate()
                .eq(EmployeeChangeEntity::getId, origin.getId())
                .and(w -> w.eq(EmployeeChangeEntity::getShenhe, "待审核").or().isNull(EmployeeChangeEntity::getShenhe))
                .set(EmployeeChangeEntity::getShenhe, vo.getShenhe())
                .set(EmployeeChangeEntity::getShenhehuifu, vo.getShenhehuifu())
                .set(EmployeeChangeEntity::getAdduserid, myproject.common.utils.GloabUtils.getUserId())
                .set(EmployeeChangeEntity::getAddusername, myproject.common.utils.GloabUtils.getUserInfo().getName()));
        if (changed != 1) throw new myproject.common.exception.ServerException("记录已更新，请刷新后重试");
        if (!"已通过".equals(vo.getShenhe())) return;
        if (origin.getChangedate() != null && cn.hutool.core.date.DateUtil.beginOfDay(origin.getChangedate()).after(new java.util.Date())) {
            throw new myproject.common.exception.ServerException("请在异动生效日期审核通过");
        }
        myproject.entity.UsersEntity user = usersDao.selectById(origin.getUserid());
        if (user == null) throw new myproject.common.exception.ServerException("员工不存在");
        if (myproject.common.permission.BackendRoleConstants.ADMIN.equals(user.getBackendrole())) {
            throw new myproject.common.exception.ServerException("员工异动不支持修改系统管理员");
        }
        if (StringUtils.isNotBlank(origin.getNewdepartment())) {
            myproject.entity.DepartmentEntity department = departmentDao.selectOne(Wrappers.<myproject.entity.DepartmentEntity>lambdaQuery()
                    .eq(myproject.entity.DepartmentEntity::getName, origin.getNewdepartment()));
            if (department == null) throw new myproject.common.exception.ServerException("目标部门不存在");
            user.setDepartmentId(department.getId());
            user.setDepartmentname(department.getName());
        }
        if (StringUtils.isNotBlank(origin.getNewposition())) user.setPosition(origin.getNewposition());
        if (StringUtils.isNotBlank(origin.getNewlevel())) user.setJoblevel(origin.getNewlevel());
        if ("离职".equals(origin.getChangetype())) user.setEmployeestatus("离职");
        if ("复职".equals(origin.getChangetype())) user.setEmployeestatus("在职");
        usersDao.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        if (listByIds(idList).stream().anyMatch(e -> "已通过".equals(e.getShenhe()))) {
            throw new myproject.common.exception.ServerException("已生效异动应保留记录");
        }
        removeByIds(idList);
    }
}
