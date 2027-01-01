package myproject.service;

import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.vo.TaskviewVO;
import myproject.query.TaskviewQuery;
import myproject.entity.TaskviewEntity;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.List;
import java.util.Map;
import java.io.File;
/**
* 任务查看
*
*/
public interface TaskviewService extends BaseService<TaskviewEntity> {

    PageResult<TaskviewVO> page(TaskviewQuery query);

    List<TaskviewVO> queryList(TaskviewQuery query);

    void save(TaskviewVO vo);

    void update(TaskviewVO vo);

    void delete(List<Long> idList);

    void export(TaskviewQuery query);

    void importtaskview(File importFile);
                
    List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<TaskviewEntity> wrapper);

    List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<TaskviewEntity> wrapper);

    List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<TaskviewEntity> wrapper);
}