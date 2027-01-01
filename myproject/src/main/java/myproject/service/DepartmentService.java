package myproject.service;

import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.vo.DepartmentVO;
import myproject.query.DepartmentQuery;
import myproject.entity.DepartmentEntity;
import java.util.List;

public interface DepartmentService extends BaseService<DepartmentEntity> {
    PageResult<DepartmentVO> page(DepartmentQuery query);
    List<DepartmentVO> queryList(DepartmentQuery query);
    void save(DepartmentVO vo);
    void update(DepartmentVO vo);
    void delete(List<Long> idList);
}
