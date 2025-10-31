package org.jeecg.modules.hrm.salary.base.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 工资基数表
 */
@Data
@TableName("hrm_salary_base")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "hrm_salary_base对象", name = "工资基数表")
public class HrmSalaryBase implements Serializable {
    private static final long serialVersionUID = 1L;

    /**基数主键ID*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "基数主键ID")
    private String baseId;

    /**员工ID(关联hrm_employee)*/
    @Excel(name = "员工ID", width = 20)
    @Schema(description = "员工ID(关联hrm_employee)")
    private String employeeId;

    /**模版字段ID(关联hrm_salary_template)*/
    @Excel(name = "模版字段ID", width = 20)
    @Schema(description = "模版字段ID(关联hrm_salary_template)")
    private String templateId;

    /**基数金额*/
    @Excel(name = "基数金额", width = 15)
    @Schema(description = "基数金额")
    private BigDecimal baseAmount;

    /**生效日期*/
    @Excel(name = "生效日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "生效日期")
    private Date effectiveDate;

    /**创建人*/
    @Schema(description = "创建人")
    private String createBy;

    /**创建时间*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private Date createTime;

    /**更新人*/
    @Schema(description = "更新人")
    private String updateBy;

    /**更新时间*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private Date updateTime;

    /**删除标志(0-正常,1-已删除)*/
    @Schema(description = "删除标志(0-正常,1-已删除)")
    private Integer delFlag;
}

