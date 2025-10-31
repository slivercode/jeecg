package org.jeecg.modules.project.entity;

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
 * 项目人员信息视图
 */
@Data
@TableName("v_project_member_info")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "v_project_member_info对象", name = "项目人员信息视图")
public class VProjectMemberInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键ID*/
    @Schema(description = "主键ID")
    private String memberId;

    /**组织ID*/
    @Excel(name = "组织ID", width = 15)
    @Schema(description = "组织ID")
    private String orgId;

    /**项目ID*/
    @Schema(description = "项目ID")
    private String projectId;

    /**项目编号*/
    @Excel(name = "项目编号", width = 15)
    @Schema(description = "项目编号")
    private String projectNo;

    /**项目名称*/
    @Excel(name = "项目名称", width = 20)
    @Schema(description = "项目名称")
    private String projectName;

    /**项目状态*/
    @Excel(name = "项目状态", width = 15, dicCode = "project_status")
    @Dict(dicCode = "project_status")
    @Schema(description = "项目状态(10:待立项,20:进行中,30:已暂停,40:已结项,50:已取消)")
    private String projectStatus;

    /**项目类型*/
    @Excel(name = "项目类型", width = 15, dicCode = "project_type")
    @Dict(dicCode = "project_type")
    @Schema(description = "项目类型(DEV:研发项目,PROD:生产项目,SALE:销售项目,OTHER:其他)")
    private String projectType;

    /**员工ID*/
    @Schema(description = "员工ID")
    private String employeeId;

    /**员工姓名*/
    @Excel(name = "员工姓名", width = 15)
    @Schema(description = "员工姓名")
    private String staffName;

    /**工号*/
    @Excel(name = "工号", width = 15)
    @Schema(description = "工号")
    private String jobNo;

    /**员工组织ID*/
    @Schema(description = "员工组织ID")
    private String employeeOrgId;

    /**部门名称*/
    @Excel(name = "部门名称", width = 20)
    @Schema(description = "部门名称")
    private String deptName;

    /**项目角色*/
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

    /**成员状态*/
    @Excel(name = "成员状态", width = 15, replace = {"在项目中_1", "已退出_0"})
    @Schema(description = "成员状态(0:已退出,1:在项目中)")
    private String memberStatus;

    /**备注*/
    @Excel(name = "备注", width = 30)
    @Schema(description = "备注")
    private String remark;

    /**创建时间*/
    @Excel(name = "创建时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private Date createTime;

    /**修改时间*/
    @Excel(name = "修改时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "修改时间")
    private Date modifyTime;
}





