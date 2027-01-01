package myproject.convert;

import myproject.entity.ClaimforsubsidyEntity;
import myproject.vo.ClaimforsubsidyVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
* 补助申领
*
*/
@Mapper
public interface ClaimforsubsidyConvert {
    ClaimforsubsidyConvert INSTANCE = Mappers.getMapper(ClaimforsubsidyConvert.class);

    ClaimforsubsidyEntity convert(ClaimforsubsidyVO vo);

    ClaimforsubsidyVO convert(ClaimforsubsidyEntity entity);

    List<ClaimforsubsidyVO> convertList(List<ClaimforsubsidyEntity> list);

    List<ClaimforsubsidyEntity> convertEntityList(List<ClaimforsubsidyVO> list);
}