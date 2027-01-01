package myproject.service;

import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.vo.AttendanceExceptionVO;
import myproject.query.AttendanceExceptionQuery;
import myproject.entity.AttendanceExceptionEntity;
import java.util.List;

public interface AttendanceExceptionService extends BaseService<AttendanceExceptionEntity> {
    PageResult<AttendanceExceptionVO> page(AttendanceExceptionQuery query);
    List<AttendanceExceptionVO> queryList(AttendanceExceptionQuery query);
    AttendanceExceptionVO getInfo(Long id);
    void save(AttendanceExceptionVO vo);
    void update(AttendanceExceptionVO vo);
    void appeal(AttendanceExceptionVO vo);
    void review(AttendanceExceptionVO vo);
    void delete(List<Long> idList);
    void analyzeAttendance(String dateStr);
}
