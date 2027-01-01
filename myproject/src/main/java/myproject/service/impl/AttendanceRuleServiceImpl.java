package myproject.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import myproject.common.exception.ServerException;
import myproject.common.impl.BaseServiceImpl;
import myproject.common.page.PageResult;
import myproject.convert.AttendanceRuleConvert;
import myproject.dao.AttendanceRuleDao;
import myproject.dao.UsersDao;
import myproject.entity.AttendanceRuleEntity;
import myproject.entity.UsersEntity;
import myproject.query.AttendanceRuleQuery;
import myproject.service.AttendanceRuleService;
import myproject.vo.AttendanceRuleVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class AttendanceRuleServiceImpl extends BaseServiceImpl<AttendanceRuleDao, AttendanceRuleEntity> implements AttendanceRuleService {
    private final UsersDao usersDao;

    @Override
    public PageResult<AttendanceRuleVO> page(AttendanceRuleQuery query) {
        IPage<AttendanceRuleEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(AttendanceRuleConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<AttendanceRuleVO> queryList(AttendanceRuleQuery query) {
        return AttendanceRuleConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    @Override
    public AttendanceRuleVO getCurrentRule(Long userId) {
        if (userId == null) {
            return null;
        }
        UsersEntity user = usersDao.selectById(userId);
        if (user == null) {
            return null;
        }
        return AttendanceRuleConvert.INSTANCE.convert(matchActiveRule(user));
    }

    private LambdaQueryWrapper<AttendanceRuleEntity> getWrapper(AttendanceRuleQuery query) {
        LambdaQueryWrapper<AttendanceRuleEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(query.getId() != null, AttendanceRuleEntity::getId, query.getId());
        wrapper.like(StringUtils.isNotEmpty(query.getName()), AttendanceRuleEntity::getName, query.getName());
        wrapper.eq(query.getDepartmentid() != null, AttendanceRuleEntity::getDepartmentid, query.getDepartmentid());
        wrapper.like(StringUtils.isNotEmpty(query.getDepartmentname()), AttendanceRuleEntity::getDepartmentname, query.getDepartmentname());
        wrapper.eq(StringUtils.isNotEmpty(query.getRuletype()), AttendanceRuleEntity::getRuletype, query.getRuletype());
        wrapper.eq(StringUtils.isNotEmpty(query.getStatus()), AttendanceRuleEntity::getStatus, query.getStatus());
        wrapper.orderByAsc(AttendanceRuleEntity::getDepartmentid).orderByDesc(AttendanceRuleEntity::getAddtime);
        return wrapper;
    }

    @Override
    public void save(AttendanceRuleVO vo) {
        AttendanceRuleEntity entity = AttendanceRuleConvert.INSTANCE.convert(vo);
        normalizeRule(entity);
        baseMapper.insert(entity);
    }

    @Override
    public void update(AttendanceRuleVO vo) {
        AttendanceRuleEntity entity = AttendanceRuleConvert.INSTANCE.convert(vo);
        if (entity.getId() == null) {
            throw new ServerException("考勤规则不存在");
        }
        normalizeRule(entity);
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        removeByIds(idList);
    }

    private void normalizeRule(AttendanceRuleEntity entity) {
        if (StringUtils.isBlank(entity.getName())) {
            throw new ServerException("规则名称不能为空");
        }
        entity.setDepartmentname(StringUtils.trimToNull(entity.getDepartmentname()));
        entity.setWorklocation(StringUtils.trimToNull(entity.getWorklocation()));
        entity.setAllowfieldattendance(StringUtils.defaultIfBlank(entity.getAllowfieldattendance(), "否"));
        entity.setRuletype(StringUtils.defaultIfBlank(entity.getRuletype(), "固定排班"));
        entity.setStatus(StringUtils.defaultIfBlank(entity.getStatus(), "启用"));
        if (entity.getGpsrange() == null) {
            entity.setGpsrange(500);
        }
        boolean hasLat = entity.getWorklatitude() != null;
        boolean hasLng = entity.getWorklongitude() != null;
        if (hasLat ^ hasLng) {
            throw new ServerException("考勤地点经纬度需要同时填写");
        }
        if ((hasLat && StringUtils.isBlank(entity.getWorklocation())) || (!hasLat && StringUtils.isNotBlank(entity.getWorklocation()))) {
            if (!hasLat) {
                entity.setWorklocation(null);
            }
        }
    }

    private AttendanceRuleEntity matchActiveRule(UsersEntity user) {
        List<AttendanceRuleEntity> activeRules = baseMapper.selectList(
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
}
