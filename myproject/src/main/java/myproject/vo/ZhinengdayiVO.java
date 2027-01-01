package myproject.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import myproject.common.utils.DateUtils;
    import java.util.Date;

/**
* 智能答疑
*
*/
@Data
@Schema(description = "智能答疑")
public class ZhinengdayiVO implements Serializable {
private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @ExcelIgnore
    private Long id;

    @Schema(description = "用户id")
    @ExcelProperty("用户id")
    private Long userid;

    @Schema(description = "用户名称")
    @ExcelProperty("用户名称")
    private String username;

    @Schema(description = "问题")
    @ExcelProperty("问题")
    private String question;

    @Schema(description = "回答")
    @ExcelProperty("回答")
    private String answer;

    @Schema(description = "头像")
    @ExcelProperty("头像")
    private String avatarurl;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
    @ExcelProperty("创建时间")
    private Date addtime;


}