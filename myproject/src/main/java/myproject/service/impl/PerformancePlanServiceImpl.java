package myproject.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import myproject.common.exception.ServerException;
import myproject.common.impl.BaseServiceImpl;
import myproject.common.permission.BackendPermissionService;
import myproject.common.page.PageResult;
import myproject.common.utils.GloabUtils;
import myproject.convert.PerformancePlanConvert;
import myproject.dao.PerformanceEvaluationDao;
import myproject.dao.PerformancePlanDao;
import myproject.entity.PerformanceEvaluationEntity;
import myproject.entity.PerformancePlanEntity;
import myproject.query.PerformancePlanQuery;
import myproject.service.PerformancePlanService;
import myproject.vo.PerformancePlanVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class PerformancePlanServiceImpl extends BaseServiceImpl<PerformancePlanDao, PerformancePlanEntity> implements PerformancePlanService {
    private static final String STATUS_DRAFT = "草稿";
    private static final String STATUS_CONFIRMED = "已确认";
    private static final String STATUS_IN_PROGRESS = "进行中";
    private static final String STATUS_FINISHED = "已完成";
    private static final String STATUS_APPEALED = "已申诉";
    private static final String YES = "是";
    private static final String NO = "否";

    private final PerformanceEvaluationDao performanceEvaluationDao;
    private final BackendPermissionService backendPermissionService;

    @Override
    public PageResult<PerformancePlanVO> page(PerformancePlanQuery query) {
        IPage<PerformancePlanEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        syncPlanStatuses(page.getRecords());
        return new PageResult<>(PerformancePlanConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<PerformancePlanVO> queryList(PerformancePlanQuery query) {
        List<PerformancePlanEntity> list = baseMapper.selectList(getWrapper(query));
        syncPlanStatuses(list);
        return PerformancePlanConvert.INSTANCE.convertList(list);
    }

    @Override
    public PerformancePlanEntity getAndSyncById(Long id) {
        PerformancePlanEntity entity = baseMapper.selectById(id);
        syncPlanStatus(entity);
        return entity;
    }

    private LambdaQueryWrapper<PerformancePlanEntity> getWrapper(PerformancePlanQuery query) {
        LambdaQueryWrapper<PerformancePlanEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(query.getId() != null, PerformancePlanEntity::getId, query.getId());
        wrapper.like(StringUtils.isNotBlank(query.getPlanname()), PerformancePlanEntity::getPlanname, query.getPlanname());
        wrapper.eq(StringUtils.isNotBlank(query.getPlanyear()), PerformancePlanEntity::getPlanyear, query.getPlanyear());
        wrapper.eq(StringUtils.isNotBlank(query.getPlanquarter()), PerformancePlanEntity::getPlanquarter, query.getPlanquarter());
        wrapper.in(query.getUserIds() != null && !query.getUserIds().isEmpty(), PerformancePlanEntity::getUserid, query.getUserIds());
        wrapper.eq(query.getUserid() != null, PerformancePlanEntity::getUserid, query.getUserid());
        wrapper.like(StringUtils.isNotBlank(query.getUsername()), PerformancePlanEntity::getUsername, query.getUsername());
        wrapper.eq(StringUtils.isNotBlank(query.getStatus()), PerformancePlanEntity::getStatus, query.getStatus());
        return wrapper;
    }

    @Override
    public void save(PerformancePlanVO vo) {
        backendPermissionService.ensureDeptManager();
        PerformancePlanEntity entity = PerformancePlanConvert.INSTANCE.convert(vo);
        entity.setId(null);
        entity.setEmployeeconfirm(NO);
        backendPermissionService.ensureCanApproveApplicant(entity.getUserid());
        entity.setAdduserid(GloabUtils.getUserId());
        entity.setAddusername(GloabUtils.getUserInfo() != null ? GloabUtils.getUserInfo().getName() : null);
        validateAndNormalize(entity);
        baseMapper.insert(entity);
    }

    @Override
    public void update(PerformancePlanVO vo) {
        backendPermissionService.ensureDeptManager();
        PerformancePlanEntity current = vo.getId() == null ? null : baseMapper.selectById(vo.getId());
        if (current == null) throw new ServerException("绩效计划不存在");
        backendPermissionService.ensureCanApproveApplicant(current.getUserid());
        PerformancePlanEntity entity = PerformancePlanConvert.INSTANCE.convert(vo);
        entity.setEmployeeconfirm(current.getEmployeeconfirm());
        if (entity.getUserid() == null) entity.setUserid(current.getUserid());
        if (!java.util.Objects.equals(current.getUserid(), entity.getUserid())) {
            if (countEvaluationByPlanId(current.getId()) > 0) throw new ServerException("已评估计划的员工应保持不变");
            entity.setEmployeeconfirm(NO);
        }
        backendPermissionService.ensureCanApproveApplicant(entity.getUserid());
        entity.setAdduserid(GloabUtils.getUserId());
        entity.setAddusername(GloabUtils.getUserInfo() != null ? GloabUtils.getUserInfo().getName() : null);
        validateAndNormalize(entity);
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long id) {
        PerformancePlanEntity plan = id == null ? null : baseMapper.selectById(id);
        if (plan == null) throw new ServerException("绩效计划不存在");
        backendPermissionService.ensureCanOperateOwnApplicant(plan.getUserid());
        baseMapper.update(null, Wrappers.<PerformancePlanEntity>lambdaUpdate()
                .eq(PerformancePlanEntity::getId, id)
                .set(PerformancePlanEntity::getEmployeeconfirm, YES));
        syncPlanStatus(baseMapper.selectById(id));
    }

    private void validateAndNormalize(PerformancePlanEntity entity) {
        if (entity.getStartdate() != null && entity.getEnddate() != null && entity.getStartdate().after(entity.getEnddate())) {
            throw new ServerException("绩效计划开始日期不能晚于结束日期");
        }
        if (entity.getUserid() == null) {
            throw new ServerException("请选择员工");
        }
        if (StringUtils.isBlank(entity.getPlanyear())) {
            throw new ServerException("考核年度不能为空");
        }
        if (StringUtils.isBlank(entity.getPlanquarter())) {
            throw new ServerException("考核季度不能为空");
        }

        String employeeConfirm = StringUtils.defaultIfBlank(entity.getEmployeeconfirm(), NO);
        String managerConfirm = StringUtils.defaultIfBlank(entity.getManagerconfirm(), NO);
        boolean fullyConfirmed = YES.equals(employeeConfirm) && YES.equals(managerConfirm);
        long evaluationCount = countEvaluationByPlanId(entity.getId());

        if (!fullyConfirmed && evaluationCount > 0) {
            throw new ServerException("已有绩效评估记录的计划不能取消确认");
        }

        entity.setEmployeeconfirm(employeeConfirm);
        entity.setManagerconfirm(managerConfirm);
        entity.setStatus(resolvePlanStatus(entity, fullyConfirmed));

        checkDuplicatePlan(entity.getId(), entity.getUserid(), entity.getPlanyear(), entity.getPlanquarter());
    }

    private void syncPlanStatuses(List<PerformancePlanEntity> plans) {
        if (plans == null || plans.isEmpty()) {
            return;
        }
        for (PerformancePlanEntity plan : plans) {
            syncPlanStatus(plan);
        }
    }

    private void syncPlanStatus(PerformancePlanEntity plan) {
        if (plan == null) {
            return;
        }
        boolean fullyConfirmed = YES.equals(plan.getEmployeeconfirm()) && YES.equals(plan.getManagerconfirm());
        String resolvedStatus = resolvePlanStatus(plan, fullyConfirmed);
        if (!StringUtils.equals(plan.getStatus(), resolvedStatus)) {
            PerformancePlanEntity updateEntity = new PerformancePlanEntity();
            updateEntity.setId(plan.getId());
            updateEntity.setStatus(resolvedStatus);
            if (!backendPermissionService.isAdmin()) baseMapper.updateById(updateEntity);
            plan.setStatus(resolvedStatus);
        }
    }

    private String resolvePlanStatus(PerformancePlanEntity plan, boolean fullyConfirmed) {
        if (!fullyConfirmed) {
            return STATUS_DRAFT;
        }
        if (countEvaluationByPlanId(plan.getId()) == 0) {
            return STATUS_CONFIRMED;
        }
        return hasFinishedEvaluation(plan.getId()) ? STATUS_FINISHED : STATUS_IN_PROGRESS;
    }

    private long countEvaluationByPlanId(Long planId) {
        if (planId == null) {
            return 0L;
        }
        LambdaQueryWrapper<PerformanceEvaluationEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(PerformanceEvaluationEntity::getPlanid, planId);
        return performanceEvaluationDao.selectCount(wrapper);
    }

    private boolean hasFinishedEvaluation(Long planId) {
        if (planId == null) {
            return false;
        }
        LambdaQueryWrapper<PerformanceEvaluationEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(PerformanceEvaluationEntity::getPlanid, planId);
        wrapper.and((nested) -> nested
            .eq(PerformanceEvaluationEntity::getStatus, STATUS_FINISHED)
            .or()
            .eq(PerformanceEvaluationEntity::getStatus, STATUS_APPEALED));
        return performanceEvaluationDao.selectCount(wrapper) > 0;
    }

    private void checkDuplicatePlan(Long id, Long userId, String planYear, String planQuarter) {
        LambdaQueryWrapper<PerformancePlanEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(PerformancePlanEntity::getUserid, userId);
        wrapper.eq(PerformancePlanEntity::getPlanyear, planYear);
        wrapper.eq(PerformancePlanEntity::getPlanquarter, planQuarter);
        wrapper.ne(id != null, PerformancePlanEntity::getId, id);
        if (baseMapper.selectCount(wrapper) > 0) {
            throw new ServerException("该员工在当前年度季度已存在绩效计划");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        backendPermissionService.ensureDeptManager();
        for (Long id : idList) {
            PerformancePlanEntity entity = baseMapper.selectById(id);
            if (entity != null) {
                backendPermissionService.ensureCanApproveApplicant(entity.getUserid());
            }
        }
        LambdaQueryWrapper<PerformanceEvaluationEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.in(PerformanceEvaluationEntity::getPlanid, idList);
        if (performanceEvaluationDao.selectCount(wrapper) > 0) {
            throw new ServerException("绩效计划已产生评估记录，不能删除");
        }
        removeByIds(idList);
    }
}
