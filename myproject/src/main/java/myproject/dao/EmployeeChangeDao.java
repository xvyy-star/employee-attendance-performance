package myproject.dao;

import myproject.common.utils.BaseDao;
import myproject.entity.EmployeeChangeEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EmployeeChangeDao extends BaseDao<EmployeeChangeEntity> {
}
