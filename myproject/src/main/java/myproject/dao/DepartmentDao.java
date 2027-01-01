package myproject.dao;

import myproject.common.utils.BaseDao;
import myproject.entity.DepartmentEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DepartmentDao extends BaseDao<DepartmentEntity> {
}
