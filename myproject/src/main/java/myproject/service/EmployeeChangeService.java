package myproject.service;

import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.vo.EmployeeChangeVO;
import myproject.query.EmployeeChangeQuery;
import myproject.entity.EmployeeChangeEntity;
import java.util.List;

public interface EmployeeChangeService extends BaseService<EmployeeChangeEntity> {
    PageResult<EmployeeChangeVO> page(EmployeeChangeQuery query);
    List<EmployeeChangeVO> queryList(EmployeeChangeQuery query);
    void save(EmployeeChangeVO vo);
    void update(EmployeeChangeVO vo);
    void delete(List<Long> idList);
}
