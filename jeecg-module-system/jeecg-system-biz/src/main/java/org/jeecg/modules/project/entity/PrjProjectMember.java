package org.jeecg.modules.project.entity;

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
 * 项目人员关系表
 */
@Data
@TableName("prj_project_member")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "prj_project_member对象", name = "项目人员关系")
public class PrjProjectMember implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键ID*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private String memberId;

    /**组织ID*/
    @Excel(name = "组织ID", width = 15)
    @Schema(description = "组织ID")
    private String orgId;

    /**项目ID(关联prj_project)*/
    @Excel(name = "项目", width = 20, dictTable = "prj_project", dicText = "project_name", dicCode = "project_id")
    @Dict(dictTable = "prj_project", dicText = "project_name", dicCode = "project_id")
    @Schema(description = "项目ID")
    private String projectId;

    /**员工ID(关联hrm_employee)*/
    @Excel(name = "员工", width = 15, dictTable = "hrm_employee", dicText = "staff_name", dicCode = "employee_id")
    @Dict(dictTable = "hrm_employee", dicText = "staff_name", dicCode = "employee_id")
    @Schema(description = "员工ID")
    private String employeeId;

    /**项目角色(PM:项目经理,DEV:开发人员,TEST:测试人员,OTHER:其他)*/
    @Excel(name = "项目角色", width = 15, dicCode = "project_role_type")
    @Dict(dicCode = "project_role_type")
    @Schema(description = "项目角色(PM:项目经理,DEV:开发人员,TEST:测试人员,OTHER:其他)")
    private String roleType;

    /**加入日期*/
    @Excel(name = "加入日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "加入日期")
    private Date joinDate;

    /**离开日期*/
    @Excel(name = "离开日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "离开日期")
    private Date leaveDate;

    /**工作占比(%)*/
    @Excel(name = "工作占比(%)", width = 15)
    @Schema(description = "工作占比(%)")
    private BigDecimal workRatio;

    /**成员状态(0:已退出,1:在项目中)*/
    @Excel(name = "成员状态", width = 15, replace = {"在项目中_1", "已退出_0"})
    @Schema(description = "成员状态(0:已退出,1:在项目中)")
    private String memberStatus;

    /**备注*/
    @Excel(name = "备注", width = 30)
    @Schema(description = "备注")
    private String remark;

    /**创建人*/
    @Schema(description = "创建人")
    private String createUserId;

    /**创建时间*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private Date createTime;

    /**修改人*/
    @Schema(description = "修改人")
    private String modifyUserId;

    /**修改时间*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "修改时间")
    private Date modifyTime;

    /**删除标志(0-正常,1-已删除)*/
    @Schema(description = "删除标志(0-正常,1-已删除)")
    private Integer delFlag;
}





