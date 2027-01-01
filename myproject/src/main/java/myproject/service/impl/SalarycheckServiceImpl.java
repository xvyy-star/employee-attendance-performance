package myproject.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import myproject.common.excel.ExcelFinishCallBack;
import myproject.common.exception.ServerException;
import myproject.common.impl.BaseServiceImpl;
import myproject.common.page.PageResult;
import myproject.common.utils.DateUtils;
import myproject.common.utils.ExcelUtils;
import myproject.convert.SalarycheckConvert;
import myproject.dao.SalarycheckDao;
import myproject.entity.SalarycheckEntity;
import myproject.query.SalarycheckQuery;
import myproject.service.SalarycheckService;
import myproject.vo.SalarycheckVO;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 薪资查看
 */
@Service
@AllArgsConstructor
public class SalarycheckServiceImpl extends BaseServiceImpl<SalarycheckDao, SalarycheckEntity> implements SalarycheckService {
    @Override
    public PageResult<SalarycheckVO> page(SalarycheckQuery query) {
        IPage<SalarycheckEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(SalarycheckConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<SalarycheckVO> queryList(SalarycheckQuery query) {
        return SalarycheckConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    private LambdaQueryWrapper<SalarycheckEntity> getWrapper(SalarycheckQuery query) {
        LambdaQueryWrapper<SalarycheckEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(null != query.getId(), SalarycheckEntity::getId, query.getId());
        wrapper.eq(StringUtils.isNotEmpty(query.getBasicsalary()), SalarycheckEntity::getBasicsalary, query.getBasicsalary());
        wrapper.eq(StringUtils.isNotEmpty(query.getBonus()), SalarycheckEntity::getBonus, query.getBonus());
        wrapper.eq(ObjectUtil.isNotEmpty(query.getDeduction()), SalarycheckEntity::getDeduction, query.getDeduction());
        wrapper.eq(ObjectUtil.isNotEmpty(query.getActualsalary()), SalarycheckEntity::getActualsalary, query.getActualsalary());
        wrapper.eq(StringUtils.isNotEmpty(query.getSalarypaymentdate()), SalarycheckEntity::getSalarypaymentdate, query.getSalarypaymentdate());
        wrapper.eq(StringUtils.isNotEmpty(query.getRemarks()), SalarycheckEntity::getRemarks, query.getRemarks());
        wrapper.in(query.getUserIds() != null && !query.getUserIds().isEmpty(), SalarycheckEntity::getUserid, query.getUserIds());
        wrapper.eq(null != query.getUserid(), SalarycheckEntity::getUserid, query.getUserid());
        wrapper.eq(StringUtils.isNotEmpty(query.getUsername()), SalarycheckEntity::getUsername, query.getUsername());
        wrapper.eq(null != query.getAdduserid(), SalarycheckEntity::getAdduserid, query.getAdduserid());
        wrapper.eq(StringUtils.isNotEmpty(query.getAddusername()), SalarycheckEntity::getAddusername, query.getAddusername());
        wrapper.eq(null != query.getSubsidies(), SalarycheckEntity::getSubsidies, query.getSubsidies());
        wrapper.between(ArrayUtils.isNotEmpty(query.getAddtime()), SalarycheckEntity::getAddtime,
                ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[0] : null,
                ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[1] : null);
        return wrapper;
    }

    @Override
    public void save(SalarycheckVO vo) {
        SalarycheckEntity entity = SalarycheckConvert.INSTANCE.convert(vo);
        validateSalarycheck(entity, null);
        baseMapper.insert(entity);
    }

    @Override
    public void update(SalarycheckVO vo) {
        SalarycheckEntity entity = SalarycheckConvert.INSTANCE.convert(vo);
        SalarycheckEntity origin = entity.getId() == null ? null : getById(entity.getId());
        validateSalarycheck(entity, origin);
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        removeByIds(idList);
    }

    @Override
    @SneakyThrows
    public void export(SalarycheckQuery query) {
        List<SalarycheckVO> list = SalarycheckConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
        ExcelUtils.excelExport(SalarycheckVO.class, "薪资查看" + DateUtils.format(new Date()), null, list);
    }

    @Override
    @SneakyThrows
    public void importsalarycheck(File file) {
        ExcelUtils.readAnalysis(file, SalarycheckVO.class, new ExcelFinishCallBack<SalarycheckVO>() {
            @Override
            public void doAfterAllAnalysed(List<SalarycheckVO> result) {
                saveSalarychecks(result);
            }

            @Override
            public void doSaveBatch(List<SalarycheckVO> result) {
                saveSalarychecks(result);
            }

            private void saveSalarychecks(List<SalarycheckVO> result) {
                List<SalarycheckEntity> entities = SalarycheckConvert.INSTANCE.convertEntityList(result);
                for (SalarycheckEntity entity : entities) validateSalarycheck(entity, null);
                saveBatch(entities);
            }
        });
    }

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<SalarycheckEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<SalarycheckEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<SalarycheckEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }

    private void validateSalarycheck(SalarycheckEntity entity, SalarycheckEntity origin) {
        if (origin != null) {
            if (entity.getUserid() == null) {
                entity.setUserid(origin.getUserid());
            }
            if (StringUtils.isBlank(entity.getUsername())) {
                entity.setUsername(origin.getUsername());
            }
            if (entity.getAdduserid() == null) {
                entity.setAdduserid(origin.getAdduserid());
            }
            if (StringUtils.isBlank(entity.getAddusername())) {
                entity.setAddusername(origin.getAddusername());
            }
        }
        if (entity.getUserid() == null) {
            throw new ServerException("缺少薪资所属员工信息");
        }
        validateNonNegative("实发薪资", entity.getActualsalary());
        validateNonNegative("补贴", entity.getSubsidies());
    }

    private void validateNonNegative(String label, Number value) {
        if (value != null && value.doubleValue() < 0) {
            throw new ServerException(label + "不能为负数");
        }
    }
}
