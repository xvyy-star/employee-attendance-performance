package myproject.convert;

import myproject.entity.TaskviewEntity;
import myproject.vo.TaskviewVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
* 任务查看
*
*/
@Mapper
public interface TaskviewConvert {
    TaskviewConvert INSTANCE = Mappers.getMapper(TaskviewConvert.class);

    TaskviewEntity convert(TaskviewVO vo);

    TaskviewVO convert(TaskviewEntity entity);

    List<TaskviewVO> convertList(List<TaskviewEntity> list);

    List<TaskviewEntity> convertEntityList(List<TaskviewVO> list);
}