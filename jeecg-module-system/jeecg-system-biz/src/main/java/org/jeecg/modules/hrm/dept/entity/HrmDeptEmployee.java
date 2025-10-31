package org.jeecg.modules.hrm.dept.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * 人事部门员工表
 */
@Data
@TableName("hrm_dept_employee")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "hrm_dept_employee对象", name = "人事部门员工表")
public class HrmDeptEmployee implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键ID*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private String id;

    /**部门ID*/
    @Excel(name = "部门ID", width = 15)
    @Schema(description = "部门ID")
    private String deptId;

    /**员工主键ID*/
    @Excel(name = "员工主键ID", width = 15)
    @Schema(description = "员工主键ID")
    private String employeeId;

    /**组织ID*/
    @Excel(name = "组织ID", width = 15)
    @Schema(description = "组织ID")
    private String orgId;

    /**是否主管(0:否 1:是)*/
    @Excel(name = "是否主管", width = 15, dicCode = "post_type")
    @Dict(dicCode = "post_type")
    @Schema(description = "是否主管(0:否 1:是)")
    private String postIsManager;

    /**岗位类型(0:否 1:是)*/
    @Excel(name = "岗位类型", width = 15, dicCode = "post_type")
    @Dict(dicCode = "post_type")
    @Schema(description = "岗位类型(0:否 1:是)")
    private String postType;

    /**岗位名称*/
    @Excel(name = "岗位名称", width = 20)
    @Schema(description = "岗位名称")
    private String postName;

    /**有效状态(0:无效 1:有效)*/
    @Excel(name = "有效状态", width = 15, dicCode = "enabled_status")
    @Dict(dicCode = "enabled_status")
    @Schema(description = "有效状态(0:无效 1:有效)")
    private String enabled;

    /**部门员工标识ID*/
    @Excel(name = "部门员工标识ID", width = 15)
    @Schema(description = "部门员工标识ID")
    private Integer empDeptId;

    /**创建人ID*/
    @Schema(description = "创建人ID")
    private String createUserId;

    /**创建时间*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private Date createTime;

    /**修改人ID*/
    @Schema(description = "修改人ID")
    private String modifyUserId;

    /**修改时间*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "修改时间")
    private Date modifyTime;

    /**员工姓名（非持久化字段，关联查询用）*/
    @TableField(exist = false)
    @Schema(description = "员工姓名")
    private String employeeName;

    /**部门名称（非持久化字段，关联查询用）*/
    @TableField(exist = false)
    @Schema(description = "部门名称")
    private String deptName;
}

