package myproject.convert;

import myproject.entity.PerformanceEvaluationEntity;
import myproject.vo.PerformanceEvaluationVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper
public interface PerformanceEvaluationConvert {
    PerformanceEvaluationConvert INSTANCE = Mappers.getMapper(PerformanceEvaluationConvert.class);
    PerformanceEvaluationEntity convert(PerformanceEvaluationVO vo);
    PerformanceEvaluationVO convert(PerformanceEvaluationEntity entity);
    List<PerformanceEvaluationVO> convertList(List<PerformanceEvaluationEntity> list);
    List<PerformanceEvaluationEntity> convertEntityList(List<PerformanceEvaluationVO> list);
}
