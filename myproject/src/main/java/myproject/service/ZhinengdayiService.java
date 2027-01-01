package myproject.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.entity.ZhinengdayiEntity;
import myproject.query.ZhinengdayiQuery;
import myproject.vo.ZhinengdayiVO;

import java.util.List;
import java.util.Map;

/**
 * 智能答疑
 */
public interface ZhinengdayiService extends BaseService<ZhinengdayiEntity> {

	PageResult<ZhinengdayiVO> page(ZhinengdayiQuery query);

	List<ZhinengdayiVO> queryList(ZhinengdayiQuery query);

	String save(ZhinengdayiVO vo);

	void update(ZhinengdayiVO vo);

	void delete(List<Long> idList);

	void export(ZhinengdayiQuery query);

	List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<ZhinengdayiEntity> wrapper);

	List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<ZhinengdayiEntity> wrapper);

	List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<ZhinengdayiEntity> wrapper);
}