package myproject.dao;

import myproject.common.utils.BaseDao;
import myproject.entity.PerformancePlanEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PerformancePlanDao extends BaseDao<PerformancePlanEntity> {
}
