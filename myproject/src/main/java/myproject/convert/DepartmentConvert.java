package myproject.convert;

import myproject.entity.DepartmentEntity;
import myproject.vo.DepartmentVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper
public interface DepartmentConvert {
    DepartmentConvert INSTANCE = Mappers.getMapper(DepartmentConvert.class);
    DepartmentEntity convert(DepartmentVO vo);
    DepartmentVO convert(DepartmentEntity entity);
    List<DepartmentVO> convertList(List<DepartmentEntity> list);
    List<DepartmentEntity> convertEntityList(List<DepartmentVO> list);
}
