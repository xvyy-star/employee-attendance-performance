package myproject.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import myproject.common.page.PageResult;
import myproject.common.impl.BaseServiceImpl;
import myproject.common.permission.BackendPermissionService;
import myproject.common.utils.GloabUtils;
import myproject.convert.TaskviewConvert;
import myproject.entity.TaskviewEntity;
import myproject.entity.UsersEntity;
import myproject.query.TaskviewQuery;
import myproject.vo.TaskviewVO;
import myproject.dao.TaskviewDao;
import myproject.dao.UsersDao;
import myproject.service.TaskviewService;
import myproject.common.utils.DateUtils;
import myproject.common.excel.ExcelFinishCallBack;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import myproject.common.utils.ExcelUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.io.File;
import java.util.stream.Collectors;

/**
* 任务查看
*
*/
@Service
@AllArgsConstructor
public class TaskviewServiceImpl extends BaseServiceImpl<TaskviewDao, TaskviewEntity> implements TaskviewService {
    private static final List<Long> EMPTY_SCOPE = Collections.singletonList(-1L);
    private final UsersDao usersDao;
    private final BackendPermissionService backendPermissionService;

    @Override
    public PageResult<TaskviewVO> page(TaskviewQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        IPage<TaskviewEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(TaskviewConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<TaskviewVO> queryList(TaskviewQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        return TaskviewConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    private LambdaQueryWrapper<TaskviewEntity> getWrapper(TaskviewQuery query){
        LambdaQueryWrapper<TaskviewEntity> wrapper = Wrappers.lambdaQuery();
                    List<Long> scopedUserIds = resolveScopedUserIds(query);
                    wrapper.eq(null!=query.getId(), TaskviewEntity::getId, query.getId());
                    wrapper.eq(StringUtils.isNotEmpty(query.getName()), TaskviewEntity::getName, query.getName());
                    wrapper.eq(StringUtils.isNotEmpty(query.getTasktype()), TaskviewEntity::getTasktype, query.getTasktype());
                    wrapper.eq(StringUtils.isNotEmpty(query.getTaskdescription()), TaskviewEntity::getTaskdescription, query.getTaskdescription());
                    wrapper.eq(StringUtils.isNotEmpty(query.getTaskpriority()), TaskviewEntity::getTaskpriority, query.getTaskpriority());
                    wrapper.eq(StringUtils.isNotEmpty(query.getPersonincharge()), TaskviewEntity::getPersonincharge, query.getPersonincharge());
                    wrapper.between(ArrayUtils.isNotEmpty(query.getTaskstartdate()), TaskviewEntity::getTaskstartdate, ArrayUtils.isNotEmpty(query.getTaskstartdate()) ? query.getTaskstartdate()[0] : null, ArrayUtils.isNotEmpty(query.getTaskstartdate()) ? query.getTaskstartdate()[1] : null);
                    wrapper.between(ArrayUtils.isNotEmpty(query.getTaskduedate()), TaskviewEntity::getTaskduedate, ArrayUtils.isNotEmpty(query.getTaskduedate()) ? query.getTaskduedate()[0] : null, ArrayUtils.isNotEmpty(query.getTaskduedate()) ? query.getTaskduedate()[1] : null);
                    wrapper.eq(StringUtils.isNotEmpty(query.getTasknotes()), TaskviewEntity::getTasknotes, query.getTasknotes());
                    wrapper.eq(StringUtils.isNotEmpty(query.getState()), TaskviewEntity::getState, query.getState());
                    wrapper.eq(null!=query.getAdduserid(), TaskviewEntity::getAdduserid, query.getAdduserid());
                    wrapper.eq(StringUtils.isNotEmpty(query.getAddusername()), TaskviewEntity::getAddusername, query.getAddusername());
                    wrapper.in(scopedUserIds != null && !scopedUserIds.isEmpty(), TaskviewEntity::getUserid, scopedUserIds);
                    wrapper.eq(null!=query.getUserid(), TaskviewEntity::getUserid, query.getUserid());
                    wrapper.eq(StringUtils.isNotEmpty(query.getUsername()), TaskviewEntity::getUsername, query.getUsername());
                    wrapper.between(ArrayUtils.isNotEmpty(query.getAddtime()), TaskviewEntity::getAddtime, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[0] : null, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[1] : null);
            return wrapper;
    }

    private List<Long> resolveScopedUserIds(TaskviewQuery query) {
        List<Long> queryUserIds = query.getUserIds();
        List<Long> deptUserIds = null;
        if (query.getDepartmentId() != null) {
            deptUserIds = usersDao.selectList(
                    Wrappers.<UsersEntity>lambdaQuery()
                            .eq(UsersEntity::getDepartmentId, query.getDepartmentId())
            ).stream().map(UsersEntity::getId).collect(Collectors.toList());
            if (deptUserIds.isEmpty()) {
                deptUserIds = EMPTY_SCOPE;
            }
        }
        if (queryUserIds != null && !queryUserIds.isEmpty()) {
            if (deptUserIds == null) {
                return queryUserIds;
            }
            Set<Long> intersection = new LinkedHashSet<>(queryUserIds);
            intersection.retainAll(deptUserIds);
            return intersection.isEmpty() ? EMPTY_SCOPE : new ArrayList<>(intersection);
        }
        return deptUserIds;
    }

    @Override
    public void save(TaskviewVO vo) {
        if (vo.getUserid() != null) {
            backendPermissionService.ensureCanReadApplicant(vo.getUserid());
        }
        if (backendPermissionService.isBackendUser()) {
            vo.setAdduserid(GloabUtils.getUserId());
            vo.setAddusername(GloabUtils.getUserInfo() != null ? GloabUtils.getUserInfo().getName() : null);
        }
        TaskviewEntity entity = TaskviewConvert.INSTANCE.convert(vo);
        baseMapper.insert(entity);
    }

    @Override
    public void update(TaskviewVO vo) {
        TaskviewEntity origin = getById(vo.getId());
        if (origin != null) {
            backendPermissionService.ensureCanReadApplicant(origin.getUserid());
        }
        if (vo.getUserid() != null) {
            backendPermissionService.ensureCanReadApplicant(vo.getUserid());
        }
        TaskviewEntity entity = TaskviewConvert.INSTANCE.convert(vo);
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        if (backendPermissionService.isBackendUser()) {
            List<TaskviewEntity> taskviews = listByIds(idList);
            for (TaskviewEntity taskview : taskviews) {
                backendPermissionService.ensureCanReadApplicant(taskview.getUserid());
            }
        }
        removeByIds(idList);
    }


    @Override
    @SneakyThrows
    public void export(TaskviewQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        List<TaskviewVO> list = TaskviewConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
        // 写到浏览器打开
        ExcelUtils.excelExport(TaskviewVO.class, "任务查看" + DateUtils.format(new Date()), null, list);
    }

    @Override
    @SneakyThrows
    public void importtaskview(File file) {
        ExcelUtils.readAnalysis(file, TaskviewVO.class, new ExcelFinishCallBack<TaskviewVO>() {
            @Override
            public void doAfterAllAnalysed(List<TaskviewVO> result) {
                saveTaskviews(result);
            }

            @Override
            public void doSaveBatch(List<TaskviewVO> result) {
                saveTaskviews(result);
            }

            private void saveTaskviews(List<TaskviewVO> result) {
                List<TaskviewEntity> TaskviewEntities = TaskviewConvert.INSTANCE.convertEntityList(result);
                saveBatch(TaskviewEntities);
            }
        });
    }

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<TaskviewEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<TaskviewEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<TaskviewEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }
}
