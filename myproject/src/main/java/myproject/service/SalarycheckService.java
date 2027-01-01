package myproject.service;

import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.vo.SalarycheckVO;
import myproject.query.SalarycheckQuery;
import myproject.entity.SalarycheckEntity;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.List;
import java.util.Map;
import java.io.File;
/**
* 薪资查看
*
*/
public interface SalarycheckService extends BaseService<SalarycheckEntity> {

    PageResult<SalarycheckVO> page(SalarycheckQuery query);

    List<SalarycheckVO> queryList(SalarycheckQuery query);

    void save(SalarycheckVO vo);

    void update(SalarycheckVO vo);

    void delete(List<Long> idList);

    void export(SalarycheckQuery query);

    void importsalarycheck(File importFile);
                
    List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<SalarycheckEntity> wrapper);

    List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<SalarycheckEntity> wrapper);

    List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<SalarycheckEntity> wrapper);
}