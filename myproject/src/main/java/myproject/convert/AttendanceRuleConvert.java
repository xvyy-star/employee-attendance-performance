package myproject.convert;

import myproject.entity.AttendanceRuleEntity;
import myproject.vo.AttendanceRuleVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper
public interface AttendanceRuleConvert {
    AttendanceRuleConvert INSTANCE = Mappers.getMapper(AttendanceRuleConvert.class);
    AttendanceRuleEntity convert(AttendanceRuleVO vo);
    AttendanceRuleVO convert(AttendanceRuleEntity entity);
    List<AttendanceRuleVO> convertList(List<AttendanceRuleEntity> list);
    List<AttendanceRuleEntity> convertEntityList(List<AttendanceRuleVO> list);
}
