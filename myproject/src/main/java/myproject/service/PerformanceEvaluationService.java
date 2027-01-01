package myproject.service;

import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.vo.PerformanceEvaluationVO;
import myproject.query.PerformanceEvaluationQuery;
import myproject.entity.PerformanceEvaluationEntity;
import java.util.List;

public interface PerformanceEvaluationService extends BaseService<PerformanceEvaluationEntity> {
    PageResult<PerformanceEvaluationVO> page(PerformanceEvaluationQuery query);
    List<PerformanceEvaluationVO> queryList(PerformanceEvaluationQuery query);
    void save(PerformanceEvaluationVO vo);
    void update(PerformanceEvaluationVO vo);
    void appeal(PerformanceEvaluationVO vo);
    void delete(List<Long> idList);
}
