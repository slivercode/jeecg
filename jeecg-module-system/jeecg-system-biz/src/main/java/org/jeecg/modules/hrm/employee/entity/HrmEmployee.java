package org.jeecg.modules.hrm.employee.entity;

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
import org.jeecg.modules.hrm.employed.entity.HrmEmployedInfo;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 人员基本信息
 */
@Data
@TableName("hrm_employee")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "hrm_employee对象", name = "人员基本信息")
public class HrmEmployee implements Serializable {
    private static final long serialVersionUID = 1L;

    /**员工主键ID*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "员工主键ID")
    private String employeeId;

    /**企业ID*/
    @Excel(name = "企业ID", width = 15)
    @Schema(description = "企业ID")
    private String compId;

    /**姓名*/
    @Excel(name = "姓名", width = 15)
    @Schema(description = "姓名")
    private String staffName;

    /**性别(1-男,2-女)*/
    @Excel(name = "性别", width = 15, dicCode = "sex")
    @Dict(dicCode = "sex")
    @Schema(description = "性别(1-男,2-女)")
    private String sex;

    /**出生日期*/
    @Excel(name = "出生日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "出生日期")
    private Date birthday;

    /**证件类型*/
    @Excel(name = "证件类型", width = 15, dicCode = "card_type")
    @Dict(dicCode = "card_type")
    @Schema(description = "证件类型")
    private String cardType;

    /**证件号码*/
    @Excel(name = "证件号码", width = 20)
    @Schema(description = "证件号码")
    private String cardId;

    /**手机号码*/
    @Excel(name = "手机号码", width = 15)
    @Schema(description = "手机号码")
    private String mobile;

    /**户籍省份*/
    @Excel(name = "户籍省份", width = 15)
    @Schema(description = "户籍省份")
    private String householdProvince;

    /**户籍城市*/
    @Excel(name = "户籍城市", width = 15)
    @Schema(description = "户籍城市")
    private String householdCity;

    /**户籍区县*/
    @Excel(name = "户籍区县", width = 15)
    @Schema(description = "户籍区县")
    private String householdDistrict;

    /**户籍详细地址*/
    @Excel(name = "户籍详细地址", width = 30)
    @Schema(description = "户籍详细地址")
    private String householdAddress;

    /**居住省份*/
    @Excel(name = "居住省份", width = 15)
    @Schema(description = "居住省份")
    private String residenceProvince;

    /**居住城市*/
    @Excel(name = "居住城市", width = 15)
    @Schema(description = "居住城市")
    private String residenceCity;

    /**居住区县*/
    @Excel(name = "居住区县", width = 15)
    @Schema(description = "居住区县")
    private String residenceDistrict;

    /**居住详细地址*/
    @Excel(name = "居住详细地址", width = 30)
    @Schema(description = "居住详细地址")
    private String residenceAddress;

    /**学历*/
    @Excel(name = "学历", width = 15, dicCode = "education")
    @Dict(dicCode = "education")
    @Schema(description = "学历")
    private String education;

    /**专业*/
    @Excel(name = "专业", width = 15)
    @Schema(description = "专业")
    private String major;

    /**毕业院校*/
    @Excel(name = "毕业院校", width = 20)
    @Schema(description = "毕业院校")
    private String graduationSchool;

    /**职称*/
    @Excel(name = "职称", width = 15)
    @Schema(description = "职称")
    private String title;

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

    /**一对一关联受雇信息（不存数据库）*/
    @TableField(exist = false)
    @Schema(description = "受雇信息")
    private HrmEmployedInfo employedInfo;
}



