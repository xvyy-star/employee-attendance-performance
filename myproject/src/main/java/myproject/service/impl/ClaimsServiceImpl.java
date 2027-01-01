package myproject.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import myproject.common.page.PageResult;
import myproject.common.impl.BaseServiceImpl;
import myproject.convert.ClaimsConvert;
import myproject.entity.ClaimsEntity;
import myproject.query.ClaimsQuery;
import myproject.vo.ClaimsVO;
import myproject.dao.ClaimsDao;
import myproject.service.ClaimsService;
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
* 报销申请
*
*/
@Service
@AllArgsConstructor
public class ClaimsServiceImpl extends BaseServiceImpl<ClaimsDao, ClaimsEntity> implements ClaimsService {
    private final myproject.common.permission.ApplicationWorkflow workflow;
    private final myproject.common.permission.BackendPermissionService permissions;

    @Override
    public PageResult<ClaimsVO> page(ClaimsQuery query) {
        IPage<ClaimsEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(ClaimsConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<ClaimsVO> queryList(ClaimsQuery query) {
        return ClaimsConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    private LambdaQueryWrapper<ClaimsEntity> getWrapper(ClaimsQuery query){
        permissions.applyDeptUserScope(query);
        LambdaQueryWrapper<ClaimsEntity> wrapper = Wrappers.lambdaQuery();
                    wrapper.eq(null!=query.getId(), ClaimsEntity::getId, query.getId());
                    wrapper.eq(StringUtils.isNotEmpty(query.getName()), ClaimsEntity::getName, query.getName());
                    wrapper.eq(StringUtils.isNotEmpty(query.getApplicantdepartment()), ClaimsEntity::getApplicantdepartment, query.getApplicantdepartment());
                    wrapper.eq(StringUtils.isNotEmpty(query.getApplicantposition()), ClaimsEntity::getApplicantposition, query.getApplicantposition());
                    wrapper.between(ArrayUtils.isNotEmpty(query.getDateofapplication()), ClaimsEntity::getDateofapplication, ArrayUtils.isNotEmpty(query.getDateofapplication()) ? query.getDateofapplication()[0] : null, ArrayUtils.isNotEmpty(query.getDateofapplication()) ? query.getDateofapplication()[1] : null);
                    wrapper.eq(StringUtils.isNotEmpty(query.getReimbursementtype()), ClaimsEntity::getReimbursementtype, query.getReimbursementtype());
                    wrapper.eq(StringUtils.isNotEmpty(query.getCostdescription()), ClaimsEntity::getCostdescription, query.getCostdescription());
                    wrapper.eq(null!=query.getAmount(), ClaimsEntity::getAmount, query.getAmount());
                    wrapper.in(query.getUserIds() != null && !query.getUserIds().isEmpty(), ClaimsEntity::getUserid, query.getUserIds());
                    wrapper.eq(null!=query.getUserid(), ClaimsEntity::getUserid, query.getUserid());
                    wrapper.eq(StringUtils.isNotEmpty(query.getUsername()), ClaimsEntity::getUsername, query.getUsername());
                    wrapper.eq(null!=query.getAdduserid(), ClaimsEntity::getAdduserid, query.getAdduserid());
                    wrapper.eq(StringUtils.isNotEmpty(query.getAddusername()), ClaimsEntity::getAddusername, query.getAddusername());
                    wrapper.eq(null!=query.getShenheid(), ClaimsEntity::getShenheid, query.getShenheid());
                    wrapper.eq(StringUtils.isNotEmpty(query.getShenhe()), ClaimsEntity::getShenhe, query.getShenhe());
                    wrapper.eq(StringUtils.isNotEmpty(query.getShenhehuifu()), ClaimsEntity::getShenhehuifu, query.getShenhehuifu());
                    wrapper.between(ArrayUtils.isNotEmpty(query.getAddtime()), ClaimsEntity::getAddtime, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[0] : null, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[1] : null);
            return wrapper;
    }

    @Override
    public void save(ClaimsVO vo) {
        ClaimsEntity entity = prepareApplication(vo, workflow.currentApplicant());
        baseMapper.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ClaimsVO vo) {
        ClaimsEntity origin = workflow.lockRecord(baseMapper, vo.getId());
        workflow.ensureEditable(origin.getUserid(), origin.getShenhe());
        ClaimsEntity entity = ClaimsConvert.INSTANCE.convert(vo);
        entity.setUserid(origin.getUserid());
        entity.setUsername(origin.getUsername());
        entity.setAddtime(origin.getAddtime());
        entity.setShenhe("待审核");
        entity.setAdduserid(null);
        entity.setAddusername(null);
        entity.setShenhehuifu(null);
        entity.setShenheid(origin.getShenheid());
        entity.setName(origin.getName());
        entity.setApplicantdepartment(origin.getApplicantdepartment());
        entity.setApplicantposition(origin.getApplicantposition());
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
            ClaimsEntity origin = workflow.lockRecord(baseMapper, id);
            workflow.ensureEditable(origin.getUserid(), origin.getShenhe());
        }
        removeByIds(idList);
    }


    @Override
    @SneakyThrows
    public void export(ClaimsQuery query) {
        List<ClaimsVO> list = ClaimsConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
        // 写到浏览器打开
        ExcelUtils.excelExport(ClaimsVO.class, "报销申请" + DateUtils.format(new Date()), null, list);
    }

    @Override
    @SneakyThrows
    @Transactional(rollbackFor = Exception.class)
    public void importclaims(File file) {
        permissions.ensureHr();
        List<ClaimsVO> rows = com.alibaba.excel.EasyExcel.read(file).head(ClaimsVO.class).sheet().doReadSync();
        if (rows.size() > 10000) throw new myproject.common.exception.ServerException("单次导入最多10000条");
        for (ClaimsVO row : rows) {
            ClaimsEntity entity = prepareApplication(row, workflow.importedApplicant(row.getUserid()));
            baseMapper.insert(entity);
        }
    }

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<ClaimsEntity> wrapper) {
        return baseMapper.selectValue(params, permissions.applyUserScope(wrapper, ClaimsEntity::getUserid));
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<ClaimsEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, permissions.applyUserScope(wrapper, ClaimsEntity::getUserid));
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<ClaimsEntity> wrapper) {
        return baseMapper.selectGroup(params, permissions.applyUserScope(wrapper, ClaimsEntity::getUserid));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void review(ClaimsVO vo) {
        ClaimsEntity origin = workflow.lockRecord(baseMapper, vo.getId());
        String status = workflow.reviewStatus(origin.getUserid(), origin.getShenhe(), vo.getShenhe());
        myproject.entity.UsersEntity reviewer = workflow.currentApplicant();
        ClaimsEntity entity = new ClaimsEntity();
        entity.setId(origin.getId());
        entity.setShenhe(status);
        entity.setAdduserid(reviewer.getId());
        entity.setAddusername(reviewer.getName());
        entity.setShenhehuifu(StringUtils.trimToNull(vo.getShenhehuifu()));
        updateById(entity);
    }

    private ClaimsEntity prepareApplication(ClaimsVO vo, myproject.entity.UsersEntity applicant) {
        ClaimsEntity entity = ClaimsConvert.INSTANCE.convert(vo);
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
        entity.setApplicantdepartment(applicant.getDepartmentname());
        entity.setApplicantposition(applicant.getPosition());
        validateApplication(entity, null);
        return entity;
    }

    private void validateApplication(ClaimsEntity entity, ClaimsEntity origin) {
        if (entity.getAmount() == null && origin != null) entity.setAmount(origin.getAmount());
        workflow.validateAmount(entity.getAmount());
    }
}
