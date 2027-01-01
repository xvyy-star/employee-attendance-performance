package myproject.dao;

import myproject.common.utils.BaseDao;
import myproject.entity.PerformanceIndicatorEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PerformanceIndicatorDao extends BaseDao<PerformanceIndicatorEntity> {
}
