package myproject.service;

import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.vo.ClaimforsubsidyVO;
import myproject.query.ClaimforsubsidyQuery;
import myproject.entity.ClaimforsubsidyEntity;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.List;
import java.util.Map;
import java.io.File;
/**
* 补助申领
*
*/
public interface ClaimforsubsidyService extends BaseService<ClaimforsubsidyEntity> {

    PageResult<ClaimforsubsidyVO> page(ClaimforsubsidyQuery query);

    List<ClaimforsubsidyVO> queryList(ClaimforsubsidyQuery query);

    void save(ClaimforsubsidyVO vo);

    void update(ClaimforsubsidyVO vo);
    void review(ClaimforsubsidyVO vo);

    void delete(List<Long> idList);

    void export(ClaimforsubsidyQuery query);

    void importclaimforsubsidy(File importFile);
                
    List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<ClaimforsubsidyEntity> wrapper);

    List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<ClaimforsubsidyEntity> wrapper);

    List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<ClaimforsubsidyEntity> wrapper);
}
