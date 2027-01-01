package myproject.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.impl.BaseServiceImpl;
import myproject.common.utils.DateUtils;
import myproject.common.utils.ExcelUtils;
import myproject.convert.SysLogConvert;
import myproject.entity.SysLogEntity;
import myproject.query.SysLogQuery;
import myproject.vo.SysLogVO;
import myproject.dao.SysLogDao;
import myproject.service.SysLogService;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor
public class SysLogServiceImpl extends BaseServiceImpl<SysLogDao, SysLogEntity> implements SysLogService {
    @Override
    public PageResult<SysLogVO> page(SysLogQuery query) {
        IPage<SysLogEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(SysLogConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<SysLogVO> queryList(SysLogQuery query) {
        return SysLogConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    @Override
    public void export(SysLogQuery query) {
        List<SysLogVO> list = SysLogConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
        ExcelUtils.excelExport(SysLogVO.class, "操作日志" + DateUtils.format(new Date()), null, list);
    }

    private LambdaQueryWrapper<SysLogEntity> getWrapper(SysLogQuery query) {
        LambdaQueryWrapper<SysLogEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(null != query.getId(), SysLogEntity::getId, query.getId());
        wrapper.in(query.getIds() != null && !query.getIds().isEmpty(), SysLogEntity::getId, query.getIds());
        wrapper.like(StringUtils.isNotEmpty(query.getOperationuser()), SysLogEntity::getOperationuser, query.getOperationuser());
        wrapper.like(StringUtils.isNotEmpty(query.getOperationmodule()), SysLogEntity::getOperationmodule, query.getOperationmodule());
        wrapper.eq(StringUtils.isNotEmpty(query.getLogtype()), SysLogEntity::getLogtype, query.getLogtype());
        wrapper.between(ArrayUtils.isNotEmpty(query.getOperationtime()), SysLogEntity::getOperationtime, ArrayUtils.isNotEmpty(query.getOperationtime()) ? query.getOperationtime()[0] : null, ArrayUtils.isNotEmpty(query.getOperationtime()) ? query.getOperationtime()[1] : null);
        wrapper.orderByDesc(SysLogEntity::getOperationtime);
        return wrapper;
    }

    @Override
    public void save(SysLogVO vo) {
        SysLogEntity entity = SysLogConvert.INSTANCE.convert(vo);
        baseMapper.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        removeByIds(idList);
    }
}
