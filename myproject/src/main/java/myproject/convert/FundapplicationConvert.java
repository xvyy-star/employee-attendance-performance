package myproject.convert;

import myproject.entity.FundapplicationEntity;
import myproject.vo.FundapplicationVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
* 出差申请
*
*/
@Mapper
public interface FundapplicationConvert {
    FundapplicationConvert INSTANCE = Mappers.getMapper(FundapplicationConvert.class);

    FundapplicationEntity convert(FundapplicationVO vo);

    FundapplicationVO convert(FundapplicationEntity entity);

    List<FundapplicationVO> convertList(List<FundapplicationEntity> list);

    List<FundapplicationEntity> convertEntityList(List<FundapplicationVO> list);
}