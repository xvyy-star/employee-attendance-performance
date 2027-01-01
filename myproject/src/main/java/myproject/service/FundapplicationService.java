package myproject.service;

import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.vo.FundapplicationVO;
import myproject.query.FundapplicationQuery;
import myproject.entity.FundapplicationEntity;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.List;
import java.util.Map;
import java.io.File;
/**
* 出差申请
*
*/
public interface FundapplicationService extends BaseService<FundapplicationEntity> {

    PageResult<FundapplicationVO> page(FundapplicationQuery query);

    List<FundapplicationVO> queryList(FundapplicationQuery query);

    void save(FundapplicationVO vo);

    void update(FundapplicationVO vo);
    void review(FundapplicationVO vo);

    void delete(List<Long> idList);

    void export(FundapplicationQuery query);

    void importfundapplication(File importFile);
                
    List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<FundapplicationEntity> wrapper);

    List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<FundapplicationEntity> wrapper);

    List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<FundapplicationEntity> wrapper);
}
