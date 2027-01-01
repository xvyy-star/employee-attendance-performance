package myproject.convert;

import myproject.entity.LeaverequestEntity;
import myproject.vo.LeaverequestVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
* 请假申请
*
*/
@Mapper
public interface LeaverequestConvert {
    LeaverequestConvert INSTANCE = Mappers.getMapper(LeaverequestConvert.class);

    LeaverequestEntity convert(LeaverequestVO vo);

    LeaverequestVO convert(LeaverequestEntity entity);

    List<LeaverequestVO> convertList(List<LeaverequestEntity> list);

    List<LeaverequestEntity> convertEntityList(List<LeaverequestVO> list);
}