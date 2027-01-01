package myproject.convert;

import myproject.entity.CheckinonattendanceEntity;
import myproject.vo.CheckinonattendanceVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
* 考勤打卡
*
*/
@Mapper
public interface CheckinonattendanceConvert {
    CheckinonattendanceConvert INSTANCE = Mappers.getMapper(CheckinonattendanceConvert.class);

    CheckinonattendanceEntity convert(CheckinonattendanceVO vo);

    CheckinonattendanceVO convert(CheckinonattendanceEntity entity);

    List<CheckinonattendanceVO> convertList(List<CheckinonattendanceEntity> list);

    List<CheckinonattendanceEntity> convertEntityList(List<CheckinonattendanceVO> list);
}