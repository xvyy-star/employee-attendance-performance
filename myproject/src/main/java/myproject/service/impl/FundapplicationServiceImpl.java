package myproject.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import myproject.common.page.PageResult;
import myproject.common.impl.BaseServiceImpl;
import myproject.convert.FundapplicationConvert;
import myproject.entity.FundapplicationEntity;
import myproject.query.FundapplicationQuery;
import myproject.vo.FundapplicationVO;
import myproject.dao.FundapplicationDao;
import myproject.service.FundapplicationService;
import myproject.common.utils.DateUtils;
import myproject.common.excel.ExcelFinishCallBack;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import myproject.common.utils.ExcelUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.io.File;

/**
* 出差申请
*
*/
@Service
@AllArgsConstructor
public class FundapplicationServiceImpl extends BaseServiceImpl<FundapplicationDao, FundapplicationEntity> implements FundapplicationService {
    private final myproject.common.permission.ApplicationWorkflow workflow;
    private final myproject.common.permission.BackendPermissionService permissions;

    @Override
    public PageResult<FundapplicationVO> page(FundapplicationQuery query) {
        IPage<FundapplicationEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(FundapplicationConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<FundapplicationVO> queryList(FundapplicationQuery query) {
        return FundapplicationConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    private LambdaQueryWrapper<FundapplicationEntity> getWrapper(FundapplicationQuery query){
        permissions.applyDeptUserScope(query);
        LambdaQueryWrapper<FundapplicationEntity> wrapper = Wrappers.lambdaQuery();
                    wrapper.eq(null!=query.getId(), FundapplicationEntity::getId, query.getId());
                    wrapper.between(ArrayUtils.isNotEmpty(query.getEndtime()), FundapplicationEntity::getEndtime, ArrayUtils.isNotEmpty(query.getEndtime()) ? query.getEndtime()[0] : null, ArrayUtils.isNotEmpty(query.getEndtime()) ? query.getEndtime()[1] : null);
                    wrapper.between(ArrayUtils.isNotEmpty(query.getStarttime()), FundapplicationEntity::getStarttime, ArrayUtils.isNotEmpty(query.getStarttime()) ? query.getStarttime()[0] : null, ArrayUtils.isNotEmpty(query.getStarttime()) ? query.getStarttime()[1] : null);
                    wrapper.eq(StringUtils.isNotEmpty(query.getApplicationname()), FundapplicationEntity::getApplicationname, query.getApplicationname());
                    wrapper.eq(StringUtils.isNotEmpty(query.getReasonforapplication()), FundapplicationEntity::getReasonforapplication, query.getReasonforapplication());
                    wrapper.in(query.getUserIds() != null && !query.getUserIds().isEmpty(), FundapplicationEntity::getUserid, query.getUserIds());
                    wrapper.eq(null!=query.getUserid(), FundapplicationEntity::getUserid, query.getUserid());
                    wrapper.eq(StringUtils.isNotEmpty(query.getUsername()), FundapplicationEntity::getUsername, query.getUsername());
                    wrapper.eq(StringUtils.isNotEmpty(query.getShenhe()), FundapplicationEntity::getShenhe, query.getShenhe());
                    wrapper.eq(StringUtils.isNotEmpty(query.getPhoto()), FundapplicationEntity::getPhoto, query.getPhoto());
                    wrapper.eq(null!=query.getAdduserid(), FundapplicationEntity::getAdduserid, query.getAdduserid());
                    wrapper.eq(StringUtils.isNotEmpty(query.getAddusername()), FundapplicationEntity::getAddusername, query.getAddusername());
                    wrapper.between(ArrayUtils.isNotEmpty(query.getAddtime()), FundapplicationEntity::getAddtime, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[0] : null, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[1] : null);
            return wrapper;
    }

    @Override
    public void save(FundapplicationVO vo) {
        FundapplicationEntity entity = prepareApplication(vo, workflow.currentApplicant());
        baseMapper.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(FundapplicationVO vo) {
        FundapplicationEntity origin = workflow.lockRecord(baseMapper, vo.getId());
        workflow.ensureEditable(origin.getUserid(), origin.getShenhe());
        FundapplicationEntity entity = FundapplicationConvert.INSTANCE.convert(vo);
        entity.setUserid(origin.getUserid());
        entity.setUsername(origin.getUsername());
        entity.setAddtime(origin.getAddtime());
        entity.setShenhe("待审核");
        entity.setAdduserid(null);
        entity.setAddusername(null);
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
            FundapplicationEntity origin = workflow.lockRecord(baseMapper, id);
            workflow.ensureEditable(origin.getUserid(), origin.getShenhe());
        }
        removeByIds(idList);
    }


    @Override
    @SneakyThrows
    public void export(FundapplicationQuery query) {
        List<FundapplicationVO> list = FundapplicationConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
        // 写到浏览器打开
        ExcelUtils.excelExport(FundapplicationVO.class, "出差申请" + DateUtils.format(new Date()), null, list);
    }

    @Override
    @SneakyThrows
    @Transactional(rollbackFor = Exception.class)
    public void importfundapplication(File file) {
        permissions.ensureHr();
        List<FundapplicationVO> rows = com.alibaba.excel.EasyExcel.read(file).head(FundapplicationVO.class).sheet().doReadSync();
        if (rows.size() > 10000) throw new myproject.common.exception.ServerException("单次导入最多10000条");
        for (FundapplicationVO row : rows) {
            FundapplicationEntity entity = prepareApplication(row, workflow.importedApplicant(row.getUserid()));
            baseMapper.insert(entity);
        }
    }

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<FundapplicationEntity> wrapper) {
        return baseMapper.selectValue(params, permissions.applyUserScope(wrapper, FundapplicationEntity::getUserid));
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<FundapplicationEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, permissions.applyUserScope(wrapper, FundapplicationEntity::getUserid));
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<FundapplicationEntity> wrapper) {
        return baseMapper.selectGroup(params, permissions.applyUserScope(wrapper, FundapplicationEntity::getUserid));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void review(FundapplicationVO vo) {
        FundapplicationEntity origin = workflow.lockRecord(baseMapper, vo.getId());
        String status = workflow.reviewStatus(origin.getUserid(), origin.getShenhe(), vo.getShenhe());
        myproject.entity.UsersEntity reviewer = workflow.currentApplicant();
        FundapplicationEntity entity = new FundapplicationEntity();
        entity.setId(origin.getId());
        entity.setShenhe(status);
        entity.setAdduserid(reviewer.getId());
        entity.setAddusername(reviewer.getName());
        updateById(entity);
    }

    private FundapplicationEntity prepareApplication(FundapplicationVO vo, myproject.entity.UsersEntity applicant) {
        FundapplicationEntity entity = FundapplicationConvert.INSTANCE.convert(vo);
        entity.setId(null);
        entity.setUserid(applicant.getId());
        entity.setUsername(applicant.getName());
        entity.setAddtime(new java.util.Date());
        entity.setShenhe("待审核");
        entity.setAdduserid(null);
        entity.setAddusername(null);
        validateApplication(entity, null);
        return entity;
    }

    private void validateApplication(FundapplicationEntity entity, FundapplicationEntity origin) {
        if (origin != null) {
            if (entity.getStarttime() == null) entity.setStarttime(origin.getStarttime());
            if (entity.getEndtime() == null) entity.setEndtime(origin.getEndtime());
        }
        workflow.validateDates(entity.getStarttime(), entity.getEndtime());
    }
}
