package myproject.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import myproject.common.exception.ServerException;
import myproject.common.permission.BackendPermissionService;
import myproject.common.impl.BaseServiceImpl;
import myproject.common.page.PageResult;
import myproject.common.utils.GloabUtils;
import myproject.convert.AttendanceExceptionConvert;
import myproject.dao.AttendanceExceptionDao;
import myproject.dao.AttendanceRuleDao;
import myproject.dao.CheckinonattendanceDao;
import myproject.dao.UsersDao;
import myproject.entity.AttendanceExceptionEntity;
import myproject.entity.AttendanceRuleEntity;
import myproject.entity.CheckinonattendanceEntity;
import myproject.entity.UsersEntity;
import myproject.query.AttendanceExceptionQuery;
import myproject.service.AttendanceExceptionService;
import myproject.vo.AttendanceExceptionVO;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class AttendanceExceptionServiceImpl extends BaseServiceImpl<AttendanceExceptionDao, AttendanceExceptionEntity>
        implements AttendanceExceptionService {

    private static final String STATUS_PENDING = "待处理";
    private static final String STATUS_APPEALING = "申诉中";
    private static final String STATUS_APPROVED = "通过";
    private static final String STATUS_REJECTED = "驳回";

    @Autowired
    private UsersDao usersDao;

    @Autowired
    private AttendanceRuleDao attendanceRuleDao;

    @Autowired
    private CheckinonattendanceDao checkinonattendanceDao;
    private final myproject.dao.LeaverequestDao leaverequestDao;
    private final BackendPermissionService backendPermissionService;

    @Override
    public PageResult<AttendanceExceptionVO> page(AttendanceExceptionQuery query) {
        IPage<AttendanceExceptionEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(normalizeVoList(AttendanceExceptionConvert.INSTANCE.convertList(page.getRecords())), page.getTotal());
    }

    @Override
    public List<AttendanceExceptionVO> queryList(AttendanceExceptionQuery query) {
        return normalizeVoList(AttendanceExceptionConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query))));
    }

    @Override
    public AttendanceExceptionVO getInfo(Long id) {
        AttendanceExceptionEntity entity = getById(id);
        if (entity == null) {
            throw new ServerException("异常考勤记录不存在");
        }
        return normalizeVo(AttendanceExceptionConvert.INSTANCE.convert(entity));
    }

    private LambdaQueryWrapper<AttendanceExceptionEntity> getWrapper(AttendanceExceptionQuery query) {
        LambdaQueryWrapper<AttendanceExceptionEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(query.getId() != null, AttendanceExceptionEntity::getId, query.getId());
        wrapper.between(
                ArrayUtils.isNotEmpty(query.getExceptiondate()),
                AttendanceExceptionEntity::getExceptiondate,
                ArrayUtils.isNotEmpty(query.getExceptiondate()) ? query.getExceptiondate()[0] : null,
                ArrayUtils.isNotEmpty(query.getExceptiondate()) ? query.getExceptiondate()[1] : null
        );
        wrapper.eq(StringUtils.isNotEmpty(query.getExceptiontype()), AttendanceExceptionEntity::getExceptiontype, query.getExceptiontype());
        wrapper.in(query.getUserIds() != null && !query.getUserIds().isEmpty(), AttendanceExceptionEntity::getUserid, query.getUserIds());
        wrapper.eq(query.getUserid() != null, AttendanceExceptionEntity::getUserid, query.getUserid());
        wrapper.like(StringUtils.isNotEmpty(query.getUsername()), AttendanceExceptionEntity::getUsername, query.getUsername());

        String status = normalizeStatus(query.getShenhe(), null);
        if (StringUtils.isNotBlank(status)) {
            if (STATUS_PENDING.equals(status)) {
                wrapper.in(AttendanceExceptionEntity::getShenhe, getRawStatusCandidates(STATUS_PENDING))
                        .and(inner -> inner.isNull(AttendanceExceptionEntity::getAppealreason)
                                .or()
                                .eq(AttendanceExceptionEntity::getAppealreason, ""));
            } else if (STATUS_APPEALING.equals(status)) {
                wrapper.and(inner -> inner
                        .in(AttendanceExceptionEntity::getShenhe, getRawStatusCandidates(STATUS_APPEALING))
                        .or(sub -> sub.in(AttendanceExceptionEntity::getShenhe, getRawStatusCandidates(STATUS_PENDING))
                                .isNotNull(AttendanceExceptionEntity::getAppealreason)
                                .ne(AttendanceExceptionEntity::getAppealreason, "")));
            } else {
                wrapper.in(AttendanceExceptionEntity::getShenhe, getRawStatusCandidates(status));
            }
        }

        return wrapper;
    }

    @Override
    public void save(AttendanceExceptionVO vo) {
        if (backendPermissionService.isBackendUser()) {
            throw new ServerException("后台不允许直接新增异常考勤");
        }
        AttendanceExceptionEntity entity = AttendanceExceptionConvert.INSTANCE.convert(vo);
        entity.setId(null);
        entity.setUserid(backendPermissionService.getCurrentUserId());
        backendPermissionService.ensureCanOperateOwnApplicant(entity.getUserid());
        entity.setShenhe(STATUS_PENDING);
        entity.setShenhehuifu(null);
        entity.setAdduserid(null);
        entity.setAddusername(null);
        normalizeForSave(entity);
        baseMapper.insert(entity);
    }

    @Override
    public void update(AttendanceExceptionVO vo) {
        if (backendPermissionService.isBackendUser()) {
            throw new ServerException("后台不允许直接修改异常考勤");
        }
        AttendanceExceptionEntity entity = AttendanceExceptionConvert.INSTANCE.convert(vo);
        if (entity.getId() == null) {
            throw new ServerException("异常考勤记录不存在");
        }
        AttendanceExceptionEntity origin = getById(entity.getId());
        if (origin == null) {
            throw new ServerException("异常考勤记录不存在");
        }
        backendPermissionService.ensureCanOperateOwnApplicant(origin.getUserid());
        entity.setUserid(origin.getUserid());
        entity.setUsername(origin.getUsername());
        normalizeForUpdate(entity, origin);
        updateById(entity);
    }

    @Override
    public void appeal(AttendanceExceptionVO vo) {
        if (backendPermissionService.isBackendUser()) {
            throw new ServerException("后台不允许发起申诉");
        }
        if (vo.getId() == null) {
            throw new ServerException("请选择要申诉的异常考勤记录");
        }
        AttendanceExceptionEntity origin = getById(vo.getId());
        if (origin == null) {
            throw new ServerException("异常考勤记录不存在");
        }
        backendPermissionService.ensureCanOperateOwnApplicant(origin.getUserid());
        if (vo.getUserid() != null && !vo.getUserid().equals(origin.getUserid())) {
            throw new ServerException("只能申诉本人的异常考勤记录");
        }
        if (isReviewedStatus(origin.getShenhe(), origin.getAppealreason())) {
            throw new ServerException("该异常考勤已完成审核，不能再次申诉");
        }
        String appealReason = StringUtils.trimToNull(vo.getAppealreason());
        if (appealReason == null) {
            throw new ServerException("提交申诉时必须填写申诉原因");
        }

        AttendanceExceptionEntity entity = new AttendanceExceptionEntity();
        entity.setId(origin.getId());
        entity.setAppealreason(appealReason);
        entity.setProofmaterial(StringUtils.trimToNull(vo.getProofmaterial()));
        entity.setShenhe(STATUS_APPEALING);
        entity.setShenhehuifu(null);
        entity.setAdduserid(null);
        entity.setAddusername(null);
        updateById(entity);
    }

    @Override
    public void review(AttendanceExceptionVO vo) {
        if (vo.getId() == null) {
            throw new ServerException("请选择要审核的异常考勤记录");
        }
        AttendanceExceptionEntity origin = getById(vo.getId());
        if (origin == null) {
            throw new ServerException("异常考勤记录不存在");
        }
        if (!STATUS_APPEALING.equals(normalizeStatus(origin.getShenhe(), origin.getAppealreason()))) {
            throw new ServerException("只有申诉中的异常考勤才可以审核");
        }
        if (StringUtils.isBlank(origin.getAppealreason())) {
            throw new ServerException("当前异常考勤未提交申诉，不能审核");
        }
        if (vo.getAdduserid() == null || StringUtils.isBlank(vo.getAddusername())) {
            throw new ServerException("审核人信息不能为空");
        }

        backendPermissionService.ensureBusinessReadonlyForHr();
        backendPermissionService.ensureCanApproveApplicant(origin.getUserid());
        String reviewStatus = normalizeStatus(vo.getShenhe(), origin.getAppealreason());
        if (!STATUS_APPROVED.equals(reviewStatus) && !STATUS_REJECTED.equals(reviewStatus)) {
            throw new ServerException("审核结果只能为通过或驳回");
        }

        String reply = StringUtils.trimToNull(vo.getShenhehuifu());
        if (STATUS_REJECTED.equals(reviewStatus) && reply == null) {
            throw new ServerException("驳回申诉时必须填写审核回复");
        }

        AttendanceExceptionEntity entity = new AttendanceExceptionEntity();
        entity.setId(origin.getId());
        entity.setAdduserid(GloabUtils.getUserId());
        entity.setAddusername(GloabUtils.getUserInfo() != null ? GloabUtils.getUserInfo().getName() : null);
        entity.setShenhe(reviewStatus);
        entity.setShenhehuifu(reply);
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        if (backendPermissionService.isBackendUser()) {
            throw new ServerException("后台不允许删除异常考勤");
        }
        List<AttendanceExceptionEntity> records = listByIds(idList);
        for (AttendanceExceptionEntity record : records) backendPermissionService.ensureCanOperateOwnApplicant(record.getUserid());
        boolean hasLockedRecord = records.stream().anyMatch(this::isLockedException);
        if (hasLockedRecord) {
            throw new ServerException("申诉中或已审核的异常考勤不能删除");
        }
        removeByIds(idList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void analyzeAttendance(String dateStr) {
        if (backendPermissionService.isBackendUser()) {
            throw new ServerException("后台不允许执行考勤异常分析");
        }
        if (StringUtils.isBlank(dateStr)) {
            dateStr = DateUtil.formatDate(DateUtil.yesterday());
        }

        Date targetDate = DateUtil.parseDate(dateStr);
        Date startOfDay = DateUtil.parseDateTime(dateStr + " 00:00:00");
        Date endOfDay = DateUtil.parseDateTime(dateStr + " 23:59:59");

        List<AttendanceRuleEntity> allRules = attendanceRuleDao.selectList(Wrappers.emptyWrapper());
        AttendanceRuleEntity globalRule = allRules.stream()
                .filter(rule -> rule.getDepartmentid() == null)
                .findFirst()
                .orElse(null);

        if (!endOfDay.before(new Date())) throw new ServerException("请选择已结束的日期进行分析");
        Long currentUserId = backendPermissionService.getCurrentUserId();
        backendPermissionService.ensureCanOperateOwnApplicant(currentUserId);
        List<UsersEntity> allUsers = usersDao.selectList(Wrappers.<UsersEntity>lambdaQuery()
                .eq(UsersEntity::getId, currentUserId)
                .eq(UsersEntity::getEmployeestatus, "在职"));
        for (UsersEntity user : allUsers) {
            if ("admin".equals(user.getRole())) {
                continue;
            }

            AttendanceRuleEntity rule = matchRule(user, allRules, globalRule);
            if (rule == null || "停用".equals(rule.getStatus())) {
                continue;
            }

            if (hasLockedExceptions(user.getId(), targetDate)) {
                continue;
            }
            clearPendingExceptions(user.getId(), targetDate);

            if (leaverequestDao.selectCount(Wrappers.<myproject.entity.LeaverequestEntity>lambdaQuery()
                    .eq(myproject.entity.LeaverequestEntity::getUserid, user.getId())
                    .in(myproject.entity.LeaverequestEntity::getShenhe, "通过", "同意", "已通过", "审核通过")
                    .le(myproject.entity.LeaverequestEntity::getLeavestartdate, targetDate)
                    .ge(myproject.entity.LeaverequestEntity::getLeaveenddate, targetDate)) > 0) continue;

            if (StringUtils.isBlank(rule.getWorkstarttime()) || StringUtils.isBlank(rule.getWorkendtime())) {
                continue;
            }

            List<CheckinonattendanceEntity> checkins = getCheckins(user.getId(), startOfDay, endOfDay);
            if (CollUtil.isEmpty(checkins)) {
                saveException(user, targetDate, "旷工", "当天未产生任何打卡记录");
                continue;
            }

            Date ruleStartTime = parseRuleTime(dateStr, rule.getWorkstarttime());
            Date ruleEndTime = parseRuleTime(dateStr, rule.getWorkendtime());

            CheckinonattendanceEntity signIn = findFirstByStatus(checkins, "签到");
            CheckinonattendanceEntity signOut = findLastByStatus(checkins, "签退");

            if (signIn == null && signOut == null) {
                signIn = checkins.get(0);
                if (checkins.size() > 1) {
                    signOut = checkins.get(checkins.size() - 1);
                }
            }

            if (signIn != null) {
                long lateMinutes = (signIn.getCheckintime().getTime() - ruleStartTime.getTime()) / 60000;
                if (lateMinutes > 0) {
                    String type = "迟到";
                    if (rule.getLateserious() != null && lateMinutes >= rule.getLateserious()) {
                        type = "严重迟到";
                    } else if (rule.getLatemild() != null && lateMinutes >= rule.getLatemild()) {
                        type = "轻微迟到";
                    }
                    saveException(user, targetDate, type, "签到晚于规定时间 " + lateMinutes + " 分钟");
                }
            } else {
                saveException(user, targetDate, "早退(或缺卡)", "仅存在签退记录，缺少签到记录");
            }

            if (signOut != null) {
                long earlyMinutes = (ruleEndTime.getTime() - signOut.getCheckintime().getTime()) / 60000;
                if (earlyMinutes > 0) {
                    saveException(user, targetDate, "早退", "签退早于规定时间 " + earlyMinutes + " 分钟");
                }
            } else {
                saveException(user, targetDate, "早退(或缺卡)", "仅存在签到记录，缺少签退记录");
            }
        }
    }

    private void normalizeForSave(AttendanceExceptionEntity entity) {
        if (entity.getExceptiondate() == null) {
            throw new ServerException("请选择异常日期");
        }
        if (StringUtils.isBlank(entity.getExceptiontype())) {
            throw new ServerException("请选择异常类型");
        }
        if (StringUtils.isBlank(entity.getExceptiondetail())) {
            throw new ServerException("请输入异常说明");
        }
        sanitizeTextFields(entity);
        String status = normalizeStatus(entity.getShenhe(), entity.getAppealreason());
        entity.setShenhe(StringUtils.isBlank(status) ? STATUS_PENDING : status);
        if (!STATUS_REJECTED.equals(entity.getShenhe()) && !STATUS_APPROVED.equals(entity.getShenhe())) {
            entity.setShenhehuifu(null);
            entity.setAdduserid(null);
            entity.setAddusername(null);
        }
    }

    private void normalizeForUpdate(AttendanceExceptionEntity entity, AttendanceExceptionEntity origin) {
        if (isReviewedStatus(origin.getShenhe(), origin.getAppealreason())) {
            throw new ServerException("已完成审核的异常考勤不能直接修改");
        }
        if (entity.getExceptiondate() == null) {
            entity.setExceptiondate(origin.getExceptiondate());
        }
        if (StringUtils.isBlank(entity.getExceptiontype())) {
            entity.setExceptiontype(origin.getExceptiontype());
        }
        if (StringUtils.isBlank(entity.getExceptiondetail())) {
            entity.setExceptiondetail(origin.getExceptiondetail());
        }
        if (entity.getDuration() == null) {
            entity.setDuration(origin.getDuration());
        }
        if (entity.getUserid() == null) {
            entity.setUserid(origin.getUserid());
        }
        if (StringUtils.isBlank(entity.getUsername())) {
            entity.setUsername(origin.getUsername());
        }
        if (entity.getAppealreason() == null) {
            entity.setAppealreason(origin.getAppealreason());
        }
        if (entity.getProofmaterial() == null) {
            entity.setProofmaterial(origin.getProofmaterial());
        }
        sanitizeTextFields(entity);

        String status = normalizeStatus(entity.getShenhe(), entity.getAppealreason());
        if (STATUS_APPROVED.equals(status) || STATUS_REJECTED.equals(status)) {
            throw new ServerException("请通过审核接口处理申诉结果");
        }
        if (StringUtils.isBlank(status)) {
            status = normalizeStatus(origin.getShenhe(), entity.getAppealreason());
        }
        entity.setShenhe(StringUtils.isBlank(status) ? STATUS_PENDING : status);
        entity.setShenhehuifu(origin.getShenhehuifu());
        entity.setAdduserid(origin.getAdduserid());
        entity.setAddusername(origin.getAddusername());
    }

    private void sanitizeTextFields(AttendanceExceptionEntity entity) {
        entity.setAppealreason(StringUtils.trimToNull(entity.getAppealreason()));
        entity.setProofmaterial(StringUtils.trimToNull(entity.getProofmaterial()));
        entity.setShenhehuifu(StringUtils.trimToNull(entity.getShenhehuifu()));
    }

    private List<AttendanceExceptionVO> normalizeVoList(List<AttendanceExceptionVO> list) {
        return list.stream().map(this::normalizeVo).collect(Collectors.toList());
    }

    private AttendanceExceptionVO normalizeVo(AttendanceExceptionVO vo) {
        if (vo == null) {
            return null;
        }
        vo.setShenhe(normalizeStatus(vo.getShenhe(), vo.getAppealreason()));
        return vo;
    }

    private String normalizeStatus(String status, String appealReason) {
        String normalized = StringUtils.trimToNull(status);
        if (normalized == null) {
            return StringUtils.isNotBlank(appealReason) ? STATUS_APPEALING : null;
        }
        if (Arrays.asList("待处理", "未审核", "待审核").contains(normalized)) {
            return StringUtils.isNotBlank(appealReason) ? STATUS_APPEALING : STATUS_PENDING;
        }
        if (Arrays.asList("申诉中").contains(normalized)) {
            return STATUS_APPEALING;
        }
        if (Arrays.asList("通过", "审核通过").contains(normalized)) {
            return STATUS_APPROVED;
        }
        if (Arrays.asList("驳回", "审核不通过", "拒绝").contains(normalized)) {
            return STATUS_REJECTED;
        }
        return normalized;
    }

    private List<String> getRawStatusCandidates(String normalizedStatus) {
        if (STATUS_PENDING.equals(normalizedStatus)) {
            return Arrays.asList("待处理", "未审核", "待审核");
        }
        if (STATUS_APPEALING.equals(normalizedStatus)) {
            return Collections.singletonList("申诉中");
        }
        if (STATUS_APPROVED.equals(normalizedStatus)) {
            return Arrays.asList("通过", "审核通过");
        }
        if (STATUS_REJECTED.equals(normalizedStatus)) {
            return Arrays.asList("驳回", "审核不通过", "拒绝");
        }
        return Collections.singletonList(normalizedStatus);
    }

    private boolean isReviewedStatus(String status, String appealReason) {
        String normalized = normalizeStatus(status, appealReason);
        return STATUS_APPROVED.equals(normalized) || STATUS_REJECTED.equals(normalized);
    }

    private boolean isLockedException(AttendanceExceptionEntity entity) {
        String status = normalizeStatus(entity.getShenhe(), entity.getAppealreason());
        return STATUS_APPEALING.equals(status) || STATUS_APPROVED.equals(status) || STATUS_REJECTED.equals(status);
    }

    private boolean hasLockedExceptions(Long userId, Date targetDate) {
        LambdaQueryWrapper<AttendanceExceptionEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(AttendanceExceptionEntity::getUserid, userId)
                .eq(AttendanceExceptionEntity::getExceptiondate, targetDate);
        List<AttendanceExceptionEntity> records = baseMapper.selectList(wrapper);
        return records.stream().anyMatch(this::isLockedException);
    }

    private void clearPendingExceptions(Long userId, Date targetDate) {
        LambdaQueryWrapper<AttendanceExceptionEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(AttendanceExceptionEntity::getUserid, userId)
                .eq(AttendanceExceptionEntity::getExceptiondate, targetDate)
                .in(AttendanceExceptionEntity::getShenhe, getRawStatusCandidates(STATUS_PENDING))
                .and(inner -> inner.isNull(AttendanceExceptionEntity::getAppealreason)
                        .or()
                        .eq(AttendanceExceptionEntity::getAppealreason, ""));
        baseMapper.delete(wrapper);
    }

    private AttendanceRuleEntity matchRule(UsersEntity user, List<AttendanceRuleEntity> allRules, AttendanceRuleEntity globalRule) {
        if (user.getDepartmentId() == null) {
            return globalRule;
        }
        return allRules.stream()
                .filter(rule -> user.getDepartmentId().equals(rule.getDepartmentid()))
                .findFirst()
                .orElse(globalRule);
    }

    private List<CheckinonattendanceEntity> getCheckins(Long userId, Date startOfDay, Date endOfDay) {
        LambdaQueryWrapper<CheckinonattendanceEntity> checkinWrapper = Wrappers.lambdaQuery();
        checkinWrapper.eq(CheckinonattendanceEntity::getUserid, userId)
                .between(CheckinonattendanceEntity::getCheckintime, startOfDay, endOfDay)
                .orderByAsc(CheckinonattendanceEntity::getCheckintime);
        return checkinonattendanceDao.selectList(checkinWrapper);
    }

    private Date parseRuleTime(String dateStr, String timeStr) {
        String fullTime = dateStr + " " + timeStr;
        if (fullTime.split(":").length == 2) {
            fullTime += ":00";
        }
        return DateUtil.parseDateTime(fullTime);
    }

    private CheckinonattendanceEntity findFirstByStatus(List<CheckinonattendanceEntity> checkins, String status) {
        return checkins.stream()
                .filter(checkin -> status.equals(checkin.getStatus()))
                .findFirst()
                .orElse(null);
    }

    private CheckinonattendanceEntity findLastByStatus(List<CheckinonattendanceEntity> checkins, String status) {
        CheckinonattendanceEntity result = null;
        for (CheckinonattendanceEntity checkin : checkins) {
            if (status.equals(checkin.getStatus())) {
                result = checkin;
            }
        }
        return result;
    }

    private void saveException(UsersEntity user, Date targetDate, String exceptionType, String exceptionDetail) {
        AttendanceExceptionEntity entity = new AttendanceExceptionEntity();
        entity.setUserid(user.getId());
        entity.setUsername(user.getName());
        entity.setExceptiondate(targetDate);
        entity.setExceptiontype(exceptionType);
        entity.setExceptiondetail(exceptionDetail);
        entity.setShenhe(STATUS_PENDING);
        baseMapper.insert(entity);
    }
}
