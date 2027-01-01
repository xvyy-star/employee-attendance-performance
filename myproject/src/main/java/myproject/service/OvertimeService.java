package myproject.service;

import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.vo.OvertimeVO;
import myproject.query.OvertimeQuery;
import myproject.entity.OvertimeEntity;
import java.util.List;

public interface OvertimeService extends BaseService<OvertimeEntity> {
    PageResult<OvertimeVO> page(OvertimeQuery query);
    List<OvertimeVO> queryList(OvertimeQuery query);
    void save(OvertimeVO vo);
    void update(OvertimeVO vo);
    void review(OvertimeVO vo);
    void delete(List<Long> idList);
}
