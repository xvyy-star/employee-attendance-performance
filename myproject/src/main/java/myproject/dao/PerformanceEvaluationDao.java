package myproject.dao;

import myproject.common.utils.BaseDao;
import myproject.entity.PerformanceEvaluationEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PerformanceEvaluationDao extends BaseDao<PerformanceEvaluationEntity> {
}
