package myproject.convert;

import myproject.entity.SalarycheckEntity;
import myproject.vo.SalarycheckVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
* 薪资查看
*
*/
@Mapper
public interface SalarycheckConvert {
    SalarycheckConvert INSTANCE = Mappers.getMapper(SalarycheckConvert.class);

    SalarycheckEntity convert(SalarycheckVO vo);

    SalarycheckVO convert(SalarycheckEntity entity);

    List<SalarycheckVO> convertList(List<SalarycheckEntity> list);

    List<SalarycheckEntity> convertEntityList(List<SalarycheckVO> list);
}