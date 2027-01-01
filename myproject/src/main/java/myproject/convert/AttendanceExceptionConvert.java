package myproject.convert;

import myproject.entity.AttendanceExceptionEntity;
import myproject.vo.AttendanceExceptionVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper
public interface AttendanceExceptionConvert {
    AttendanceExceptionConvert INSTANCE = Mappers.getMapper(AttendanceExceptionConvert.class);
    AttendanceExceptionEntity convert(AttendanceExceptionVO vo);
    AttendanceExceptionVO convert(AttendanceExceptionEntity entity);
    List<AttendanceExceptionVO> convertList(List<AttendanceExceptionEntity> list);
    List<AttendanceExceptionEntity> convertEntityList(List<AttendanceExceptionVO> list);
}
