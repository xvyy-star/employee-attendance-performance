package myproject.service;

import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.vo.SysLogVO;
import myproject.query.SysLogQuery;
import myproject.entity.SysLogEntity;
import java.util.List;

public interface SysLogService extends BaseService<SysLogEntity> {
    PageResult<SysLogVO> page(SysLogQuery query);
    List<SysLogVO> queryList(SysLogQuery query);
    void export(SysLogQuery query);
    void save(SysLogVO vo);
    void delete(List<Long> idList);
}
