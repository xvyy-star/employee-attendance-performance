package myproject.dao;

import myproject.common.utils.BaseDao;
import myproject.entity.AttendanceRuleEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AttendanceRuleDao extends BaseDao<AttendanceRuleEntity> {
}
