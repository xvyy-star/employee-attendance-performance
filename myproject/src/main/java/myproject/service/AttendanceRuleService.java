package myproject.service;

import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.entity.AttendanceRuleEntity;
import myproject.query.AttendanceRuleQuery;
import myproject.vo.AttendanceRuleVO;

import java.util.List;

public interface AttendanceRuleService extends BaseService<AttendanceRuleEntity> {
    PageResult<AttendanceRuleVO> page(AttendanceRuleQuery query);

    List<AttendanceRuleVO> queryList(AttendanceRuleQuery query);

    AttendanceRuleVO getCurrentRule(Long userId);

    void save(AttendanceRuleVO vo);

    void update(AttendanceRuleVO vo);

    void delete(List<Long> idList);
}
