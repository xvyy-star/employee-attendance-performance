package myproject.convert;

import myproject.entity.PersonnelrecruitmentEntity;
import myproject.vo.PersonnelrecruitmentVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
* 人员招聘
*
*/
@Mapper
public interface PersonnelrecruitmentConvert {
    PersonnelrecruitmentConvert INSTANCE = Mappers.getMapper(PersonnelrecruitmentConvert.class);

    PersonnelrecruitmentEntity convert(PersonnelrecruitmentVO vo);

    PersonnelrecruitmentVO convert(PersonnelrecruitmentEntity entity);

    List<PersonnelrecruitmentVO> convertList(List<PersonnelrecruitmentEntity> list);

    List<PersonnelrecruitmentEntity> convertEntityList(List<PersonnelrecruitmentVO> list);
}