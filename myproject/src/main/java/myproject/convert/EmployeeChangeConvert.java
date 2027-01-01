package myproject.convert;

import myproject.entity.EmployeeChangeEntity;
import myproject.vo.EmployeeChangeVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper
public interface EmployeeChangeConvert {
    EmployeeChangeConvert INSTANCE = Mappers.getMapper(EmployeeChangeConvert.class);
    EmployeeChangeEntity convert(EmployeeChangeVO vo);
    EmployeeChangeVO convert(EmployeeChangeEntity entity);
    List<EmployeeChangeVO> convertList(List<EmployeeChangeEntity> list);
    List<EmployeeChangeEntity> convertEntityList(List<EmployeeChangeVO> list);
}
