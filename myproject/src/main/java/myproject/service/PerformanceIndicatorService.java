package myproject.service;

import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.vo.PerformanceIndicatorVO;
import myproject.query.PerformanceIndicatorQuery;
import myproject.entity.PerformanceIndicatorEntity;
import java.util.List;

public interface PerformanceIndicatorService extends BaseService<PerformanceIndicatorEntity> {
    PageResult<PerformanceIndicatorVO> page(PerformanceIndicatorQuery query);
    List<PerformanceIndicatorVO> queryList(PerformanceIndicatorQuery query);
    void save(PerformanceIndicatorVO vo);
    void update(PerformanceIndicatorVO vo);
    void delete(List<Long> idList);
}
