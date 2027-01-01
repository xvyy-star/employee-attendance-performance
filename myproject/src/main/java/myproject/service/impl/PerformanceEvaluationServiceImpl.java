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
import myproject.convert.PerformanceEvaluationConvert;
import myproject.dao.PerformanceEvaluationDao;
import myproject.dao.PerformancePlanDao;
import myproject.entity.PerformanceEvaluationEntity;
import myproject.entity.PerformancePlanEntity;
import myproject.query.PerformanceEvaluationQuery;
import myproject.service.PerformanceEvaluationService;
import myproject.vo.PerformanceEvaluationVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@AllArgsConstructor
public class PerformanceEvaluationServiceImpl extends BaseServiceImpl<PerformanceEvaluationDao, PerformanceEvaluationEntity> implements PerformanceEvaluationService {
    private static final String STATUS_DRAFT = "草稿";
    private static final String PLAN_STATUS_CONFIRMED = "已确认";
    private static final String PLAN_STATUS_IN_PROGRESS = "进行中";
    private static final String PLAN_STATUS_FINISHED = "已完成";
    private static final String EVALUATION_PENDING = "待评估";
    private static final String EVALUATION_FINISHED = "已完成";
    private static final String EVALUATION_APPEALED = "已申诉";
    private static final String YES = "是";

    private static final double SUPERVISOR_WEIGHT = 0.4;
    private static final double PEER_WEIGHT = 0.2;
    private static final double SELF_WEIGHT = 0.2;
    private static final double CLIENT_WEIGHT = 0.2;

    private final PerformancePlanDao performancePlanDao;
    private final BackendPermissionService backendPermissionService;

    @Override
    public PageResult<PerformanceEvaluationVO> page(PerformanceEvaluationQuery query) {
        IPage<PerformanceEvaluationEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(PerformanceEvaluationConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<PerformanceEvaluationVO> queryList(PerformanceEvaluationQuery query) {
        return PerformanceEvaluationConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    private LambdaQueryWrapper<PerformanceEvaluationEntity> getWrapper(PerformanceEvaluationQuery query) {
        LambdaQueryWrapper<PerformanceEvaluationEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(query.getId() != null, PerformanceEvaluationEntity::getId, query.getId());
        wrapper.eq(query.getPlanid() != null, PerformanceEvaluationEntity::getPlanid, query.getPlanid());
        wrapper.eq(StringUtils.isNotBlank(query.getEvaluationperiod()), PerformanceEvaluationEntity::getEvaluationperiod, query.getEvaluationperiod());
        wrapper.in(query.getUserIds() != null && !query.getUserIds().isEmpty(), PerformanceEvaluationEntity::getUserid, query.getUserIds());
        wrapper.eq(query.getUserid() != null, PerformanceEvaluationEntity::getUserid, query.getUserid());
        wrapper.like(StringUtils.isNotBlank(query.getUsername()), PerformanceEvaluationEntity::getUsername, query.getUsername());
        wrapper.eq(StringUtils.isNotBlank(query.getPerformancelevel()), PerformanceEvaluationEntity::getPerformancelevel, query.getPerformancelevel());
        wrapper.eq(StringUtils.isNotBlank(query.getStatus()), PerformanceEvaluationEntity::getStatus, query.getStatus());
        return wrapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(PerformanceEvaluationVO vo) {
        backendPermissionService.ensureDeptManager();
        PerformanceEvaluationEntity entity = PerformanceEvaluationConvert.INSTANCE.convert(vo);
        PerformancePlanEntity plan = getValidatedPlan(vo.getPlanid());
        backendPermissionService.ensureCanApproveApplicant(plan.getUserid());
        fillPlanSnapshot(entity, plan);
        entity.setEvaluatorid(GloabUtils.getUserId());
        entity.setEvaluatorname(GloabUtils.getUserInfo() != null ? GloabUtils.getUserInfo().getName() : null);
        fillScoreSummary(entity, vo);
        validateEvaluation(entity);
        baseMapper.insert(entity);
        syncPlanStatus(plan.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(PerformanceEvaluationVO vo) {
        backendPermissionService.ensureDeptManager();
        PerformanceEvaluationEntity origin = vo.getId() == null ? null : baseMapper.selectById(vo.getId());
        if (origin == null) throw new ServerException("绩效评估不存在");
        backendPermissionService.ensureCanApproveApplicant(origin.getUserid());
        Long previousPlanId = null;
        if (vo.getId() != null) {
            PerformanceEvaluationEntity currentEntity = baseMapper.selectById(vo.getId());
            previousPlanId = currentEntity != null ? currentEntity.getPlanid() : null;
        }

        PerformanceEvaluationEntity entity = PerformanceEvaluationConvert.INSTANCE.convert(vo);
        PerformancePlanEntity plan = getValidatedPlan(vo.getPlanid());
        backendPermissionService.ensureCanApproveApplicant(plan.getUserid());
        fillPlanSnapshot(entity, plan);
        entity.setEvaluatorid(GloabUtils.getUserId());
        entity.setEvaluatorname(GloabUtils.getUserInfo() != null ? GloabUtils.getUserInfo().getName() : null);
        fillScoreSummary(entity, vo);
        validateEvaluation(entity);
        updateById(entity);

        syncPlanStatus(plan.getId());
        if (previousPlanId != null && !previousPlanId.equals(plan.getId())) {
            syncPlanStatus(previousPlanId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void appeal(PerformanceEvaluationVO vo) {
        PerformanceEvaluationEntity origin = vo.getId() == null ? null : baseMapper.selectById(vo.getId());
        if (origin == null) throw new ServerException("绩效评估不存在");
        backendPermissionService.ensureCanOperateOwnApplicant(origin.getUserid());
        if (!StringUtils.equalsAny(origin.getStatus(), EVALUATION_FINISHED, EVALUATION_APPEALED)) {
            throw new ServerException("请在评估完成后提交申诉");
        }
        String reason = StringUtils.trimToNull(vo.getAppealreason());
        if (reason == null) throw new ServerException("请填写申诉原因");
        int changed = baseMapper.update(null, Wrappers.<PerformanceEvaluationEntity>lambdaUpdate()
                .eq(PerformanceEvaluationEntity::getId, origin.getId())
                .eq(PerformanceEvaluationEntity::getStatus, origin.getStatus())
                .set(PerformanceEvaluationEntity::getStatus, EVALUATION_APPEALED)
                .set(PerformanceEvaluationEntity::getAppealreason, reason)
                .set(PerformanceEvaluationEntity::getAppealresult, null));
        if (changed != 1) throw new ServerException("评估已更新，请刷新后重试");
        syncPlanStatus(origin.getPlanid());
    }

    private PerformancePlanEntity getValidatedPlan(Long planId) {
        if (planId == null) {
            throw new ServerException("请选择绩效计划");
        }
        PerformancePlanEntity plan = performancePlanDao.selectById(planId);
        if (plan == null) {
            throw new ServerException("绩效计划不存在");
        }

        boolean fullyConfirmed = YES.equals(plan.getEmployeeconfirm()) && YES.equals(plan.getManagerconfirm());
        if (!fullyConfirmed || STATUS_DRAFT.equals(plan.getStatus())) {
            throw new ServerException("未确认的绩效计划不能发起绩效评估");
        }
        return plan;
    }

    private void fillPlanSnapshot(PerformanceEvaluationEntity entity, PerformancePlanEntity plan) {
        entity.setPlanid(plan.getId());
        entity.setPlanname(plan.getPlanname());
        entity.setUserid(plan.getUserid());
        entity.setUsername(plan.getUsername());
    }

    private void fillScoreSummary(PerformanceEvaluationEntity entity, PerformanceEvaluationVO vo) {
        for (Float score : new Float[]{vo.getSupervisorscore(), vo.getPeerscore(), vo.getSelfscore(), vo.getClientscore()}) {
            if (score != null && (!Float.isFinite(score) || score < 0 || score > 100)) throw new ServerException("评分应在0至100之间");
        }
        BigDecimal weightedScore = BigDecimal.ZERO;
        BigDecimal totalWeight = BigDecimal.ZERO;

        if (vo.getSupervisorscore() != null) {
            weightedScore = weightedScore.add(BigDecimal.valueOf(vo.getSupervisorscore()).multiply(BigDecimal.valueOf(SUPERVISOR_WEIGHT)));
            totalWeight = totalWeight.add(BigDecimal.valueOf(SUPERVISOR_WEIGHT));
        }
        if (vo.getPeerscore() != null) {
            weightedScore = weightedScore.add(BigDecimal.valueOf(vo.getPeerscore()).multiply(BigDecimal.valueOf(PEER_WEIGHT)));
            totalWeight = totalWeight.add(BigDecimal.valueOf(PEER_WEIGHT));
        }
        if (vo.getSelfscore() != null) {
            weightedScore = weightedScore.add(BigDecimal.valueOf(vo.getSelfscore()).multiply(BigDecimal.valueOf(SELF_WEIGHT)));
            totalWeight = totalWeight.add(BigDecimal.valueOf(SELF_WEIGHT));
        }
        if (vo.getClientscore() != null) {
            weightedScore = weightedScore.add(BigDecimal.valueOf(vo.getClientscore()).multiply(BigDecimal.valueOf(CLIENT_WEIGHT)));
            totalWeight = totalWeight.add(BigDecimal.valueOf(CLIENT_WEIGHT));
        }

        if (totalWeight.compareTo(BigDecimal.ZERO) <= 0) {
            entity.setTotalscore(null);
            entity.setPerformancelevel(null);
            return;
        }

        float total = weightedScore.divide(totalWeight, 2, RoundingMode.HALF_UP).floatValue();
        entity.setTotalscore(total);

        if (total >= 90) {
            entity.setPerformancelevel("优秀");
        } else if (total >= 80) {
            entity.setPerformancelevel("良好");
        } else if (total >= 60) {
            entity.setPerformancelevel("合格");
        } else {
            entity.setPerformancelevel("不合格");
        }
    }

    private void validateEvaluation(PerformanceEvaluationEntity entity) {
        if (StringUtils.isBlank(entity.getEvaluationperiod())) {
            throw new ServerException("评估周期不能为空");
        }

        String status = StringUtils.defaultIfBlank(entity.getStatus(), EVALUATION_PENDING);
        entity.setStatus(status);

        if (EVALUATION_FINISHED.equals(status) && entity.getTotalscore() == null) {
            throw new ServerException("已完成的绩效评估至少需要一项评分");
        }
        if (EVALUATION_APPEALED.equals(status) && StringUtils.isBlank(entity.getAppealreason())) {
            throw new ServerException("申诉绩效评估时必须填写申诉原因");
        }

        checkDuplicateEvaluation(entity.getId(), entity.getPlanid(), entity.getEvaluationperiod());
    }

    private void checkDuplicateEvaluation(Long id, Long planId, String evaluationPeriod) {
        LambdaQueryWrapper<PerformanceEvaluationEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(PerformanceEvaluationEntity::getPlanid, planId);
        wrapper.eq(PerformanceEvaluationEntity::getEvaluationperiod, evaluationPeriod);
        wrapper.ne(id != null, PerformanceEvaluationEntity::getId, id);
        if (baseMapper.selectCount(wrapper) > 0) {
            throw new ServerException("该绩效计划在当前评估周期已存在评估记录");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        backendPermissionService.ensureDeptManager();
        Set<Long> planIds = new HashSet<>();
        List<PerformanceEvaluationEntity> evaluationList = baseMapper.selectBatchIds(idList);
        for (PerformanceEvaluationEntity entity : evaluationList) {
            if (entity != null && entity.getPlanid() != null) {
                backendPermissionService.ensureCanApproveApplicant(entity.getUserid());
                planIds.add(entity.getPlanid());
            }
        }
        removeByIds(idList);
        for (Long planId : planIds) {
            syncPlanStatus(planId);
        }
    }

    private void syncPlanStatus(Long planId) {
        if (planId == null) {
            return;
        }
        PerformancePlanEntity plan = performancePlanDao.selectById(planId);
        if (plan == null) {
            return;
        }

        boolean fullyConfirmed = YES.equals(plan.getEmployeeconfirm()) && YES.equals(plan.getManagerconfirm());
        String nextStatus;
        if (!fullyConfirmed) {
            nextStatus = STATUS_DRAFT;
        } else {
            LambdaQueryWrapper<PerformanceEvaluationEntity> wrapper = Wrappers.lambdaQuery();
            wrapper.eq(PerformanceEvaluationEntity::getPlanid, planId);
            List<PerformanceEvaluationEntity> evaluationList = baseMapper.selectList(wrapper);
            if (evaluationList.isEmpty()) {
                nextStatus = PLAN_STATUS_CONFIRMED;
            } else if (evaluationList.stream().anyMatch((item) ->
                StringUtils.equalsAny(item.getStatus(), EVALUATION_FINISHED, EVALUATION_APPEALED)
            )) {
                nextStatus = PLAN_STATUS_FINISHED;
            } else {
                nextStatus = PLAN_STATUS_IN_PROGRESS;
            }
        }

        if (!StringUtils.equals(plan.getStatus(), nextStatus)) {
            PerformancePlanEntity updateEntity = new PerformancePlanEntity();
            updateEntity.setId(planId);
            updateEntity.setStatus(nextStatus);
            performancePlanDao.updateById(updateEntity);
        }
    }
}
