package myproject.convert;

import myproject.entity.PerformancePlanEntity;
import myproject.vo.PerformancePlanVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper
public interface PerformancePlanConvert {
    PerformancePlanConvert INSTANCE = Mappers.getMapper(PerformancePlanConvert.class);
    PerformancePlanEntity convert(PerformancePlanVO vo);
    PerformancePlanVO convert(PerformancePlanEntity entity);
    List<PerformancePlanVO> convertList(List<PerformancePlanEntity> list);
    List<PerformancePlanEntity> convertEntityList(List<PerformancePlanVO> list);
}
