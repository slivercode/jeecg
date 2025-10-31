package org.jeecg.modules.hrm.salary.template.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.hrm.salary.template.entity.HrmSalaryTemplate;
import org.jeecg.modules.hrm.salary.template.mapper.HrmSalaryTemplateMapper;
import org.jeecg.modules.hrm.salary.template.service.IHrmSalaryTemplateService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 工资模版Service实现
 */
@Slf4j
@Service
public class HrmSalaryTemplateServiceImpl extends ServiceImpl<HrmSalaryTemplateMapper, HrmSalaryTemplate> implements IHrmSalaryTemplateService {

    @Override
    public List<HrmSalaryTemplate> getActiveTemplateFields(String templateName) {
        log.info("===== 开始查询工资模板字段，templateName: {}", templateName);
        
        // 测试：先查询所有数据
        List<HrmSalaryTemplate> allData = list();
        log.info("===== 数据库中总共有 {} 条工资模板记录", allData.size());
        
        LambdaQueryWrapper<HrmSalaryTemplate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(HrmSalaryTemplate::getStatus, "1");
        queryWrapper.eq(HrmSalaryTemplate::getDelFlag, 0);
        if (templateName != null && !templateName.isEmpty()) {
            queryWrapper.eq(HrmSalaryTemplate::getTemplateName, templateName);
        }
        queryWrapper.orderByAsc(HrmSalaryTemplate::getDisplayOrder);
        List<HrmSalaryTemplate> result = list(queryWrapper);
        
        log.info("===== 查询到工资模板字段数量: {}", result.size());
        if (result.isEmpty()) {
            log.warn("===== 警告：工资模板数据为空！");
            log.warn("===== 查询条件 - status=1, del_flag=0");
            if (!allData.isEmpty()) {
                HrmSalaryTemplate first = allData.get(0);
                log.warn("===== 第一条数据 - status={}, del_flag={}", first.getStatus(), first.getDelFlag());
            }
        }
        return result;
    }

    @Override
    public HrmSalaryTemplate getByFieldCode(String fieldCode) {
        LambdaQueryWrapper<HrmSalaryTemplate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(HrmSalaryTemplate::getFieldCode, fieldCode);
        queryWrapper.eq(HrmSalaryTemplate::getDelFlag, 0);
        queryWrapper.last("LIMIT 1");
        return getOne(queryWrapper);
    }

    @Override
    public void updateDisplayOrder(String templateId, Integer displayOrder) {
        HrmSalaryTemplate template = getById(templateId);
        if (template != null) {
            template.setDisplayOrder(displayOrder);
            updateById(template);
        }
    }
}

