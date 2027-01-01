package myproject.dao;

import myproject.common.utils.BaseDao;
import myproject.entity.AttendanceExceptionEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AttendanceExceptionDao extends BaseDao<AttendanceExceptionEntity> {
}
