package myproject.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.impl.BaseServiceImpl;
import myproject.convert.PerformanceIndicatorConvert;
import myproject.entity.PerformanceIndicatorEntity;
import myproject.query.PerformanceIndicatorQuery;
import myproject.vo.PerformanceIndicatorVO;
import myproject.dao.PerformanceIndicatorDao;
import myproject.service.PerformanceIndicatorService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@AllArgsConstructor
public class PerformanceIndicatorServiceImpl extends BaseServiceImpl<PerformanceIndicatorDao, PerformanceIndicatorEntity> implements PerformanceIndicatorService {
    @Override
    public PageResult<PerformanceIndicatorVO> page(PerformanceIndicatorQuery query) {
        IPage<PerformanceIndicatorEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(PerformanceIndicatorConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<PerformanceIndicatorVO> queryList(PerformanceIndicatorQuery query) {
        return PerformanceIndicatorConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    private LambdaQueryWrapper<PerformanceIndicatorEntity> getWrapper(PerformanceIndicatorQuery query) {
        LambdaQueryWrapper<PerformanceIndicatorEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(null != query.getId(), PerformanceIndicatorEntity::getId, query.getId());
        wrapper.like(StringUtils.isNotEmpty(query.getName()), PerformanceIndicatorEntity::getName, query.getName());
        wrapper.eq(StringUtils.isNotEmpty(query.getIndicatortype()), PerformanceIndicatorEntity::getIndicatortype, query.getIndicatortype());
        wrapper.eq(StringUtils.isNotEmpty(query.getIndicatorlevel()), PerformanceIndicatorEntity::getIndicatorlevel, query.getIndicatorlevel());
        wrapper.eq(null != query.getDepartmentid(), PerformanceIndicatorEntity::getDepartmentid, query.getDepartmentid());
        wrapper.eq(StringUtils.isNotEmpty(query.getStatus()), PerformanceIndicatorEntity::getStatus, query.getStatus());
        return wrapper;
    }

    @Override
    public void save(PerformanceIndicatorVO vo) {
        PerformanceIndicatorEntity entity = PerformanceIndicatorConvert.INSTANCE.convert(vo);
        baseMapper.insert(entity);
    }

    @Override
    public void update(PerformanceIndicatorVO vo) {
        PerformanceIndicatorEntity entity = PerformanceIndicatorConvert.INSTANCE.convert(vo);
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        removeByIds(idList);
    }
}
