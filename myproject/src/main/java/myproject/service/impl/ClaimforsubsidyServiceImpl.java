package myproject.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import myproject.common.page.PageResult;
import myproject.common.impl.BaseServiceImpl;
import myproject.convert.ClaimforsubsidyConvert;
import myproject.entity.ClaimforsubsidyEntity;
import myproject.query.ClaimforsubsidyQuery;
import myproject.vo.ClaimforsubsidyVO;
import myproject.dao.ClaimforsubsidyDao;
import myproject.service.ClaimforsubsidyService;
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
* 补助申领
*
*/
@Service
@AllArgsConstructor
public class ClaimforsubsidyServiceImpl extends BaseServiceImpl<ClaimforsubsidyDao, ClaimforsubsidyEntity> implements ClaimforsubsidyService {
    private final myproject.common.permission.ApplicationWorkflow workflow;
    private final myproject.common.permission.BackendPermissionService permissions;

    @Override
    public PageResult<ClaimforsubsidyVO> page(ClaimforsubsidyQuery query) {
        IPage<ClaimforsubsidyEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(ClaimforsubsidyConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<ClaimforsubsidyVO> queryList(ClaimforsubsidyQuery query) {
        return ClaimforsubsidyConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    private LambdaQueryWrapper<ClaimforsubsidyEntity> getWrapper(ClaimforsubsidyQuery query){
        permissions.applyDeptUserScope(query);
        LambdaQueryWrapper<ClaimforsubsidyEntity> wrapper = Wrappers.lambdaQuery();
                    wrapper.eq(null!=query.getId(), ClaimforsubsidyEntity::getId, query.getId());
                    wrapper.eq(StringUtils.isNotEmpty(query.getName()), ClaimforsubsidyEntity::getName, query.getName());
                    wrapper.eq(StringUtils.isNotEmpty(query.getClaimantdepartment()), ClaimforsubsidyEntity::getClaimantdepartment, query.getClaimantdepartment());
                    wrapper.eq(StringUtils.isNotEmpty(query.getClaimantposition()), ClaimforsubsidyEntity::getClaimantposition, query.getClaimantposition());
                    wrapper.between(ArrayUtils.isNotEmpty(query.getApplicationdate()), ClaimforsubsidyEntity::getApplicationdate, ArrayUtils.isNotEmpty(query.getApplicationdate()) ? query.getApplicationdate()[0] : null, ArrayUtils.isNotEmpty(query.getApplicationdate()) ? query.getApplicationdate()[1] : null);
                    wrapper.eq(StringUtils.isNotEmpty(query.getTypeofsubsidy()), ClaimforsubsidyEntity::getTypeofsubsidy, query.getTypeofsubsidy());
                    wrapper.eq(null!=query.getClaimamount(), ClaimforsubsidyEntity::getClaimamount, query.getClaimamount());
                    wrapper.eq(StringUtils.isNotEmpty(query.getRemarkinformation()), ClaimforsubsidyEntity::getRemarkinformation, query.getRemarkinformation());
                    wrapper.in(query.getUserIds() != null && !query.getUserIds().isEmpty(), ClaimforsubsidyEntity::getUserid, query.getUserIds());
                    wrapper.eq(null!=query.getUserid(), ClaimforsubsidyEntity::getUserid, query.getUserid());
                    wrapper.eq(StringUtils.isNotEmpty(query.getUsername()), ClaimforsubsidyEntity::getUsername, query.getUsername());
                    wrapper.eq(null!=query.getAdduserid(), ClaimforsubsidyEntity::getAdduserid, query.getAdduserid());
                    wrapper.eq(StringUtils.isNotEmpty(query.getAddusername()), ClaimforsubsidyEntity::getAddusername, query.getAddusername());
                    wrapper.eq(null!=query.getShenheid(), ClaimforsubsidyEntity::getShenheid, query.getShenheid());
                    wrapper.eq(StringUtils.isNotEmpty(query.getShenhe()), ClaimforsubsidyEntity::getShenhe, query.getShenhe());
                    wrapper.eq(StringUtils.isNotEmpty(query.getShenhehuifu()), ClaimforsubsidyEntity::getShenhehuifu, query.getShenhehuifu());
                    wrapper.between(ArrayUtils.isNotEmpty(query.getAddtime()), ClaimforsubsidyEntity::getAddtime, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[0] : null, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[1] : null);
            return wrapper;
    }

    @Override
    public void save(ClaimforsubsidyVO vo) {
        ClaimforsubsidyEntity entity = prepareApplication(vo, workflow.currentApplicant());
        baseMapper.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ClaimforsubsidyVO vo) {
        ClaimforsubsidyEntity origin = workflow.lockRecord(baseMapper, vo.getId());
        workflow.ensureEditable(origin.getUserid(), origin.getShenhe());
        ClaimforsubsidyEntity entity = ClaimforsubsidyConvert.INSTANCE.convert(vo);
        entity.setUserid(origin.getUserid());
        entity.setUsername(origin.getUsername());
        entity.setAddtime(origin.getAddtime());
        entity.setShenhe("待审核");
        entity.setAdduserid(null);
        entity.setAddusername(null);
        entity.setShenhehuifu(null);
        entity.setShenheid(origin.getShenheid());
        entity.setName(origin.getName());
        entity.setClaimantdepartment(origin.getClaimantdepartment());
        entity.setClaimantposition(origin.getClaimantposition());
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
            ClaimforsubsidyEntity origin = workflow.lockRecord(baseMapper, id);
            workflow.ensureEditable(origin.getUserid(), origin.getShenhe());
        }
        removeByIds(idList);
    }


    @Override
    @SneakyThrows
    public void export(ClaimforsubsidyQuery query) {
        List<ClaimforsubsidyVO> list = ClaimforsubsidyConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
        // 写到浏览器打开
        ExcelUtils.excelExport(ClaimforsubsidyVO.class, "补助申领" + DateUtils.format(new Date()), null, list);
    }

    @Override
    @SneakyThrows
    @Transactional(rollbackFor = Exception.class)
    public void importclaimforsubsidy(File file) {
        permissions.ensureHr();
        List<ClaimforsubsidyVO> rows = com.alibaba.excel.EasyExcel.read(file).head(ClaimforsubsidyVO.class).sheet().doReadSync();
        if (rows.size() > 10000) throw new myproject.common.exception.ServerException("单次导入最多10000条");
        for (ClaimforsubsidyVO row : rows) {
            ClaimforsubsidyEntity entity = prepareApplication(row, workflow.importedApplicant(row.getUserid()));
            baseMapper.insert(entity);
        }
    }

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<ClaimforsubsidyEntity> wrapper) {
        return baseMapper.selectValue(params, permissions.applyUserScope(wrapper, ClaimforsubsidyEntity::getUserid));
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<ClaimforsubsidyEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, permissions.applyUserScope(wrapper, ClaimforsubsidyEntity::getUserid));
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<ClaimforsubsidyEntity> wrapper) {
        return baseMapper.selectGroup(params, permissions.applyUserScope(wrapper, ClaimforsubsidyEntity::getUserid));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void review(ClaimforsubsidyVO vo) {
        ClaimforsubsidyEntity origin = workflow.lockRecord(baseMapper, vo.getId());
        String status = workflow.reviewStatus(origin.getUserid(), origin.getShenhe(), vo.getShenhe());
        myproject.entity.UsersEntity reviewer = workflow.currentApplicant();
        ClaimforsubsidyEntity entity = new ClaimforsubsidyEntity();
        entity.setId(origin.getId());
        entity.setShenhe(status);
        entity.setAdduserid(reviewer.getId());
        entity.setAddusername(reviewer.getName());
        entity.setShenhehuifu(StringUtils.trimToNull(vo.getShenhehuifu()));
        updateById(entity);
    }

    private ClaimforsubsidyEntity prepareApplication(ClaimforsubsidyVO vo, myproject.entity.UsersEntity applicant) {
        ClaimforsubsidyEntity entity = ClaimforsubsidyConvert.INSTANCE.convert(vo);
        entity.setId(null);
        entity.setUserid(applicant.getId());
        entity.setUsername(applicant.getName());
        entity.setAddtime(new java.util.Date());
        entity.setShenhe("待审核");
        entity.setAdduserid(null);
        entity.setAddusername(null);
        entity.setShenhehuifu(null);
        entity.setShenheid(null);
        entity.setName(applicant.getName());
        entity.setClaimantdepartment(applicant.getDepartmentname());
        entity.setClaimantposition(applicant.getPosition());
        validateApplication(entity, null);
        return entity;
    }

    private void validateApplication(ClaimforsubsidyEntity entity, ClaimforsubsidyEntity origin) {
        if (entity.getClaimamount() == null && origin != null) entity.setClaimamount(origin.getClaimamount());
        workflow.validateAmount(entity.getClaimamount());
    }
}
