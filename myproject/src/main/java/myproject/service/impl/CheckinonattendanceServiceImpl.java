package myproject.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import myproject.common.exception.ServerException;
import myproject.common.excel.ExcelFinishCallBack;
import myproject.common.impl.BaseServiceImpl;
import myproject.common.page.PageResult;
import myproject.common.utils.DateUtils;
import myproject.common.utils.ExcelUtils;
import myproject.convert.CheckinonattendanceConvert;
import myproject.dao.AttendanceRuleDao;
import myproject.dao.CheckinonattendanceDao;
import myproject.dao.UsersDao;
import myproject.entity.AttendanceRuleEntity;
import myproject.entity.CheckinonattendanceEntity;
import myproject.entity.UsersEntity;
import myproject.query.CheckinonattendanceQuery;
import myproject.service.CheckinonattendanceService;
import myproject.vo.CheckinonattendanceVO;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 考勤打卡
 */
@Service
@AllArgsConstructor
public class CheckinonattendanceServiceImpl extends BaseServiceImpl<CheckinonattendanceDao, CheckinonattendanceEntity>
        implements CheckinonattendanceService {
    private final UsersDao usersDao;
    private final AttendanceRuleDao attendanceRuleDao;
    private final myproject.common.permission.BackendPermissionService permissions;

    @Override
    public PageResult<CheckinonattendanceVO> page(CheckinonattendanceQuery query) {
        IPage<CheckinonattendanceEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(CheckinonattendanceConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<CheckinonattendanceVO> queryList(CheckinonattendanceQuery query) {
        return CheckinonattendanceConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    private LambdaQueryWrapper<CheckinonattendanceEntity> getWrapper(CheckinonattendanceQuery query) {
        LambdaQueryWrapper<CheckinonattendanceEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(query.getId() != null, CheckinonattendanceEntity::getId, query.getId());
        wrapper.eq(StringUtils.isNotEmpty(query.getStatus()), CheckinonattendanceEntity::getStatus, query.getStatus());
        wrapper.between(ArrayUtils.isNotEmpty(query.getCheckintime()), CheckinonattendanceEntity::getCheckintime,
                ArrayUtils.isNotEmpty(query.getCheckintime()) ? query.getCheckintime()[0] : null,
                ArrayUtils.isNotEmpty(query.getCheckintime()) ? query.getCheckintime()[1] : null);
        wrapper.like(StringUtils.isNotEmpty(query.getName()), CheckinonattendanceEntity::getName, query.getName());
        wrapper.in(query.getUserIds() != null && !query.getUserIds().isEmpty(), CheckinonattendanceEntity::getUserid, query.getUserIds());
        wrapper.eq(query.getUserid() != null, CheckinonattendanceEntity::getUserid, query.getUserid());
        wrapper.like(StringUtils.isNotEmpty(query.getUsername()), CheckinonattendanceEntity::getUsername, query.getUsername());
        wrapper.eq(StringUtils.isNotEmpty(query.getAttendancecategory()), CheckinonattendanceEntity::getAttendancecategory, query.getAttendancecategory());
        wrapper.eq(StringUtils.isNotEmpty(query.getCheckinmethod()), CheckinonattendanceEntity::getCheckinmethod, query.getCheckinmethod());
        wrapper.eq(StringUtils.isNotEmpty(query.getGpsresult()), CheckinonattendanceEntity::getGpsresult, query.getGpsresult());
        wrapper.between(ArrayUtils.isNotEmpty(query.getAddtime()), CheckinonattendanceEntity::getAddtime,
                ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[0] : null,
                ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[1] : null);
        wrapper.orderByDesc(CheckinonattendanceEntity::getCheckintime);
        return wrapper;
    }

    @Override
    public void save(CheckinonattendanceVO vo) {
        CheckinonattendanceEntity entity = CheckinonattendanceConvert.INSTANCE.convert(vo);
        entity.setId(null);
        if (!permissions.isHr()) {
            entity.setUserid(permissions.getCurrentUserId());
            permissions.ensureCanOperateOwnApplicant(entity.getUserid());
            entity.setCheckintime(new Date());
        }
        prepareForPersist(entity, null);
        baseMapper.insert(entity);
    }

    @Override
    public void update(CheckinonattendanceVO vo) {
        permissions.ensureHr();
        if (vo.getId() == null) {
            throw new ServerException("打卡记录不存在");
        }
        CheckinonattendanceEntity origin = getById(vo.getId());
        if (origin == null) {
            throw new ServerException("打卡记录不存在");
        }
        CheckinonattendanceEntity entity = CheckinonattendanceConvert.INSTANCE.convert(vo);
        prepareForPersist(entity, origin);
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        permissions.ensureHr();
        removeByIds(idList);
    }

    @Override
    @SneakyThrows
    public void export(CheckinonattendanceQuery query) {
        List<CheckinonattendanceVO> list = CheckinonattendanceConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
        ExcelUtils.excelExport(CheckinonattendanceVO.class, "考勤打卡" + DateUtils.format(new Date()), null, list);
    }

    @Override
    @SneakyThrows
    public void importcheckinonattendance(File file) {
        ExcelUtils.readAnalysis(file, CheckinonattendanceVO.class, new ExcelFinishCallBack<CheckinonattendanceVO>() {
            @Override
            public void doAfterAllAnalysed(List<CheckinonattendanceVO> result) {
                saveCheckinonattendances(result);
            }

            @Override
            public void doSaveBatch(List<CheckinonattendanceVO> result) {
                saveCheckinonattendances(result);
            }

            private void saveCheckinonattendances(List<CheckinonattendanceVO> result) {
                List<CheckinonattendanceEntity> entities = CheckinonattendanceConvert.INSTANCE.convertEntityList(result);
                for (CheckinonattendanceEntity entity : entities) prepareForPersist(entity, null);
                saveBatch(entities);
            }
        });
    }

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<CheckinonattendanceEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<CheckinonattendanceEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<CheckinonattendanceEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }

    private void prepareForPersist(CheckinonattendanceEntity entity, CheckinonattendanceEntity origin) {
        mergeOrigin(entity, origin);

        if (StringUtils.isBlank(entity.getStatus())) {
            throw new ServerException("请选择签到或签退");
        }
        if (entity.getUserid() == null) {
            throw new ServerException("缺少打卡用户信息");
        }

        UsersEntity user = usersDao.selectById(entity.getUserid());
        if (user == null) {
            throw new ServerException("打卡用户不存在");
        }

        entity.setUsername(StringUtils.defaultIfBlank(entity.getUsername(), user.getName()));
        entity.setAttendancecategory(StringUtils.defaultIfBlank(entity.getAttendancecategory(), "内勤"));
        entity.setCheckintime(entity.getCheckintime() == null ? new Date() : entity.getCheckintime());
        entity.setName(StringUtils.defaultIfBlank(entity.getName(), entity.getAttendancecategory() + entity.getStatus() + "打卡"));
        entity.setLocationname(StringUtils.trimToNull(entity.getLocationname()));

        AttendanceRuleEntity rule = resolveActiveRule(user);
        validateGpsAttendance(entity, rule);
    }

    private void mergeOrigin(CheckinonattendanceEntity entity, CheckinonattendanceEntity origin) {
        if (origin == null) {
            return;
        }
        if (StringUtils.isBlank(entity.getStatus())) {
            entity.setStatus(origin.getStatus());
        }
        if (entity.getCheckintime() == null) {
            entity.setCheckintime(origin.getCheckintime());
        }
        if (StringUtils.isBlank(entity.getName())) {
            entity.setName(origin.getName());
        }
        if (entity.getUserid() == null) {
            entity.setUserid(origin.getUserid());
        }
        if (StringUtils.isBlank(entity.getUsername())) {
            entity.setUsername(origin.getUsername());
        }
        if (StringUtils.isBlank(entity.getAttendancecategory())) {
            entity.setAttendancecategory(origin.getAttendancecategory());
        }
        if (StringUtils.isBlank(entity.getCheckinmethod())) {
            entity.setCheckinmethod(origin.getCheckinmethod());
        }
        if (StringUtils.isBlank(entity.getLocationname())) {
            entity.setLocationname(origin.getLocationname());
        }
        if (entity.getLatitude() == null) {
            entity.setLatitude(origin.getLatitude());
        }
        if (entity.getLongitude() == null) {
            entity.setLongitude(origin.getLongitude());
        }
        if (entity.getGpsdistance() == null) {
            entity.setGpsdistance(origin.getGpsdistance());
        }
        if (StringUtils.isBlank(entity.getGpsresult())) {
            entity.setGpsresult(origin.getGpsresult());
        }
    }

    private AttendanceRuleEntity resolveActiveRule(UsersEntity user) {
        List<AttendanceRuleEntity> activeRules = attendanceRuleDao.selectList(
                Wrappers.<AttendanceRuleEntity>lambdaQuery()
                        .eq(AttendanceRuleEntity::getStatus, "启用")
        );
        AttendanceRuleEntity globalRule = activeRules.stream()
                .filter(rule -> rule.getDepartmentid() == null)
                .findFirst()
                .orElse(null);
        if (user.getDepartmentId() == null) {
            return globalRule;
        }
        return activeRules.stream()
                .filter(rule -> user.getDepartmentId().equals(rule.getDepartmentid()))
                .findFirst()
                .orElse(globalRule);
    }

    private void validateGpsAttendance(CheckinonattendanceEntity entity, AttendanceRuleEntity rule) {
        boolean hasGps = entity.getLatitude() != null && entity.getLongitude() != null;
        boolean isFieldAttendance = "外勤".equals(entity.getAttendancecategory());

        if (isFieldAttendance) {
            if (!hasGps) {
                throw new ServerException("外勤打卡需要先完成定位");
            }
            if (rule != null && !"是".equals(StringUtils.defaultIfBlank(rule.getAllowfieldattendance(), "否"))) {
                throw new ServerException("当前考勤规则未开启外勤定位打卡");
            }
            entity.setCheckinmethod("GPS定位");
            entity.setGpsresult("外勤打卡");
            if (StringUtils.isBlank(entity.getLocationname())) {
                entity.setLocationname(formatCoordinate(entity.getLatitude(), entity.getLongitude()));
            }
            if (rule != null && rule.getWorklatitude() != null && rule.getWorklongitude() != null) {
                entity.setGpsdistance(roundDistance(calculateDistanceMeter(
                        entity.getLatitude(),
                        entity.getLongitude(),
                        rule.getWorklatitude(),
                        rule.getWorklongitude()
                )));
            } else {
                entity.setGpsdistance(null);
            }
            return;
        }

        if (rule == null || rule.getWorklatitude() == null || rule.getWorklongitude() == null || rule.getGpsrange() == null) {
            entity.setCheckinmethod(hasGps ? "GPS定位" : StringUtils.defaultIfBlank(entity.getCheckinmethod(), "普通打卡"));
            entity.setGpsresult(hasGps ? "未配置规则地点" : "未校验");
            if (hasGps && StringUtils.isBlank(entity.getLocationname())) {
                entity.setLocationname(formatCoordinate(entity.getLatitude(), entity.getLongitude()));
            }
            return;
        }

        if (!hasGps) {
            throw new ServerException("当前考勤规则要求使用GPS定位打卡");
        }

        double distance = calculateDistanceMeter(
                entity.getLatitude(),
                entity.getLongitude(),
                rule.getWorklatitude(),
                rule.getWorklongitude()
        );
        entity.setGpsdistance(roundDistance(distance));
        entity.setCheckinmethod("GPS定位");
        entity.setGpsresult(distance <= rule.getGpsrange() ? "范围内" : "范围外");

        if (StringUtils.isBlank(entity.getLocationname())) {
            entity.setLocationname(formatCoordinate(entity.getLatitude(), entity.getLongitude()));
        }

        if (distance > rule.getGpsrange()) {
            throw new ServerException("当前位置超出允许打卡范围，当前距离约 " + Math.round(distance) + " 米");
        }
    }

    private String formatCoordinate(Double latitude, Double longitude) {
        return latitude + "," + longitude;
    }

    private Double roundDistance(double distance) {
        return Math.round(distance * 100D) / 100D;
    }

    private double calculateDistanceMeter(double latitude1, double longitude1, double latitude2, double longitude2) {
        double earthRadius = 6371000D;
        double lat1 = Math.toRadians(latitude1);
        double lat2 = Math.toRadians(latitude2);
        double deltaLat = Math.toRadians(latitude2 - latitude1);
        double deltaLng = Math.toRadians(longitude2 - longitude1);
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }
}
