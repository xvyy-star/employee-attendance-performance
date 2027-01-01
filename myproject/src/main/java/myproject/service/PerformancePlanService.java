package myproject.service;

import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.vo.PerformancePlanVO;
import myproject.query.PerformancePlanQuery;
import myproject.entity.PerformancePlanEntity;
import java.util.List;

public interface PerformancePlanService extends BaseService<PerformancePlanEntity> {
    PageResult<PerformancePlanVO> page(PerformancePlanQuery query);
    List<PerformancePlanVO> queryList(PerformancePlanQuery query);
    PerformancePlanEntity getAndSyncById(Long id);
    void save(PerformancePlanVO vo);
    void update(PerformancePlanVO vo);
    void confirm(Long id);
    void delete(List<Long> idList);
}
