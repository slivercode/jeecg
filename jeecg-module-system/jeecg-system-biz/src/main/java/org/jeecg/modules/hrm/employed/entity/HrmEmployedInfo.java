package org.jeecg.modules.hrm.employed.entity;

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
import java.util.Date;

/**
 * 人员受雇信息
 */
@Data
@TableName("hrm_employed_info")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "hrm_employed_info对象", name = "人员受雇信息")
public class HrmEmployedInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键ID*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private String id;

    /**员工ID(关联hrm_employee)*/
    @Excel(name = "员工ID", width = 15)
    @Schema(description = "员工ID(关联hrm_employee)")
    private String employeeId;

    /**组织ID*/
    @Excel(name = "组织ID", width = 15)
    @Schema(description = "组织ID")
    private String orgId;

    /**员工工号*/
    @Excel(name = "员工工号", width = 15)
    @Schema(description = "员工工号")
    private String jobNo;

    /**公司邮箱*/
    @Excel(name = "公司邮箱", width = 20)
    @Schema(description = "公司邮箱")
    private String jobMail;

    /**入职日期*/
    @Excel(name = "入职日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "入职日期")
    private Date jobStartDate;

    /**离职日期*/
    @Excel(name = "离职日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "离职日期")
    private Date jobEndDate;

    /**离职原因*/
    @Excel(name = "离职原因", width = 30)
    @Schema(description = "离职原因")
    private String leaveReason;

    /**就职形态(1-全职,2-兼职,3-实习)*/
    @Excel(name = "就职形态", width = 15, dicCode = "staff_emp_type")
    @Dict(dicCode = "staff_emp_type")
    @Schema(description = "就职形态(1-全职,2-兼职,3-实习)")
    private String staffEmpType;

    /**在职状态(1-在职,2-离职)*/
    @Excel(name = "在职状态", width = 15, dicCode = "status_staff")
    @Dict(dicCode = "status_staff")
    @Schema(description = "在职状态(1-在职,2-离职)")
    private String statusStaff;

    /**是否停办社保(0-否,1-是)*/
    @Excel(name = "是否停办社保", width = 15)
    @Schema(description = "是否停办社保(0-否,1-是)")
    private String socialSecurityFlag;

    /**社保停办日期*/
    @Excel(name = "社保停办日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "社保停办日期")
    private Date socialSecurityDate;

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



