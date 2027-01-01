package myproject.service;

import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.vo.LeaverequestVO;
import myproject.query.LeaverequestQuery;
import myproject.entity.LeaverequestEntity;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.List;
import java.util.Map;
import java.io.File;
/**
* 请假申请
*
*/
public interface LeaverequestService extends BaseService<LeaverequestEntity> {

    PageResult<LeaverequestVO> page(LeaverequestQuery query);

    List<LeaverequestVO> queryList(LeaverequestQuery query);

    void save(LeaverequestVO vo);

    void update(LeaverequestVO vo);
    void review(LeaverequestVO vo);

    void delete(List<Long> idList);

    void export(LeaverequestQuery query);

    void importleaverequest(File importFile);
                
    List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<LeaverequestEntity> wrapper);

    List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<LeaverequestEntity> wrapper);

    List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<LeaverequestEntity> wrapper);
}
