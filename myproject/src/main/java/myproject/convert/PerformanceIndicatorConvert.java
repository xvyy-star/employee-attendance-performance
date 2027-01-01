package myproject.convert;

import myproject.entity.PerformanceIndicatorEntity;
import myproject.vo.PerformanceIndicatorVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper
public interface PerformanceIndicatorConvert {
    PerformanceIndicatorConvert INSTANCE = Mappers.getMapper(PerformanceIndicatorConvert.class);
    PerformanceIndicatorEntity convert(PerformanceIndicatorVO vo);
    PerformanceIndicatorVO convert(PerformanceIndicatorEntity entity);
    List<PerformanceIndicatorVO> convertList(List<PerformanceIndicatorEntity> list);
    List<PerformanceIndicatorEntity> convertEntityList(List<PerformanceIndicatorVO> list);
}
