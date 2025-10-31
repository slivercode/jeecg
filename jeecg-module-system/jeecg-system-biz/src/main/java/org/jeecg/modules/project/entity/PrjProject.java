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
 * 项目基本信息
 */
@Data
@TableName("prj_project")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "prj_project对象", name = "项目基本信息")
public class PrjProject implements Serializable {
    private static final long serialVersionUID = 1L;

    /**项目主键ID*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "项目主键ID")
    private String projectId;

    /**组织ID*/
    @Excel(name = "组织ID", width = 15)
    @Schema(description = "组织ID")
    private String orgId;

    /**项目编号*/
    @Excel(name = "项目编号", width = 15)
    @Schema(description = "项目编号")
    private String projectNo;

    /**项目名称*/
    @Excel(name = "项目名称", width = 20)
    @Schema(description = "项目名称")
    private String projectName;

    /**项目状态(10:待立项,20:进行中,30:已暂停,40:已结项,50:已取消)*/
    @Excel(name = "项目状态", width = 15, dicCode = "project_status")
    @Dict(dicCode = "project_status")
    @Schema(description = "项目状态(10:待立项,20:进行中,30:已暂停,40:已结项,50:已取消)")
    private String projectStatus;

    /**项目经理ID(关联hrm_employee)*/
    @Excel(name = "项目经理", width = 15, dictTable = "hrm_employee", dicText = "staff_name", dicCode = "employee_id")
    @Dict(dictTable = "hrm_employee", dicText = "staff_name", dicCode = "employee_id")
    @Schema(description = "项目经理ID")
    private String projectManager;

    /**项目类型(DEV:研发项目,PROD:生产项目,SALE:销售项目,OTHER:其他)*/
    @Excel(name = "项目类型", width = 15, dicCode = "project_type")
    @Dict(dicCode = "project_type")
    @Schema(description = "项目类型(DEV:研发项目,PROD:生产项目,SALE:销售项目,OTHER:其他)")
    private String projectType;

    /**客户名称*/
    @Excel(name = "客户名称", width = 20)
    @Schema(description = "客户名称")
    private String customerName;

    /**项目描述*/
    @Excel(name = "项目描述", width = 30)
    @Schema(description = "项目描述")
    private String projectDesc;

    /**项目开始日期*/
    @Excel(name = "项目开始日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "项目开始日期")
    private Date startDate;

    /**项目结束日期*/
    @Excel(name = "项目结束日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "项目结束日期")
    private Date endDate;

    /**预算金额*/
    @Excel(name = "预算金额", width = 15)
    @Schema(description = "预算金额")
    private BigDecimal budgetAmount;

    /**实际成本*/
    @Excel(name = "实际成本", width = 15)
    @Schema(description = "实际成本")
    private BigDecimal actualCost;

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





