package myproject.convert;

import myproject.entity.ZhinengdayiEntity;
import myproject.vo.ZhinengdayiVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
* 智能答疑
*
*/
@Mapper
public interface ZhinengdayiConvert {
    ZhinengdayiConvert INSTANCE = Mappers.getMapper(ZhinengdayiConvert.class);

    ZhinengdayiEntity convert(ZhinengdayiVO vo);

    ZhinengdayiVO convert(ZhinengdayiEntity entity);

    List<ZhinengdayiVO> convertList(List<ZhinengdayiEntity> list);

}