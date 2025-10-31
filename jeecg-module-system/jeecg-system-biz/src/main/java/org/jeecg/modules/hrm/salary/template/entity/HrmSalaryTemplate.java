package org.jeecg.modules.hrm.salary.template.entity;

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
 * 工资模版表
 */
@Data
@TableName("hrm_salary_template")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "hrm_salary_template对象", name = "工资模版表")
public class HrmSalaryTemplate implements Serializable {
    private static final long serialVersionUID = 1L;

    /**模版字段主键ID*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "模版字段主键ID")
    private String templateId;

    /**模版名称*/
    @Excel(name = "模版名称", width = 20)
    @Schema(description = "模版名称")
    private String templateName;

    /**字段名称*/
    @Excel(name = "字段名称", width = 20)
    @Schema(description = "字段名称")
    private String fieldName;

    /**字段编码*/
    @Excel(name = "字段编码", width = 15)
    @Schema(description = "字段编码")
    private String fieldCode;

    /**字段类型(1-基本项,2-加项,3-减项)*/
    @Excel(name = "字段类型", width = 15, dicCode = "field_type")
    @Dict(dicCode = "field_type")
    @Schema(description = "字段类型(1-基本项,2-加项,3-减项)")
    private String fieldType;

    /**显示顺序*/
    @Excel(name = "显示顺序", width = 10)
    @Schema(description = "显示顺序")
    private Integer displayOrder;

    /**是否必填(0-否,1-是)*/
    @Excel(name = "是否必填", width = 15, dicCode = "yn")
    @Dict(dicCode = "yn")
    @Schema(description = "是否必填(0-否,1-是)")
    private String isRequired;

    /**计算公式*/
    @Excel(name = "计算公式", width = 30)
    @Schema(description = "计算公式")
    private String calculationFormula;

    /**状态(0-禁用,1-启用)*/
    @Excel(name = "状态", width = 15, dicCode = "valid_status")
    @Dict(dicCode = "valid_status")
    @Schema(description = "状态(0-禁用,1-启用)")
    private String status;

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

