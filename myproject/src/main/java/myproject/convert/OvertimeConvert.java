package myproject.convert;

import myproject.entity.OvertimeEntity;
import myproject.vo.OvertimeVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper
public interface OvertimeConvert {
    OvertimeConvert INSTANCE = Mappers.getMapper(OvertimeConvert.class);
    OvertimeEntity convert(OvertimeVO vo);
    OvertimeVO convert(OvertimeEntity entity);
    List<OvertimeVO> convertList(List<OvertimeEntity> list);
    List<OvertimeEntity> convertEntityList(List<OvertimeVO> list);
}
