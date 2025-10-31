package org.jeecg.modules.hrm.salary.base.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * 工资基数展示VO
 */
@Data
@Schema(description = "工资基数展示VO")
public class SalaryBaseVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**员工ID*/
    @Schema(description = "员工ID")
    private String employeeId;

    /**员工姓名*/
    @Schema(description = "员工姓名")
    private String staffName;

    /**员工工号*/
    @Schema(description = "员工工号")
    private String jobNo;

    /**性别*/
    @Schema(description = "性别")
    private String sex;

    /**性别文本*/
    @Schema(description = "性别文本")
    private String sexText;

    /**手机号码*/
    @Schema(description = "手机号码")
    private String mobile;

    /**入职日期*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "入职日期")
    private Date jobStartDate;

    /**在职状态*/
    @Schema(description = "在职状态")
    private String statusStaff;

    /**在职状态文本*/
    @Schema(description = "在职状态文本")
    private String statusStaffText;

    /**工资基数明细（key为字段编码，value为金额）*/
    @Schema(description = "工资基数明细")
    private Map<String, String> salaryBaseDetails;

    /**生效日期*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "生效日期")
    private Date effectiveDate;
}

