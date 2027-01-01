package myproject.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.entity.CheckinonattendanceEntity;
import myproject.query.CheckinonattendanceQuery;
import myproject.vo.CheckinonattendanceVO;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * 考勤打卡
 */
public interface CheckinonattendanceService extends BaseService<CheckinonattendanceEntity> {
    PageResult<CheckinonattendanceVO> page(CheckinonattendanceQuery query);

    List<CheckinonattendanceVO> queryList(CheckinonattendanceQuery query);

    void save(CheckinonattendanceVO vo);

    void update(CheckinonattendanceVO vo);

    void delete(List<Long> idList);

    void export(CheckinonattendanceQuery query);

    void importcheckinonattendance(File importFile);

    List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<CheckinonattendanceEntity> wrapper);

    List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<CheckinonattendanceEntity> wrapper);

    List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<CheckinonattendanceEntity> wrapper);
}
