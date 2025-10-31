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
import java.util.List;

/**
 * 人事部门表
 */
@Data
@TableName("hrm_dept")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "hrm_dept对象", name = "人事部门表")
public class HrmDept implements Serializable {
    private static final long serialVersionUID = 1L;

    /**部门主键ID*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "部门主键ID")
    private String deptId;

    /**父部门ID*/
    @Excel(name = "父部门ID", width = 15)
    @Schema(description = "父部门ID")
    private String parentId;

    /**部门名称*/
    @Excel(name = "部门名称", width = 20)
    @Schema(description = "部门名称")
    private String deptName;

    /**部门编码*/
    @Excel(name = "部门编码", width = 15)
    @Schema(description = "部门编码")
    private String deptCode;

    /**排序*/
    @Excel(name = "排序", width = 10)
    @Schema(description = "排序")
    private Integer deptOrder;

    /**描述*/
    @Excel(name = "描述", width = 30)
    @Schema(description = "描述")
    private String description;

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

    /**有效(0:无效 1:有效)*/
    @Excel(name = "有效状态", width = 15, dicCode = "enabled_status")
    @Dict(dicCode = "enabled_status")
    @Schema(description = "有效(0:无效 1:有效)")
    private String enabled;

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

    /**子部门列表（非持久化字段）*/
    @TableField(exist = false)
    @Schema(description = "子部门列表")
    private List<HrmDept> children;

    /**是否有子节点（非持久化字段）*/
    @TableField(exist = false)
    @Schema(description = "是否有子节点")
    private Boolean hasChildren;
}

