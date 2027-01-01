package myproject.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import myproject.common.utils.DateUtils;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Date;

@Data
@Schema(description = "部门管理")
@JsonIgnoreProperties(ignoreUnknown = true)
public class DepartmentVO implements Serializable {
    private static final long serialVersionUID = 1L;
    @Schema(description = "主键") @ExcelIgnore
    private Long id;
    @Schema(description = "部门名称") @ExcelProperty("部门名称")
    private String name;
    @Schema(description = "上级部门ID") @ExcelProperty("上级部门ID")
    private Long parentid;
    @Schema(description = "部门负责人") @ExcelProperty("部门负责人")
    private String leader;
    @Schema(description = "联系电话") @ExcelProperty("联系电话")
    private String phone;
    @Schema(description = "邮箱") @ExcelProperty("邮箱")
    private String email;
    @Schema(description = "状态") @ExcelProperty("状态")
    private String status;
    @Schema(description = "排序") @ExcelProperty("排序")
    private Integer sort;
    @Schema(description = "备注") @ExcelProperty("备注")
    private String remark;
    @Schema(description = "创建时间") @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN) @ExcelProperty("创建时间")
    private Date addtime;
}
