package myproject.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import myproject.common.page.PageResult;
import myproject.common.impl.BaseServiceImpl;
import myproject.convert.PersonnelrecruitmentConvert;
import myproject.entity.PersonnelrecruitmentEntity;
import myproject.query.PersonnelrecruitmentQuery;
import myproject.vo.PersonnelrecruitmentVO;
import myproject.dao.PersonnelrecruitmentDao;
import myproject.service.PersonnelrecruitmentService;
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
* 人员招聘
*
*/
@Service
@AllArgsConstructor
public class PersonnelrecruitmentServiceImpl extends BaseServiceImpl<PersonnelrecruitmentDao, PersonnelrecruitmentEntity> implements PersonnelrecruitmentService {
    @Override
    public PageResult<PersonnelrecruitmentVO> page(PersonnelrecruitmentQuery query) {
        IPage<PersonnelrecruitmentEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(PersonnelrecruitmentConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<PersonnelrecruitmentVO> queryList(PersonnelrecruitmentQuery query) {
        return PersonnelrecruitmentConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    private LambdaQueryWrapper<PersonnelrecruitmentEntity> getWrapper(PersonnelrecruitmentQuery query){
        LambdaQueryWrapper<PersonnelrecruitmentEntity> wrapper = Wrappers.lambdaQuery();
                    wrapper.eq(null!=query.getId(), PersonnelrecruitmentEntity::getId, query.getId());
                    wrapper.eq(StringUtils.isNotEmpty(query.getInterviewname()), PersonnelrecruitmentEntity::getInterviewname, query.getInterviewname());
                    wrapper.eq(StringUtils.isNotEmpty(query.getInterviewmobilephonenumber()), PersonnelrecruitmentEntity::getInterviewmobilephonenumber, query.getInterviewmobilephonenumber());
                    wrapper.eq(StringUtils.isNotEmpty(query.getApplicationdepartment()), PersonnelrecruitmentEntity::getApplicationdepartment, query.getApplicationdepartment());
                    wrapper.eq(null!=query.getAppliedsalary(), PersonnelrecruitmentEntity::getAppliedsalary, query.getAppliedsalary());
                    wrapper.in(query.getUserIds() != null && !query.getUserIds().isEmpty(), PersonnelrecruitmentEntity::getUserid, query.getUserIds());
                    wrapper.eq(null!=query.getUserid(), PersonnelrecruitmentEntity::getUserid, query.getUserid());
                    wrapper.eq(StringUtils.isNotEmpty(query.getUsername()), PersonnelrecruitmentEntity::getUsername, query.getUsername());
                    wrapper.eq(StringUtils.isNotEmpty(query.getShenhe()), PersonnelrecruitmentEntity::getShenhe, query.getShenhe());
                    wrapper.eq(StringUtils.isNotEmpty(query.getResume()), PersonnelrecruitmentEntity::getResume, query.getResume());
                    wrapper.eq(null!=query.getAdduserid(), PersonnelrecruitmentEntity::getAdduserid, query.getAdduserid());
                    wrapper.eq(StringUtils.isNotEmpty(query.getAddusername()), PersonnelrecruitmentEntity::getAddusername, query.getAddusername());
                    wrapper.eq(StringUtils.isNotEmpty(query.getShenhehuifu()), PersonnelrecruitmentEntity::getShenhehuifu, query.getShenhehuifu());
                    wrapper.between(ArrayUtils.isNotEmpty(query.getAddtime()), PersonnelrecruitmentEntity::getAddtime, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[0] : null, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[1] : null);
            return wrapper;
    }

    @Override
    public void save(PersonnelrecruitmentVO vo) {
        PersonnelrecruitmentEntity entity = PersonnelrecruitmentConvert.INSTANCE.convert(vo);
        baseMapper.insert(entity);
    }

    @Override
    public void update(PersonnelrecruitmentVO vo) {
        PersonnelrecruitmentEntity entity = PersonnelrecruitmentConvert.INSTANCE.convert(vo);
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        removeByIds(idList);
    }


    @Override
    @SneakyThrows
    public void export(PersonnelrecruitmentQuery query) {
        List<PersonnelrecruitmentVO> list = PersonnelrecruitmentConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
        // 写到浏览器打开
        ExcelUtils.excelExport(PersonnelrecruitmentVO.class, "人员招聘" + DateUtils.format(new Date()), null, list);
    }

    @Override
    @SneakyThrows
    public void importpersonnelrecruitment(File file) {
        ExcelUtils.readAnalysis(file, PersonnelrecruitmentVO.class, new ExcelFinishCallBack<PersonnelrecruitmentVO>() {
            @Override
            public void doAfterAllAnalysed(List<PersonnelrecruitmentVO> result) {
                savePersonnelrecruitments(result);
            }

            @Override
            public void doSaveBatch(List<PersonnelrecruitmentVO> result) {
                savePersonnelrecruitments(result);
            }

            private void savePersonnelrecruitments(List<PersonnelrecruitmentVO> result) {
                List<PersonnelrecruitmentEntity> PersonnelrecruitmentEntities = PersonnelrecruitmentConvert.INSTANCE.convertEntityList(result);
                saveBatch(PersonnelrecruitmentEntities);
            }
        });
    }

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<PersonnelrecruitmentEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<PersonnelrecruitmentEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<PersonnelrecruitmentEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }
}
