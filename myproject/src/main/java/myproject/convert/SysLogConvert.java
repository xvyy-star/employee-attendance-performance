package myproject.convert;

import myproject.entity.SysLogEntity;
import myproject.vo.SysLogVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper
public interface SysLogConvert {
    SysLogConvert INSTANCE = Mappers.getMapper(SysLogConvert.class);
    SysLogEntity convert(SysLogVO vo);
    SysLogVO convert(SysLogEntity entity);
    List<SysLogVO> convertList(List<SysLogEntity> list);
    List<SysLogEntity> convertEntityList(List<SysLogVO> list);
}
