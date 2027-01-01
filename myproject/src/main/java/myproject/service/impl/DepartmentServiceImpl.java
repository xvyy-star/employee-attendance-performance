package myproject.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.impl.BaseServiceImpl;
import myproject.convert.DepartmentConvert;
import myproject.entity.DepartmentEntity;
import myproject.query.DepartmentQuery;
import myproject.vo.DepartmentVO;
import myproject.dao.DepartmentDao;
import myproject.service.DepartmentService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@AllArgsConstructor
public class DepartmentServiceImpl extends BaseServiceImpl<DepartmentDao, DepartmentEntity> implements DepartmentService {
    @Override
    public PageResult<DepartmentVO> page(DepartmentQuery query) {
        IPage<DepartmentEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(DepartmentConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<DepartmentVO> queryList(DepartmentQuery query) {
        return DepartmentConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    private LambdaQueryWrapper<DepartmentEntity> getWrapper(DepartmentQuery query) {
        LambdaQueryWrapper<DepartmentEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(null != query.getId(), DepartmentEntity::getId, query.getId());
        wrapper.like(StringUtils.isNotEmpty(query.getName()), DepartmentEntity::getName, query.getName());
        wrapper.eq(null != query.getParentid(), DepartmentEntity::getParentid, query.getParentid());
        wrapper.like(StringUtils.isNotEmpty(query.getLeader()), DepartmentEntity::getLeader, query.getLeader());
        wrapper.eq(StringUtils.isNotEmpty(query.getStatus()), DepartmentEntity::getStatus, query.getStatus());
        wrapper.orderByAsc(DepartmentEntity::getSort);
        return wrapper;
    }

    @Override
    public void save(DepartmentVO vo) {
        DepartmentEntity entity = DepartmentConvert.INSTANCE.convert(vo);
        baseMapper.insert(entity);
    }

    @Override
    public void update(DepartmentVO vo) {
        DepartmentEntity entity = DepartmentConvert.INSTANCE.convert(vo);
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        removeByIds(idList);
    }
}
