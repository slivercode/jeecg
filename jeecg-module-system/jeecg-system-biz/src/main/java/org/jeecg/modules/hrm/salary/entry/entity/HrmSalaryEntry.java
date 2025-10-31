package org.jeecg.modules.hrm.salary.entry.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 工资录入表
 */
@Data
@TableName("hrm_salary_entry")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "hrm_salary_entry对象", name = "工资录入表")
public class HrmSalaryEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    /**录入主键ID*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "录入主键ID")
    private String entryId;

    /**员工ID(关联hrm_employee)*/
    @Excel(name = "员工ID", width = 20)
    @Schema(description = "员工ID(关联hrm_employee)")
    private String employeeId;

    /**工资月份(YYYY-MM)*/
    @Excel(name = "工资月份", width = 15)
    @Schema(description = "工资月份(YYYY-MM)")
    private String salaryMonth;

    /**模版字段ID(关联hrm_salary_template)*/
    @Excel(name = "模版字段ID", width = 20)
    @Schema(description = "模版字段ID(关联hrm_salary_template)")
    private String templateId;

    /**字段值*/
    @Excel(name = "字段值", width = 15)
    @Schema(description = "字段值")
    private BigDecimal fieldValue;

    /**录入状态(0-未录入,1-部分录入,2-已完成)*/
    @Excel(name = "录入状态", width = 15, dicCode = "entry_status")
    @Dict(dicCode = "entry_status")
    @Schema(description = "录入状态(0-未录入,1-部分录入,2-已完成)")
    private String entryStatus;

    /**备注*/
    @Excel(name = "备注", width = 30)
    @Schema(description = "备注")
    private String remark;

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

