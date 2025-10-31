package org.jeecg.modules.hrm.salary.template.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.hrm.salary.template.entity.HrmSalaryTemplate;

import java.util.List;

/**
 * 工资模版Service接口
 */
public interface IHrmSalaryTemplateService extends IService<HrmSalaryTemplate> {

    /**
     * 获取所有启用的模版字段
     * @param templateName 模版名称
     * @return 模版字段列表
     */
    List<HrmSalaryTemplate> getActiveTemplateFields(String templateName);

    /**
     * 根据字段编码获取模版字段
     * @param fieldCode 字段编码
     * @return 模版字段
     */
    HrmSalaryTemplate getByFieldCode(String fieldCode);

    /**
     * 更新字段显示顺序
     * @param templateId 模版ID
     * @param displayOrder 显示顺序
     */
    void updateDisplayOrder(String templateId, Integer displayOrder);
}

