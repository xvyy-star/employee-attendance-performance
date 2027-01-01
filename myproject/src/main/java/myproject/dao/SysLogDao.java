package myproject.dao;

import myproject.common.utils.BaseDao;
import myproject.entity.SysLogEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysLogDao extends BaseDao<SysLogEntity> {
}
