package myproject.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import myproject.common.exception.ServerException;
import myproject.common.impl.BaseServiceImpl;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.utils.GloabUtils;
import myproject.convert.OvertimeConvert;
import myproject.entity.OvertimeEntity;
import myproject.query.OvertimeQuery;
import myproject.vo.OvertimeVO;
import myproject.dao.OvertimeDao;
import myproject.service.OvertimeService;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

@Service
@AllArgsConstructor
public class OvertimeServiceImpl extends BaseServiceImpl<OvertimeDao, OvertimeEntity> implements OvertimeService {
    private final myproject.common.permission.ApplicationWorkflow workflow;

    private static final String STATUS_PENDING = "待审核";
    private static final String STATUS_APPROVED = "通过";
    private static final String STATUS_REJECTED = "拒绝";
    private static final List<DateTimeFormatter> TIME_FORMATTERS = Arrays.asList(
            DateTimeFormatter.ofPattern("H:mm"),
            DateTimeFormatter.ofPattern("HH:mm"),
            DateTimeFormatter.ofPattern("H:mm:ss"),
            DateTimeFormatter.ofPattern("HH:mm:ss")
    );
    private final BackendPermissionService backendPermissionService;

    @Override
    public PageResult<OvertimeVO> page(OvertimeQuery query) {
        IPage<OvertimeEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(OvertimeConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<OvertimeVO> queryList(OvertimeQuery query) {
        return OvertimeConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    private LambdaQueryWrapper<OvertimeEntity> getWrapper(OvertimeQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        LambdaQueryWrapper<OvertimeEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(null != query.getId(), OvertimeEntity::getId, query.getId());
        wrapper.between(ArrayUtils.isNotEmpty(query.getOvertimedate()), OvertimeEntity::getOvertimedate, ArrayUtils.isNotEmpty(query.getOvertimedate()) ? query.getOvertimedate()[0] : null, ArrayUtils.isNotEmpty(query.getOvertimedate()) ? query.getOvertimedate()[1] : null);
        wrapper.eq(StringUtils.isNotEmpty(query.getOvertimetype()), OvertimeEntity::getOvertimetype, query.getOvertimetype());
        wrapper.in(query.getUserIds() != null && !query.getUserIds().isEmpty(), OvertimeEntity::getUserid, query.getUserIds());
        wrapper.eq(null != query.getUserid(), OvertimeEntity::getUserid, query.getUserid());
        wrapper.like(StringUtils.isNotEmpty(query.getUsername()), OvertimeEntity::getUsername, query.getUsername());
        wrapper.eq(StringUtils.isNotEmpty(query.getShenhe()), OvertimeEntity::getShenhe, query.getShenhe());
        return wrapper;
    }

    @Override
    public void save(OvertimeVO vo) {
        OvertimeEntity entity = prepareApplication(vo, workflow.currentApplicant());
        baseMapper.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(OvertimeVO vo) {
        OvertimeEntity origin = workflow.lockRecord(baseMapper, vo.getId());
        workflow.ensureEditable(origin.getUserid(), origin.getShenhe());
        OvertimeEntity entity = OvertimeConvert.INSTANCE.convert(vo);
        entity.setUserid(origin.getUserid());
        entity.setUsername(origin.getUsername());
        entity.setAddtime(origin.getAddtime());
        entity.setShenhe("待审核");
        entity.setAdduserid(null);
        entity.setAddusername(null);
        entity.setShenhehuifu(null);
        validateApplication(entity, origin);
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        if (idList == null || idList.isEmpty() || idList.stream().anyMatch(java.util.Objects::isNull)) {
            throw new myproject.common.exception.ServerException("请选择申请记录");
        }
        for (Long id : idList.stream().distinct().sorted().collect(java.util.stream.Collectors.toList())) {
            OvertimeEntity origin = workflow.lockRecord(baseMapper, id);
            workflow.ensureEditable(origin.getUserid(), origin.getShenhe());
        }
        removeByIds(idList);
    }

    private void normalizeForApply(OvertimeEntity entity, OvertimeEntity origin) {
        if (origin != null && !STATUS_PENDING.equals(defaultStatus(origin.getShenhe()))) {
            throw new ServerException("已审核的加班申请不能修改");
        }
        validateBaseFields(entity, origin);
        entity.setDuration(calculateDuration(entity.getStarttime(), entity.getEndtime()));
        entity.setShenhe(STATUS_PENDING);
        entity.setShenhehuifu(null);
        entity.setAdduserid(null);
        entity.setAddusername(null);
        if (origin != null) {
            if (entity.getUserid() == null) {
                entity.setUserid(origin.getUserid());
            }
            if (StringUtils.isBlank(entity.getUsername())) {
                entity.setUsername(origin.getUsername());
            }
        }
    }



    private void validateBaseFields(OvertimeEntity entity, OvertimeEntity origin) {
        if (entity.getOvertimedate() == null && origin == null) {
            throw new ServerException("请选择加班日期");
        }
        if (StringUtils.isBlank(entity.getStarttime()) && origin == null) {
            throw new ServerException("请选择开始时间");
        }
        if (StringUtils.isBlank(entity.getEndtime()) && origin == null) {
            throw new ServerException("请选择结束时间");
        }
        if (StringUtils.isBlank(entity.getOvertimetype()) && origin == null) {
            throw new ServerException("请选择加班类型");
        }
        if (StringUtils.isBlank(entity.getReason()) && origin == null) {
            throw new ServerException("请填写加班事由");
        }
        if (origin != null) {
            if (entity.getOvertimedate() == null) {
                entity.setOvertimedate(origin.getOvertimedate());
            }
            if (StringUtils.isBlank(entity.getStarttime())) {
                entity.setStarttime(origin.getStarttime());
            }
            if (StringUtils.isBlank(entity.getEndtime())) {
                entity.setEndtime(origin.getEndtime());
            }
            if (StringUtils.isBlank(entity.getOvertimetype())) {
                entity.setOvertimetype(origin.getOvertimetype());
            }
            if (StringUtils.isBlank(entity.getReason())) {
                entity.setReason(origin.getReason());
            }
        }
        parseTime(entity.getStarttime());
        parseTime(entity.getEndtime());
    }



    private LocalTime parseTime(String timeStr) {
        if (StringUtils.isBlank(timeStr)) {
            throw new ServerException("加班时间不能为空");
        }
        for (DateTimeFormatter formatter : TIME_FORMATTERS) {
            try {
                return LocalTime.parse(timeStr.trim(), formatter);
            } catch (DateTimeParseException ignored) {
            }
        }
        throw new ServerException("加班时间格式不正确，请使用HH:mm");
    }

    private Float calculateDuration(String starttime, String endtime) {
        LocalTime start = parseTime(starttime);
        LocalTime end = parseTime(endtime);
        long minutes = Duration.between(start, end).toMinutes();
        if (minutes <= 0) {
            throw new ServerException("结束时间必须晚于开始时间");
        }
        return BigDecimal.valueOf(minutes)
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP)
                .floatValue();
    }

    private String defaultStatus(String status) {
        return StringUtils.isBlank(status) || "未审核".equals(status) ? STATUS_PENDING : status;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void review(OvertimeVO vo) {
        OvertimeEntity origin = workflow.lockRecord(baseMapper, vo.getId());
        String status = workflow.reviewStatus(origin.getUserid(), origin.getShenhe(), vo.getShenhe());
        myproject.entity.UsersEntity reviewer = workflow.currentApplicant();
        OvertimeEntity entity = new OvertimeEntity();
        entity.setId(origin.getId());
        entity.setShenhe(status);
        entity.setAdduserid(reviewer.getId());
        entity.setAddusername(reviewer.getName());
        entity.setShenhehuifu(StringUtils.trimToNull(vo.getShenhehuifu()));
        updateById(entity);
    }

    private OvertimeEntity prepareApplication(OvertimeVO vo, myproject.entity.UsersEntity applicant) {
        OvertimeEntity entity = OvertimeConvert.INSTANCE.convert(vo);
        entity.setId(null);
        entity.setUserid(applicant.getId());
        entity.setUsername(applicant.getName());
        entity.setAddtime(new java.util.Date());
        entity.setShenhe("待审核");
        entity.setAdduserid(null);
        entity.setAddusername(null);
        entity.setShenhehuifu(null);
        validateApplication(entity, null);
        return entity;
    }

    private void validateApplication(OvertimeEntity entity, OvertimeEntity origin) {
        normalizeForApply(entity, origin);
    }
}
